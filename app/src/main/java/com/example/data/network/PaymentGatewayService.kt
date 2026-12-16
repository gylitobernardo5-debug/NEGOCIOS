package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class PaymentVerifyRequest(
    @Json(name = "order_code") val orderCode: String,
    @Json(name = "payment_method") val paymentMethod: String,
    @Json(name = "transaction_reference") val transactionReference: String,
    @Json(name = "amount_mzn") val amountMzn: Long,
    @Json(name = "destination_number") val destinationNumber: String,
    @Json(name = "customer_phone") val customerPhone: String,
    @Json(name = "merchant_id") val merchantId: String
)

@JsonClass(generateAdapter = true)
data class PaymentVerifyResponse(
    @Json(name = "verified") val verified: Boolean = false,
    @Json(name = "status") val status: String = "PENDING",
    @Json(name = "message") val message: String = "",
    @Json(name = "gateway_transaction_id") val gatewayTransactionId: String? = null
)

sealed interface GatewayVerificationResult {
    data object NotConfigured : GatewayVerificationResult
    data class Confirmed(val message: String) : GatewayVerificationResult
    data class Pending(val message: String) : GatewayVerificationResult
    data class Rejected(val message: String) : GatewayVerificationResult
    data class Error(val message: String) : GatewayVerificationResult
}

class PaymentGatewayClient {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val requestAdapter = moshi.adapter(PaymentVerifyRequest::class.java)
    private val responseAdapter = moshi.adapter(PaymentVerifyResponse::class.java)

    private val client = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS))
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun verifyPaymentWithServer(
        endpointUrl: String,
        merchantId: String,
        payload: PaymentVerifyRequest
    ): GatewayVerificationResult = withContext(Dispatchers.IO) {
        val cleanUrl = endpointUrl.trim()
        if (cleanUrl.isEmpty()) {
            return@withContext GatewayVerificationResult.NotConfigured
        }
        if (!cleanUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext GatewayVerificationResult.Error(
                "Ligação recusada: apenas endpoints HTTPS são permitidos para validação de pagamentos."
            )
        }

        return@withContext try {
            val json = requestAdapter.toJson(payload)
            val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(cleanUrl)
                .post(body)
                .header("Accept", "application/json")
                .header("X-Muriba-Merchant", merchantId.trim())
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@use GatewayVerificationResult.Error(
                        "Servidor de validação devolveu HTTP ${response.code}. Encomenda mantida pendente."
                    )
                }
                val parsed = responseAdapter.fromJson(rawBody)
                    ?: return@use GatewayVerificationResult.Error(
                        "Resposta inválida do servidor de pagamento. Encomenda mantida pendente."
                    )

                when {
                    parsed.verified && parsed.status.equals("CONFIRMED", ignoreCase = true) ->
                        GatewayVerificationResult.Confirmed(
                            parsed.message.ifBlank { "Confirmado automaticamente pelo servidor de pagamento." }
                        )
                    parsed.status.equals("REJECTED", ignoreCase = true) ->
                        GatewayVerificationResult.Rejected(
                            parsed.message.ifBlank { "Transação rejeitada pelo gateway." }
                        )
                    else ->
                        GatewayVerificationResult.Pending(
                            parsed.message.ifBlank { "Aguardando liquidação do pagamento no servidor." }
                        )
                }
            }
        } catch (e: Exception) {
            GatewayVerificationResult.Error(
                "Sem resposta do servidor de validação (${e.localizedMessage ?: "erro de rede"}). Encomenda pendente para revisão."
            )
        }
    }
}
