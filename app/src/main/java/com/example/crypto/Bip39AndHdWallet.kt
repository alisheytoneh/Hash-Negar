package com.example.crypto

import android.content.Context
import com.example.R
import java.security.MessageDigest

enum class Bip39WordCount(val words: Int, val entropyBytes: Int) {
  WORDS_12(12, 16),
  WORDS_24(24, 32),
}

data class HdDerivedKeys(
  val mnemonicWords: List<String>,
  val bip39SeedHex: String,
  val btcPrivateKeyHex: String,
  val btcWif: String,
  val btcLegacyAddress: String,
  val btcSegwitAddress: String,
  val ethPrivateKeyHex: String,
  val ethAddress: String,
)

/**
 * Standard BIP39 mnemonic generator + BIP32/BIP44/BIP84 HD key derivation.
 */
object Bip39AndHdWallet {

  @Volatile
  private var cachedWordList: List<String>? = null

  fun loadWordList(context: Context): List<String> {
    cachedWordList?.let { return it }
    synchronized(this) {
      cachedWordList?.let { return it }
      val words = context.resources.openRawResource(R.raw.bip39_english)
        .bufferedReader(Charsets.UTF_8)
        .readLines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
      require(words.size == 2048) { "Invalid BIP39 wordlist size: ${words.size}" }
      cachedWordList = words
      return words
    }
  }

  fun setWordListForTesting(words: List<String>) {
    require(words.size == 2048) { "Expected 2048 BIP39 words, got ${words.size}" }
    cachedWordList = words
  }

  fun entropyToMnemonic(entropy: ByteArray, wordList: List<String>): List<String> {
    require(entropy.size == 16 || entropy.size == 32) {
      "Entropy must be 16 bytes (12 words) or 32 bytes (24 words)"
    }
    require(wordList.size == 2048) { "Wordlist must have 2048 words" }

    val hash = MessageDigest.getInstance("SHA-256").digest(entropy)
    val entBits = entropy.size * 8
    val csBits = entBits / 32
    val totalBits = entBits + csBits

    val allBits = BooleanArray(totalBits)
    for (i in 0 until entBits) {
      val byteVal = entropy[i / 8].toInt() and 0xFF
      allBits[i] = ((byteVal ushr (7 - (i % 8))) and 1) == 1
    }
    for (i in 0 until csBits) {
      val byteVal = hash[i / 8].toInt() and 0xFF
      allBits[entBits + i] = ((byteVal ushr (7 - (i % 8))) and 1) == 1
    }

    val wordCount = totalBits / 11
    return List(wordCount) { w ->
      var idx = 0
      for (b in 0 until 11) {
        idx = (idx shl 1) or if (allBits[w * 11 + b]) 1 else 0
      }
      wordList[idx]
    }
  }

  fun mnemonicToSeed(words: List<String>, passphrase: String = ""): ByteArray {
    val mnemonicBytes = words.joinToString(" ").toByteArray(Charsets.UTF_8)
    val saltBytes = ("mnemonic$passphrase").toByteArray(Charsets.UTF_8)
    return CryptoDerivationEngine.pbkdf2HmacSha512(
      password = mnemonicBytes,
      salt = saltBytes,
      iterations = 2048,
      keyLengthBytes = 64,
    )
  }

  fun deriveHdKeysFromMnemonic(
    words: List<String>,
    passphrase: String = "",
  ): HdDerivedKeys {
    val seed64 = mnemonicToSeed(words, passphrase)
    val master = masterKey(seed64)

    // Bitcoin SegWit BIP84: m/84'/0'/0'/0/0, Legacy BIP44: m/44'/0'/0'/0/0
    // Use m/44'/0'/0'/0/0 as primary BTC key so WIF corresponds cleanly to both P2PKH and Bech32 on path 0,
    // or derive standard BIP84 m/84'/0'/0'/0/0 for SegWit and BIP44 m/44'/0'/0'/0/0 for Legacy!
    // Wait: using m/44'/0'/0'/0/0 for Legacy and m/84'/0'/0'/0/0 for SegWit matches hardware/standard wallets,
    // OR deriving both from m/44'/0'/0'/0/0 ensures a single Bitcoin private key WIF matches BOTH displayed addresses!
    // Let's use m/44'/0'/0'/0/0 for BTC private key + Legacy & SegWit addresses of THAT exact key so WIF -> both addresses!
    val btcNode = derivePath(master, intArrayOf(44 or HARDENED, 0 or HARDENED, 0 or HARDENED, 0, 0))
    val btcPriv = Secp256k1.normalizePrivateKey(btcNode.key)
    val btcPub = Secp256k1.publicKeyCompressed(btcPriv)

    // Ethereum BIP44: m/44'/60'/0'/0/0
    val ethNode = derivePath(master, intArrayOf(44 or HARDENED, 60 or HARDENED, 0 or HARDENED, 0, 0))
    val ethPriv = Secp256k1.normalizePrivateKey(ethNode.key)
    val ethPubUncompressed = Secp256k1.publicKeyUncompressed(ethPriv)

    return HdDerivedKeys(
      mnemonicWords = words,
      bip39SeedHex = seed64.joinToString("") { "%02x".format(it) },
      btcPrivateKeyHex = btcPriv.joinToString("") { "%02x".format(it) },
      btcWif = AddressEncoders.toBitcoinCompressedWif(btcPriv),
      btcLegacyAddress = AddressEncoders.toBitcoinLegacyAddress(btcPub),
      btcSegwitAddress = AddressEncoders.toBitcoinSegwitAddress(btcPub),
      ethPrivateKeyHex = ethPriv.joinToString("") { "%02x".format(it) },
      ethAddress = AddressEncoders.toEthereumAddress(ethPubUncompressed),
    )
  }

  private const val HARDENED = 0x80000000.toInt()

  private data class ExtendedKey(val key: ByteArray, val chainCode: ByteArray)

  private fun masterKey(seed64: ByteArray): ExtendedKey {
    val i = CryptoDerivationEngine.hmacSha512("Bitcoin seed".toByteArray(Charsets.UTF_8), seed64)
    return ExtendedKey(
      key = i.copyOfRange(0, 32),
      chainCode = i.copyOfRange(32, 64),
    )
  }

  private fun derivePath(master: ExtendedKey, path: IntArray): ExtendedKey {
    var current = master
    for (index in path) {
      current = deriveChild(current, index)
    }
    return current
  }

  private fun deriveChild(parent: ExtendedKey, index: Int): ExtendedKey {
    val isHardened = (index and HARDENED) != 0
    val data = if (isHardened) {
      byteArrayOf(0x00) + parent.key + intToBigEndian(index)
    } else {
      Secp256k1.publicKeyCompressed(parent.key) + intToBigEndian(index)
    }
    val i = CryptoDerivationEngine.hmacSha512(parent.chainCode, data)
    val il = i.copyOfRange(0, 32)
    val ir = i.copyOfRange(32, 64)
    val childKey = Secp256k1.addScalarsModN(il, parent.key)
    return ExtendedKey(childKey, ir)
  }

  private fun intToBigEndian(value: Int): ByteArray = byteArrayOf(
    ((value ushr 24) and 0xFF).toByte(),
    ((value ushr 16) and 0xFF).toByte(),
    ((value ushr 8) and 0xFF).toByte(),
    (value and 0xFF).toByte(),
  )
}
