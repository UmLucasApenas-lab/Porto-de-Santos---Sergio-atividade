package com.portodesantos.lineup.data.remote

import com.portodesantos.lineup.ui.viewmodel.ApiConnectionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Resultado estruturado da verificação de disponibilidade da API REST (RF002).
 */
data class ConnectionCheckResult(
    val status: ApiConnectionStatus,
    val latencyMs: Long?,
    val detail: String
)

/**
 * Utilitário de teste de conectividade HTTP para o endpoint REST configurado.
 */
object RestConnectionTester {

    suspend fun checkHealth(rawBaseUrl: String): ConnectionCheckResult {
        val normalized = rawBaseUrl.trim().trimEnd('/')
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            return ConnectionCheckResult(
                status = ApiConnectionStatus.ERROR,
                latencyMs = null,
                detail = "URL inválida: utilize prefixo http:// ou https://"
            )
        }

        return withContext(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()
            try {
                val endpoint = "$normalized/health"
                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 2500
                    readTimeout = 2500
                }
                val code = connection.responseCode
                connection.disconnect()
                val latency = System.currentTimeMillis() - startTime
                if (code in 200..399) {
                    ConnectionCheckResult(
                        status = ApiConnectionStatus.CONNECTED,
                        latencyMs = latency,
                        detail = "HTTP $code OK em ${latency}ms ($endpoint)"
                    )
                } else {
                    ConnectionCheckResult(
                        status = ApiConnectionStatus.ERROR,
                        latencyMs = latency,
                        detail = "Servidor respondeu HTTP $code em ${latency}ms"
                    )
                }
            } catch (e: Exception) {
                ConnectionCheckResult(
                    status = ApiConnectionStatus.ERROR,
                    latencyMs = null,
                    detail = "Falha de conexão (${e.javaClass.simpleName}): ${e.message ?: "Host inacessível"}"
                )
            }
        }
    }
}
