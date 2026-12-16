package com.example.crypto

import java.math.BigInteger
import java.security.MessageDigest

/**
 * Address & key format encoders for Bitcoin (Base58Check WIF, Legacy P2PKH, SegWit Bech32)
 * and Ethereum (Keccak-256 + EIP-55 checksummed address).
 */
object AddressEncoders {

  private const val BASE58_ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"
  private const val BECH32_CHARSET = "qpzry9x8gf2tvdw0s3jn54khce6mua7l"

  fun hash160(data: ByteArray): ByteArray {
    val sha = MessageDigest.getInstance("SHA-256").digest(data)
    return Ripemd160.hash(sha)
  }

  fun toBitcoinCompressedWif(privKey32: ByteArray): String {
    val payload = byteArrayOf(0x80.toByte()) + privKey32 + byteArrayOf(0x01)
    return encodeBase58Check(payload)
  }

  fun toBitcoinLegacyAddress(compressedPubKey33: ByteArray): String {
    val h160 = hash160(compressedPubKey33)
    return encodeBase58Check(byteArrayOf(0x00) + h160)
  }

  fun toBitcoinSegwitAddress(compressedPubKey33: ByteArray): String {
    val program = hash160(compressedPubKey33)
    return encodeBech32Segwit("bc", 0, program)
  }

  fun toEthereumAddress(uncompressedPubKey65: ByteArray): String {
    val pubKeyNoPrefix = uncompressedPubKey65.copyOfRange(1, 65)
    val hash = Keccak256.hash(pubKeyNoPrefix)
    val addrBytes = hash.copyOfRange(12, 32)
    val lowerHex = addrBytes.joinToString("") { "%02x".format(it) }
    return toEip55ChecksumAddress(lowerHex)
  }

  fun toEip55ChecksumAddress(hex40: String): String {
    val clean = hex40.removePrefix("0x").lowercase()
    val hashHex = Keccak256.hash(clean.toByteArray(Charsets.US_ASCII))
      .joinToString("") { "%02x".format(it) }
    val out = StringBuilder("0x")
    for (i in clean.indices) {
      val ch = clean[i]
      if (ch in 'a'..'f') {
        val hashNibble = Character.digit(hashHex[i], 16)
        out.append(if (hashNibble >= 8) ch.uppercaseChar() else ch)
      } else {
        out.append(ch)
      }
    }
    return out.toString()
  }

  fun encodeBase58Check(versionAndPayload: ByteArray): String {
    val sha256 = MessageDigest.getInstance("SHA-256")
    val first = sha256.digest(versionAndPayload)
    val second = sha256.digest(first)
    val full = versionAndPayload + second.copyOfRange(0, 4)
    return encodeBase58(full)
  }

  fun encodeBase58(input: ByteArray): String {
    var bi = BigInteger(1, input)
    val sb = StringBuilder()
    val base = BigInteger.valueOf(58)
    while (bi > BigInteger.ZERO) {
      val divRem = bi.divideAndRemainder(base)
      bi = divRem[0]
      sb.append(BASE58_ALPHABET[divRem[1].toInt()])
    }
    for (b in input) {
      if (b.toInt() == 0) sb.append('1') else break
    }
    return sb.reverse().toString()
  }

  private fun encodeBech32Segwit(hrp: String, witnessVersion: Int, program: ByteArray): String {
    val converted = convertBits(program, 8, 5, pad = true)
    val data = intArrayOf(witnessVersion) + converted
    val checksum = createBech32Checksum(hrp, data)
    val combined = data + checksum
    val sb = StringBuilder(hrp).append('1')
    for (v in combined) {
      sb.append(BECH32_CHARSET[v])
    }
    return sb.toString()
  }

  private fun convertBits(data: ByteArray, fromBits: Int, toBits: Int, pad: Boolean): IntArray {
    var acc = 0
    var bits = 0
    val ret = mutableListOf<Int>()
    val maxv = (1 shl toBits) - 1
    for (b in data) {
      val value = b.toInt() and 0xFF
      acc = (acc shl fromBits) or value
      bits += fromBits
      while (bits >= toBits) {
        bits -= toBits
        ret.add((acc ushr bits) and maxv)
      }
    }
    if (pad && bits > 0) {
      ret.add((acc shl (toBits - bits)) and maxv)
    }
    return ret.toIntArray()
  }

  private fun hrpExpand(hrp: String): IntArray {
    val ret = IntArray(hrp.length * 2 + 1)
    for (i in hrp.indices) {
      ret[i] = hrp[i].code ushr 5
      ret[i + hrp.length + 1] = hrp[i].code and 31
    }
    ret[hrp.length] = 0
    return ret
  }

  private fun polymod(values: IntArray): Int {
    val gen = intArrayOf(0x3b6a57b2, 0x26508e6d, 0x1ea119fa, 0x3d4233dd, 0x2a1462b3)
    var chk = 1
    for (v in values) {
      val top = chk ushr 25
      chk = ((chk and 0x1ffffff) shl 5) xor v
      for (i in 0 until 5) {
        if (((top ushr i) and 1) != 0) {
          chk = chk xor gen[i]
        }
      }
    }
    return chk
  }

  private fun createBech32Checksum(hrp: String, data: IntArray): IntArray {
    val values = hrpExpand(hrp) + data + IntArray(6)
    val mod = polymod(values) xor 1
    return IntArray(6) { i -> (mod ushr (5 * (5 - i))) and 31 }
  }
}
