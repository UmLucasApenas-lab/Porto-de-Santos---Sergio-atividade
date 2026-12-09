package com.portodesantos.lineup.data.remote

import com.portodesantos.lineup.ui.viewmodel.ApiConnectionStatus

/**
 * Resultado estruturado da verificação de disponibilidade da API REST (RF002).
 */
data class ConnectionCheckResult(
    val status: ApiConnectionStatus,
    val latencyMs: Long?,
    val detail: String
)

/**
 * Facade de compatibilidade para teste de conectividade HTTP — delega ao [BackendApiClient].
 */
object RestConnectionTester {

    suspend fun checkHealth(rawBaseUrl: String): ConnectionCheckResult {
        return BackendApiClient.checkConnection(rawBaseUrl)
    }
}
