package com.example.crypto

import java.math.BigInteger

/**
 * Pure-Kotlin secp256k1 elliptic curve arithmetic for Bitcoin & Ethereum key derivation.
 */
object Secp256k1 {

  val P = BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFEFFFFFC2F", 16)
  val N = BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFEBAAEDCE6AF48A03BBFD25E8CD0364141", 16)
  private val GX = BigInteger("79BE667EF9DCBBAC55A06295CE870B07029BFCDB2DCE28D959F2815B16F81798", 16)
  private val GY = BigInteger("483ADA7726A3C4655DA4FBFC0E1108A8FD17B448A68554199C47D08FFB10D4B8", 16)

  private data class Point(val x: BigInteger, val y: BigInteger, val isInfinity: Boolean = false)

  private val INFINITY = Point(BigInteger.ZERO, BigInteger.ZERO, isInfinity = true)
  private val G = Point(GX, GY)

  fun normalizePrivateKey(seed32: ByteArray): ByteArray {
    val raw = BigInteger(1, seed32)
    val scalar = if (raw > BigInteger.ZERO && raw < N) {
      raw
    } else {
      raw.mod(N.subtract(BigInteger.ONE)).add(BigInteger.ONE)
    }
    return scalar.toFixed32Bytes()
  }

  fun isValidPrivateKey(privKey32: ByteArray): Boolean {
    if (privKey32.size != 32) return false
    val k = BigInteger(1, privKey32)
    return k > BigInteger.ZERO && k < N
  }

  fun addScalarsModN(a32: ByteArray, b32: ByteArray): ByteArray {
    val sum = BigInteger(1, a32).add(BigInteger(1, b32)).mod(N)
    return sum.toFixed32Bytes()
  }

  fun publicKeyCompressed(privKey32: ByteArray): ByteArray {
    val k = BigInteger(1, privKey32)
    val pt = multiply(G, k)
    val prefix: Byte = if (pt.y.testBit(0)) 0x03 else 0x02
    return byteArrayOf(prefix) + pt.x.toFixed32Bytes()
  }

  fun publicKeyUncompressed(privKey32: ByteArray): ByteArray {
    val k = BigInteger(1, privKey32)
    val pt = multiply(G, k)
    return byteArrayOf(0x04) + pt.x.toFixed32Bytes() + pt.y.toFixed32Bytes()
  }

  private fun multiply(point: Point, scalar: BigInteger): Point {
    var result = INFINITY
    var addend = point
    var k = scalar
    while (k > BigInteger.ZERO) {
      if (k.testBit(0)) result = add(result, addend)
      addend = doublePoint(addend)
      k = k.shiftRight(1)
    }
    return result
  }

  private fun doublePoint(p: Point): Point {
    if (p.isInfinity || p.y == BigInteger.ZERO) return INFINITY
    val three = BigInteger.valueOf(3)
    val two = BigInteger.valueOf(2)
    val lambda = three.multiply(p.x.modPow(two, P))
      .multiply(two.multiply(p.y).modInverse(P))
      .mod(P)
    val x3 = lambda.modPow(two, P).subtract(two.multiply(p.x)).mod(P)
    val y3 = lambda.multiply(p.x.subtract(x3)).subtract(p.y).mod(P)
    return Point(x3, y3)
  }

  private fun add(p1: Point, p2: Point): Point {
    if (p1.isInfinity) return p2
    if (p2.isInfinity) return p1
    if (p1.x == p2.x) {
      return if (p1.y == p2.y) doublePoint(p1) else INFINITY
    }
    val lambda = p2.y.subtract(p1.y)
      .multiply(p2.x.subtract(p1.x).modInverse(P))
      .mod(P)
    val x3 = lambda.multiply(lambda).subtract(p1.x).subtract(p2.x).mod(P)
    val y3 = lambda.multiply(p1.x.subtract(x3)).subtract(p1.y).mod(P)
    return Point(x3, y3)
  }

  private fun BigInteger.toFixed32Bytes(): ByteArray {
    val raw = toByteArray()
    val out = ByteArray(32)
    return when {
      raw.size == 32 -> raw
      raw.size > 32 -> {
        System.arraycopy(raw, raw.size - 32, out, 0, 32)
        out
      }
      else -> {
        System.arraycopy(raw, 0, out, 32 - raw.size, raw.size)
        out
      }
    }
  }
}
