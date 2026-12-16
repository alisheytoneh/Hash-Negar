package com.example.crypto

/**
 * Pure-Kotlin Keccak-f[1600] sponge implementation supporting standard Keccak-256 (suffix 0x01).
 */
object Keccak256 {

  private const val RATE_BYTES = 136 // 1088 bits
  private const val OUTPUT_BYTES = 32 // 256 bits

  private val ROUND_CONSTANTS = longArrayOf(
    0x0000000000000001L,
    0x0000000000008082L,
    -0x7fffffffffff7f76L, // 0x800000000000808aL
    -0x7fffffff7fff8000L, // 0x8000000080008000L
    0x000000000000808bL,
    0x0000000080000001L,
    -0x7fffffff7fff7f7fL, // 0x8000000080008081L
    -0x7fffffffffff7ff7L, // 0x8000000000008009L
    0x000000000000008aL,
    0x0000000000000088L,
    0x0000000080008009L,
    0x000000008000000aL,
    0x000000008000808bL,
    -0x7fffffffffffff75L, // 0x800000000000008bL
    -0x7fffffffffff7f77L, // 0x8000000000008089L
    -0x7fffffffffff7ffdL, // 0x8000000000008003L
    -0x7fffffffffff7ffeL, // 0x8000000000008002L
    -0x7fffffffffffff80L, // 0x8000000000000080L
    0x000000000000800aL,
    -0x7fffffff7ffffff6L, // 0x800000008000000aL
    -0x7fffffff7fff7f7fL, // 0x8000000080008081L
    -0x7fffffffffff7f80L, // 0x8000000000008080L
    0x0000000080000001L,
    -0x7fffffff7fff7ff8L, // 0x8000000080008008L
  )

  private val ROTATION_OFFSETS = intArrayOf(
    0, 1, 62, 28, 27,
    36, 44, 6, 55, 20,
    3, 10, 43, 25, 39,
    41, 45, 15, 21, 8,
    18, 2, 61, 56, 14,
  )

  fun hash(input: ByteArray, domainSuffix: Int = 0x01): ByteArray {
    val state = LongArray(25)
    var offset = 0

    // Absorb full blocks
    while (offset + RATE_BYTES <= input.size) {
      absorbBlock(state, input, offset, RATE_BYTES)
      keccakF1600(state)
      offset += RATE_BYTES
    }

    // Pad final block (pad10*1)
    val lastBlock = ByteArray(RATE_BYTES)
    val remaining = input.size - offset
    if (remaining > 0) {
      System.arraycopy(input, offset, lastBlock, 0, remaining)
    }
    lastBlock[remaining] = (lastBlock[remaining].toInt() xor domainSuffix).toByte()
    lastBlock[RATE_BYTES - 1] = (lastBlock[RATE_BYTES - 1].toInt() xor 0x80).toByte()

    absorbBlock(state, lastBlock, 0, RATE_BYTES)
    keccakF1600(state)

    // Squeeze 256 bits (32 bytes = 4 lanes)
    val output = ByteArray(OUTPUT_BYTES)
    for (i in 0 until 4) {
      val lane = state[i]
      for (b in 0 until 8) {
        output[i * 8 + b] = ((lane ushr (8 * b)) and 0xFFL).toByte()
      }
    }
    return output
  }

  private fun absorbBlock(state: LongArray, data: ByteArray, offset: Int, length: Int) {
    val lanes = length / 8
    for (i in 0 until lanes) {
      var lane = 0L
      val base = offset + i * 8
      for (b in 0 until 8) {
        lane = lane or ((data[base + b].toLong() and 0xFFL) shl (8 * b))
      }
      state[i] = state[i] xor lane
    }
  }

  private fun keccakF1600(state: LongArray) {
    val c = LongArray(5)
    val d = LongArray(5)
    val temp = LongArray(25)

    for (round in 0 until 24) {
      // Theta
      for (x in 0 until 5) {
        c[x] = state[x] xor state[x + 5] xor state[x + 10] xor state[x + 15] xor state[x + 20]
      }
      for (x in 0 until 5) {
        val cLeft = c[(x + 4) % 5]
        val cRight = c[(x + 1) % 5]
        d[x] = cLeft xor ((cRight shl 1) or (cRight ushr 63))
      }
      for (i in 0 until 25) {
        state[i] = state[i] xor d[i % 5]
      }

      // Rho & Pi
      for (x in 0 until 5) {
        for (y in 0 until 5) {
          val idx = x + 5 * y
          val rot = ROTATION_OFFSETS[idx]
          val valRotated = if (rot == 0) state[idx] else (state[idx] shl rot) or (state[idx] ushr (64 - rot))
          val newX = y
          val newY = (2 * x + 3 * y) % 5
          temp[newX + 5 * newY] = valRotated
        }
      }

      // Chi
      for (y in 0 until 5) {
        val row = 5 * y
        for (x in 0 until 5) {
          val idx = row + x
          state[idx] = temp[idx] xor ((temp[row + (x + 1) % 5].inv()) and temp[row + (x + 2) % 5])
        }
      }

      // Iota
      state[0] = state[0] xor ROUND_CONSTANTS[round]
    }
  }
}
