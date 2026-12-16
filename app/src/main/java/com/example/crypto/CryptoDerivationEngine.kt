package com.example.crypto

import java.security.MessageDigest

enum class KdfMode {
  DIRECT_HASH,
  PBKDF2_SHA256,
}

enum class DerivationMode {
  BIP39_HD,
  BRAINWALLET_DIRECT,
}

data class DerivedKeysResult(
  val normalizedText: String,
  val utf8Bytes: ByteArray,
  val sha256Hex: String,
  val keccak256Hex: String,
  val bip39Words: List<String>,
  val btcPrivateKeyHex: String,
  val btcWif: String,
  val btcLegacyAddress: String,
  val btcSegwitAddress: String,
  val ethPrivateKeyHex: String,
  val ethAddress: String,
  val keyFingerprint: String,
)

/**
 * Deterministic on-device cryptographic derivation engine for:
 * - BIP39 12/24-word seed phrases
 * - Bitcoin private keys (hex + WIF) and Legacy (P2PKH) / SegWit (Bech32) addresses
 * - Ethereum private keys (hex) and EIP-55 checksummed addresses
 */
object CryptoDerivationEngine {

  fun deriveAll(
    rawText: String,
    salt: String,
    normalizationMode: NormalizationMode,
    kdfMode: KdfMode,
    derivationMode: DerivationMode,
    wordCount: Bip39WordCount,
    bip39WordList: List<String>,
    pbkdf2Iterations: Int = 10_000,
  ): DerivedKeysResult? {
    if (rawText.isEmpty()) return null

    val normalized = PersianTextNormalizer.normalize(rawText, normalizationMode)
    val normalizedSalt = PersianTextNormalizer.normalize(salt, normalizationMode)
    val utf8Bytes = normalized.toByteArray(Charsets.UTF_8)

    val combinedInput = if (normalizedSalt.isNotEmpty() && kdfMode == KdfMode.DIRECT_HASH) {
      "$normalized\u0000$normalizedSalt".toByteArray(Charsets.UTF_8)
    } else {
      utf8Bytes
    }

    val sha256Bytes = sha256(combinedInput)
    val keccak256Bytes = Keccak256.hash(combinedInput)

    val saltBytes = if (normalizedSalt.isNotEmpty()) {
      normalizedSalt.toByteArray(Charsets.UTF_8)
    } else {
      "HashNegar-Default-Salt-v1".toByteArray(Charsets.UTF_8)
    }
    val pbkdf2Bytes = pbkdf2HmacSha256(
      password = utf8Bytes,
      salt = saltBytes,
      iterations = pbkdf2Iterations.coerceIn(1_000, 100_000),
      keyLengthBytes = 32,
    )

    val entropySeed32 = when (kdfMode) {
      KdfMode.DIRECT_HASH -> sha256Bytes
      KdfMode.PBKDF2_SHA256 -> pbkdf2Bytes
    }

    val entropyForMnemonic = if (wordCount == Bip39WordCount.WORDS_12) {
      entropySeed32.copyOfRange(0, 16)
    } else {
      entropySeed32
    }

    val mnemonicWords = Bip39AndHdWallet.entropyToMnemonic(entropyForMnemonic, bip39WordList)

    val btcPrivateKeyHex: String
    val btcWif: String
    val btcLegacyAddress: String
    val btcSegwitAddress: String
    val ethPrivateKeyHex: String
    val ethAddress: String

    when (derivationMode) {
      DerivationMode.BIP39_HD -> {
        val hd = Bip39AndHdWallet.deriveHdKeysFromMnemonic(
          words = mnemonicWords,
          passphrase = normalizedSalt,
        )
        btcPrivateKeyHex = hd.btcPrivateKeyHex
        btcWif = hd.btcWif
        btcLegacyAddress = hd.btcLegacyAddress
        btcSegwitAddress = hd.btcSegwitAddress
        ethPrivateKeyHex = hd.ethPrivateKeyHex
        ethAddress = hd.ethAddress
      }
      DerivationMode.BRAINWALLET_DIRECT -> {
        val btcSeed = if (kdfMode == KdfMode.DIRECT_HASH) sha256Bytes else pbkdf2Bytes
        val ethSeed = if (kdfMode == KdfMode.DIRECT_HASH) {
          keccak256Bytes
        } else {
          pbkdf2HmacSha256(
            password = utf8Bytes,
            salt = ("eth-domain-" + normalizedSalt).toByteArray(Charsets.UTF_8),
            iterations = pbkdf2Iterations.coerceIn(1_000, 100_000),
            keyLengthBytes = 32,
          )
        }

        val btcPriv = Secp256k1.normalizePrivateKey(btcSeed)
        val btcPub = Secp256k1.publicKeyCompressed(btcPriv)
        btcPrivateKeyHex = btcPriv.toHex()
        btcWif = AddressEncoders.toBitcoinCompressedWif(btcPriv)
        btcLegacyAddress = AddressEncoders.toBitcoinLegacyAddress(btcPub)
        btcSegwitAddress = AddressEncoders.toBitcoinSegwitAddress(btcPub)

        val ethPriv = Secp256k1.normalizePrivateKey(ethSeed)
        val ethPubUncompressed = Secp256k1.publicKeyUncompressed(ethPriv)
        ethPrivateKeyHex = ethPriv.toHex()
        ethAddress = AddressEncoders.toEthereumAddress(ethPubUncompressed)
      }
    }

    val fingerprint = sha256(btcPrivateKeyHex.toByteArray() + ethPrivateKeyHex.toByteArray())
      .take(8)
      .joinToString(":") { "%02X".format(it) }

    return DerivedKeysResult(
      normalizedText = normalized,
      utf8Bytes = utf8Bytes,
      sha256Hex = sha256Bytes.toHex(),
      keccak256Hex = keccak256Bytes.toHex(),
      bip39Words = mnemonicWords,
      btcPrivateKeyHex = btcPrivateKeyHex,
      btcWif = btcWif,
      btcLegacyAddress = btcLegacyAddress,
      btcSegwitAddress = btcSegwitAddress,
      ethPrivateKeyHex = ethPrivateKeyHex,
      ethAddress = ethAddress,
      keyFingerprint = fingerprint,
    )
  }

  fun sha256(input: ByteArray): ByteArray =
    MessageDigest.getInstance("SHA-256").digest(input)

  fun sha512(input: ByteArray): ByteArray =
    MessageDigest.getInstance("SHA-512").digest(input)

  fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray =
    hmac(key, data, "SHA-256", 64)

  fun hmacSha512(key: ByteArray, data: ByteArray): ByteArray =
    hmac(key, data, "SHA-512", 128)

  private fun hmac(key: ByteArray, data: ByteArray, algorithm: String, blockSize: Int): ByteArray {
    val md = MessageDigest.getInstance(algorithm)
    val normalizedKey = if (key.size > blockSize) md.digest(key) else key
    val keyBlock = ByteArray(blockSize)
    System.arraycopy(normalizedKey, 0, keyBlock, 0, normalizedKey.size)

    val oKeyPad = ByteArray(blockSize)
    val iKeyPad = ByteArray(blockSize)
    for (i in 0 until blockSize) {
      oKeyPad[i] = (keyBlock[i].toInt() xor 0x5C).toByte()
      iKeyPad[i] = (keyBlock[i].toInt() xor 0x36).toByte()
    }

    md.reset()
    md.update(iKeyPad)
    val innerHash = md.digest(data)

    md.reset()
    md.update(oKeyPad)
    return md.digest(innerHash)
  }

  fun pbkdf2HmacSha256(
    password: ByteArray,
    salt: ByteArray,
    iterations: Int,
    keyLengthBytes: Int = 32,
  ): ByteArray = pbkdf2(password, salt, iterations, keyLengthBytes, 32) { k, d -> hmacSha256(k, d) }

  fun pbkdf2HmacSha512(
    password: ByteArray,
    salt: ByteArray,
    iterations: Int,
    keyLengthBytes: Int = 64,
  ): ByteArray = pbkdf2(password, salt, iterations, keyLengthBytes, 64) { k, d -> hmacSha512(k, d) }

  private inline fun pbkdf2(
    password: ByteArray,
    salt: ByteArray,
    iterations: Int,
    keyLengthBytes: Int,
    hLen: Int,
    hmacFn: (ByteArray, ByteArray) -> ByteArray,
  ): ByteArray {
    val blockCount = (keyLengthBytes + hLen - 1) / hLen
    val output = ByteArray(keyLengthBytes)
    var destOffset = 0

    for (blockIndex in 1..blockCount) {
      val intBlock = byteArrayOf(
        ((blockIndex ushr 24) and 0xFF).toByte(),
        ((blockIndex ushr 16) and 0xFF).toByte(),
        ((blockIndex ushr 8) and 0xFF).toByte(),
        (blockIndex and 0xFF).toByte(),
      )
      var u = hmacFn(password, salt + intBlock)
      val t = u.copyOf()
      for (iter in 2..iterations) {
        u = hmacFn(password, u)
        for (j in 0 until hLen) {
          t[j] = (t[j].toInt() xor u[j].toInt()).toByte()
        }
      }
      val toCopy = minOf(hLen, keyLengthBytes - destOffset)
      System.arraycopy(t, 0, output, destOffset, toCopy)
      destOffset += toCopy
    }
    return output
  }

  fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
