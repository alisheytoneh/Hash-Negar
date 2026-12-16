package com.example.network

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

sealed interface BalanceLookupState {
  data object Idle : BalanceLookupState
  data object Loading : BalanceLookupState
  data class Success(
    val formattedBalance: String,
    val txCount: Int,
    val sourceLabel: String,
    val hasPositiveBalance: Boolean,
  ) : BalanceLookupState
  data class Error(val message: String) : BalanceLookupState
}

/**
 * Fetches live on-chain balances for Bitcoin (Esplora API) and Ethereum (public JSON-RPC).
 */
class BlockchainBalanceRepository(
  private val client: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(12, TimeUnit.SECONDS)
    .build(),
) {

  private val btcEndpoints = listOf(
    "https://blockstream.info/api/address/" to "Blockstream",
    "https://mempool.space/api/address/" to "Mempool.space",
  )

  private val ethRpcEndpoints = listOf(
    "https://ethereum-rpc.publicnode.com" to "PublicNode RPC",
    "https://eth.llamarpc.com" to "LlamaRPC",
  )

  suspend fun fetchBitcoinBalance(address: String): BalanceLookupState = withContext(Dispatchers.IO) {
    var lastError: String? = null
    for ((baseUrl, sourceName) in btcEndpoints) {
      try {
        val request = Request.Builder()
          .url("$baseUrl$address")
          .get()
          .build()
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            lastError = "خطای سرور (${response.code})"
            return@use
          }
          val bodyStr = response.body?.string().orEmpty()
          val json = JSONObject(bodyStr)
          val chainStats = json.getJSONObject("chain_stats")
          val mempoolStats = json.optJSONObject("mempool_stats")

          val fundedChain = chainStats.optLong("funded_txo_sum", 0L)
          val spentChain = chainStats.optLong("spent_txo_sum", 0L)
          val fundedMempool = mempoolStats?.optLong("funded_txo_sum", 0L) ?: 0L
          val spentMempool = mempoolStats?.optLong("spent_txo_sum", 0L) ?: 0L

          val totalSats = (fundedChain - spentChain) + (fundedMempool - spentMempool)
          val txCount = chainStats.optInt("tx_count", 0) + (mempoolStats?.optInt("tx_count", 0) ?: 0)
          val btcAmount = BigDecimal(totalSats)
            .divide(BigDecimal(100_000_000L), 8, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()

          return@withContext BalanceLookupState.Success(
            formattedBalance = "$btcAmount BTC",
            txCount = txCount,
            sourceLabel = sourceName,
            hasPositiveBalance = totalSats > 0L,
          )
        }
      } catch (e: Exception) {
        lastError = e.localizedMessage ?: "خطا در ارتباط با شبکه بیت‌کوین"
      }
    }
    BalanceLookupState.Error(lastError ?: "عدم دسترسی به شبکه بیت‌کوین")
  }

  suspend fun fetchEthereumBalance(address: String): BalanceLookupState = withContext(Dispatchers.IO) {
    var lastError: String? = null
    val mediaType = "application/json; charset=utf-8".toMediaType()

    for ((rpcUrl, sourceName) in ethRpcEndpoints) {
      try {
        val balancePayload = JSONObject().apply {
          put("jsonrpc", "2.0")
          put("method", "eth_getBalance")
          put("params", JSONArray().apply {
            put(address)
            put("latest")
          })
          put("id", 1)
        }.toString()

        val txPayload = JSONObject().apply {
          put("jsonrpc", "2.0")
          put("method", "eth_getTransactionCount")
          put("params", JSONArray().apply {
            put(address)
            put("latest")
          })
          put("id", 2)
        }.toString()

        val balReq = Request.Builder().url(rpcUrl).post(balancePayload.toRequestBody(mediaType)).build()
        val txReq = Request.Builder().url(rpcUrl).post(txPayload.toRequestBody(mediaType)).build()

        val wei = client.newCall(balReq).execute().use { resp ->
          if (!resp.isSuccessful) {
            lastError = "خطای سرور (${resp.code})"
            return@use null
          }
          val json = JSONObject(resp.body?.string().orEmpty())
          val hexResult = json.optString("result", "")
          if (!hexResult.startsWith("0x")) return@use null
          val cleanHex = hexResult.removePrefix("0x").ifEmpty { "0" }
          BigInteger(cleanHex, 16)
        } ?: continue

        val txCount = client.newCall(txReq).execute().use { resp ->
          if (!resp.isSuccessful) return@use 0
          val json = JSONObject(resp.body?.string().orEmpty())
          val hexResult = json.optString("result", "0x0")
          val cleanHex = hexResult.removePrefix("0x").ifEmpty { "0" }
          BigInteger(cleanHex, 16).toInt()
        }

        val ethDecimal = BigDecimal(wei)
          .divide(BigDecimal.TEN.pow(18), 8, RoundingMode.HALF_UP)
          .stripTrailingZeros()
          .toPlainString()

        return@withContext BalanceLookupState.Success(
          formattedBalance = "$ethDecimal ETH",
          txCount = txCount,
          sourceLabel = sourceName,
          hasPositiveBalance = wei > BigInteger.ZERO,
        )
      } catch (e: Exception) {
        lastError = e.localizedMessage ?: "خطا در ارتباط با شبکه اتریوم"
      }
    }
    BalanceLookupState.Error(lastError ?: "عدم دسترسی به شبکه اتریوم")
  }
}
