package com.example

import com.example.crypto.AddressEncoders
import com.example.crypto.Bip39AndHdWallet
import com.example.crypto.CryptoDerivationEngine
import com.example.crypto.CryptoDerivationEngine.toHex
import com.example.crypto.Keccak256
import com.example.crypto.NormalizationMode
import com.example.crypto.PersianTextNormalizer
import com.example.crypto.Ripemd160
import com.example.crypto.Secp256k1
import com.example.crypto.StrengthLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CryptoEngineUnitTest {

  @Test
  fun keccak256_matchesStandardTestVectors() {
    val emptyHash = Keccak256.hash(ByteArray(0)).toHex()
    assertEquals(
      "c5d2460186f7233c927e7db2dcc703c0e500b653ca82273b7bfad8045d85a470",
      emptyHash,
    )

    val abcHash = Keccak256.hash("abc".toByteArray(Charsets.UTF_8)).toHex()
    assertEquals(
      "4e03657aea45a94fc7d47ba826c8d667c0d1e6e33a64a036ec44f58fa12d6c45",
      abcHash,
    )
  }

  @Test
  fun ripemd160_matchesStandardTestVector() {
    assertEquals(
      "9c1185a5c5e9fc54612808977ee8f548b2258d31",
      Ripemd160.hash(ByteArray(0)).toHex(),
    )
    assertEquals(
      "8eb208f7e05d987a9b044a8e98c6b087f15a0bfc",
      Ripemd160.hash("abc".toByteArray(Charsets.UTF_8)).toHex(),
    )
  }

  @Test
  fun bitcoinAndEthereumVectors_privKey1_matchExactStandardAddresses() {
    val privKey1 = ByteArray(32).apply { this[31] = 1 }
    val compressedPub = Secp256k1.publicKeyCompressed(privKey1)
    val uncompressedPub = Secp256k1.publicKeyUncompressed(privKey1)

    assertEquals(
      "KwDiBf89QgGbjEhKnhXJuH7LrciVrZi3qYjgd9M7rFU73sVHnoWn",
      AddressEncoders.toBitcoinCompressedWif(privKey1),
    )
    assertEquals(
      "1BgGZ9tcN4rm9KBzDn7KprQz87SZ26SAMH",
      AddressEncoders.toBitcoinLegacyAddress(compressedPub),
    )
    assertEquals(
      "bc1qw508d6qejxtdg4y5r3zarvary0c5xw7kv8f3t4",
      AddressEncoders.toBitcoinSegwitAddress(compressedPub),
    )
    assertEquals(
      "0x7E5F4552091A69125d5DfCb7b8C2659029395Bdf",
      AddressEncoders.toEthereumAddress(uncompressedPub),
    )
  }

  @Test
  fun pbkdf2HmacSha256_matchesRfcTestVector() {
    val dk = CryptoDerivationEngine.pbkdf2HmacSha256(
      password = "password".toByteArray(Charsets.UTF_8),
      salt = "salt".toByteArray(Charsets.UTF_8),
      iterations = 1,
      keyLengthBytes = 32,
    ).toHex()
    assertEquals(
      "120fb6cffcf8b32c43e7225256c4f837a86548c92ccc35480805987cb70be17b",
      dk,
    )
  }

  @Test
  fun bip39AndBip44_abandonMnemonicMatchesMetaMaskEthereumAddress() {
    val words = List(11) { "abandon" } + "about"
    val hd = Bip39AndHdWallet.deriveHdKeysFromMnemonic(words, passphrase = "")
    assertEquals(
      "0x9858EfFD232B4033E47d90003D41EC34EcaEda94",
      hd.ethAddress,
    )
  }

  @Test
  fun persianUnifiedNormalization_unifiesArabicAndPersianForms() {
    val arabicVariant = "كتابِ شيرين ١٢٣"
    val persianVariant = "کتابِ شیرین ۱۲۳"

    val normA = PersianTextNormalizer.normalize(arabicVariant, NormalizationMode.PERSIAN_UNIFIED)
    val normB = PersianTextNormalizer.normalize(persianVariant, NormalizationMode.PERSIAN_UNIFIED)
    assertEquals(normA, normB)

    val rawA = PersianTextNormalizer.normalize(arabicVariant, NormalizationMode.RAW_UTF8)
    val rawB = PersianTextNormalizer.normalize(persianVariant, NormalizationMode.RAW_UTF8)
    assertNotEquals(rawA, rawB)
  }

  @Test
  fun entropyEstimator_scoresEmptyWeakAndStrongPersianPhrases() {
    assertEquals(StrengthLevel.EMPTY, PersianTextNormalizer.estimateEntropy("", "").level)
    assertEquals(StrengthLevel.WEAK, PersianTextNormalizer.estimateEntropy("سلام", "").level)
    val strong = PersianTextNormalizer.estimateEntropy(
      "آسمانِ فیروزه‌ایِ نیشابور در پاییز ۱۴۰۵!",
      "کلید-اختصاصی",
    )
    assertTrue(strong.level == StrengthLevel.STRONG || strong.level == StrengthLevel.VERY_STRONG)
  }
}
