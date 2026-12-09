package com.portodesantos.lineup.data.remote

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.HighwayCargoItem
import com.portodesantos.lineup.data.model.HighwayLine
import com.portodesantos.lineup.data.model.HighwaySector
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import com.portodesantos.lineup.data.model.RailArrival
import com.portodesantos.lineup.data.model.RailAxisOrYard
import com.portodesantos.lineup.data.model.RailLocomotive
import com.portodesantos.lineup.data.model.RailMoega
import com.portodesantos.lineup.data.model.RailPeraSlot
import com.portodesantos.lineup.data.model.RailWagon
import com.portodesantos.lineup.data.model.RegisteredTruck
import com.portodesantos.lineup.data.model.RegisteredVessel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.TideTable
import com.portodesantos.lineup.data.model.TruckSchedule
import com.portodesantos.lineup.ui.viewmodel.ApiConnectionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit

/**
 * Envelope tipado para respostas REST do LineupBackend (RN022 / RN025).
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val latencyMs: Long = 0L) : ApiResult<T>()
    data class Error(val httpCode: Int? = null, val message: String) : ApiResult<Nothing>()
}

/**
 * Cliente REST oficial (OkHttp + Gson) para o backend Spring Boot 4 (LineupBackend) — Tabela 41 DERS.
 * Todas as requisições rodam em [Dispatchers.IO] com timeouts de 5s (conexão) e 10s (leitura).
 */
object BackendApiClient {

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val gson = Gson()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private fun baseUrl(overrideUrl: String? = null): String {
        return BackendConfig.normalizeUrl(overrideUrl ?: BackendConfig.getBaseUrl())
    }

    // -------------------------------------------------------------------------
    // Sistema / Health Check (RF002)
    // -------------------------------------------------------------------------

    suspend fun checkConnection(overrideUrl: String? = null): ConnectionCheckResult {
        val url = baseUrl(overrideUrl)
        if (!BackendConfig.isValidHttpUrl(url)) {
            return ConnectionCheckResult(
                status = ApiConnectionStatus.ERROR,
                latencyMs = null,
                detail = "URL inválida: utilize prefixo http:// ou https://"
            )
        }

        return withContext(Dispatchers.IO) {
            val candidates = listOf("$url/api/status", "$url/api/port/tides/active")
            var lastError = "Host inacessível"
            for (endpoint in candidates) {
                val startTime = System.currentTimeMillis()
                try {
                    val request = Request.Builder().url(endpoint).get().build()
                    client.newCall(request).execute().use { response ->
                        val latency = System.currentTimeMillis() - startTime
                        if (response.isSuccessful) {
                            return@withContext ConnectionCheckResult(
                                status = ApiConnectionStatus.CONNECTED,
                                latencyMs = latency,
                                detail = "API Online (LineupBackend) • HTTP ${response.code} em ${latency}ms"
                            )
                        } else {
                            lastError = "HTTP ${response.code} em $endpoint"
                        }
                    }
                } catch (e: Exception) {
                    lastError = "${e.javaClass.simpleName}: ${e.message ?: "Host inacessível"}"
                }
            }
            ConnectionCheckResult(
                status = ApiConnectionStatus.ERROR,
                latencyMs = null,
                detail = "Modo Local / Offline • $lastError"
            )
        }
    }

    // -------------------------------------------------------------------------
    // Helpers HTTP genéricos
    // -------------------------------------------------------------------------

    private suspend fun <T> executeGet(path: String, type: Type): ApiResult<T> =
        withContext(Dispatchers.IO) {
            val url = "${baseUrl()}$path"
            val start = System.currentTimeMillis()
            try {
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { response ->
                    val latency = System.currentTimeMillis() - start
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext ApiResult.Error(
                            httpCode = response.code,
                            message = parseFriendlyError(response.code, bodyStr)
                        )
                    }
                    val parsed: T = gson.fromJson(bodyStr, type)
                    ApiResult.Success(parsed, latency)
                }
            } catch (e: Exception) {
                ApiResult.Error(message = "Sem conexão com $url: ${e.message ?: e.javaClass.simpleName}")
            }
        }

    private suspend fun executeMutation(
        method: String,
        path: String,
        payload: Any? = null
    ): ApiResult<String> = withContext(Dispatchers.IO) {
        val url = "${baseUrl()}$path"
        val start = System.currentTimeMillis()
        try {
            val body = payload?.let { gson.toJson(it).toRequestBody(jsonMediaType) }
                ?: if (method == "POST" || method == "PUT" || method == "PATCH") {
                    "{}".toRequestBody(jsonMediaType)
                } else {
                    null
                }
            val request = Request.Builder()
                .url(url)
                .method(method, body)
                .build()
            client.newCall(request).execute().use { response ->
                val latency = System.currentTimeMillis() - start
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext ApiResult.Error(
                        httpCode = response.code,
                        message = parseFriendlyError(response.code, bodyStr)
                    )
                }
                ApiResult.Success(bodyStr, latency)
            }
        } catch (e: Exception) {
            ApiResult.Error(message = "Falha de rede ($method $path): ${e.message ?: e.javaClass.simpleName}")
        }
    }

    private fun parseFriendlyError(code: Int, rawBody: String): String {
        val snippet = rawBody.trim().take(140)
        return when (code) {
            400 -> "Validação recusada pelo servidor (HTTP 400)${if (snippet.isNotEmpty()) ": $snippet" else ""}"
            404 -> "Recurso não encontrado no servidor (HTTP 404)."
            409 -> "Conflito de agenda/restrição no servidor (HTTP 409)${if (snippet.isNotEmpty()) ": $snippet" else ""}"
            in 500..599 -> "Erro interno no servidor LineupBackend (HTTP $code)."
            else -> "Servidor respondeu HTTP $code${if (snippet.isNotEmpty()) ": $snippet" else ""}"
        }
    }

    // -------------------------------------------------------------------------
    // Módulo PORTOS (RF003–RF009)
    // -------------------------------------------------------------------------

    suspend fun getPortTidesFull(): ApiResult<List<TideTable>> =
        executeGet("/api/port/tides/full", object : TypeToken<List<TideTable>>() {}.type)

    suspend fun activatePortTide(tideId: String): ApiResult<String> =
        executeMutation("POST", "/api/port/tides/$tideId/activate")

    suspend fun getPortBerths(): ApiResult<List<Berth>> =
        executeGet("/api/port/berths", object : TypeToken<List<Berth>>() {}.type)

    suspend fun savePortBerth(berth: Berth, isUpdate: Boolean): ApiResult<String> =
        executeMutation(if (isUpdate) "PUT" else "POST", "/api/port/berths", berth)

    suspend fun deletePortBerth(berthId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/port/berths/$berthId")

    suspend fun savePortSchedule(
        berthId: String,
        schedule: ShipSchedule,
        isUpdate: Boolean
    ): ApiResult<String> {
        val payload = mapOf("berthId" to berthId, "schedule" to schedule)
        return executeMutation(
            method = if (isUpdate) "PUT" else "POST",
            path = if (isUpdate) "/api/port/schedules/${schedule.id}" else "/api/port/schedules",
            payload = payload
        )
    }

    suspend fun patchPortScheduleWindow(
        scheduleId: String,
        startHour: Int,
        endHour: Int
    ): ApiResult<String> = executeMutation(
        method = "PATCH",
        path = "/api/port/schedules/$scheduleId/window",
        payload = mapOf("startHour" to startHour, "endHour" to endHour)
    )

    suspend fun deletePortSchedule(scheduleId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/port/schedules/$scheduleId")

    suspend fun getPortVessels(): ApiResult<List<RegisteredVessel>> =
        executeGet("/api/port/vessels", object : TypeToken<List<RegisteredVessel>>() {}.type)

    suspend fun savePortVessel(vessel: RegisteredVessel): ApiResult<String> =
        executeMutation("POST", "/api/port/vessels", vessel)

    suspend fun deletePortVessel(vesselId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/port/vessels/$vesselId")

    suspend fun getPortCargos(): ApiResult<List<PortCargoCatalogItem>> =
        executeGet("/api/port/cargos", object : TypeToken<List<PortCargoCatalogItem>>() {}.type)

    suspend fun savePortCargo(cargo: PortCargoCatalogItem): ApiResult<String> =
        executeMutation("POST", "/api/port/cargos", cargo)

    suspend fun deletePortCargo(cargoId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/port/cargos/$cargoId")

    // -------------------------------------------------------------------------
    // Módulo FERROVIA (RF010–RF016)
    // -------------------------------------------------------------------------

    suspend fun getRailPeraState(date: String, hour: Int): ApiResult<List<RailPeraSlot>> =
        executeGet("/api/rail/pera/state?date=$date&hour=$hour", object : TypeToken<List<RailPeraSlot>>() {}.type)

    suspend fun getRailBranches(): ApiResult<List<RailMoega>> =
        executeGet("/api/rail/branches", object : TypeToken<List<RailMoega>>() {}.type)

    suspend fun patchRailBranchAmv(code: String, active: Boolean): ApiResult<String> =
        executeMutation("PATCH", "/api/rail/branches/$code/amv?active=$active")

    suspend fun getRailAxesYards(): ApiResult<List<RailAxisOrYard>> =
        executeGet("/api/rail/axes-yards", object : TypeToken<List<RailAxisOrYard>>() {}.type)

    suspend fun getRailLocomotives(): ApiResult<List<RailLocomotive>> =
        executeGet("/api/rail/locomotives", object : TypeToken<List<RailLocomotive>>() {}.type)

    suspend fun saveRailLocomotive(locomotive: RailLocomotive, isUpdate: Boolean): ApiResult<String> =
        executeMutation(
            method = if (isUpdate) "PUT" else "POST",
            path = if (isUpdate) "/api/rail/locomotives/${locomotive.id}" else "/api/rail/locomotives",
            payload = locomotive
        )

    suspend fun deleteRailLocomotive(locomotiveId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/rail/locomotives/$locomotiveId")

    suspend fun getRailWagons(): ApiResult<List<RailWagon>> =
        executeGet("/api/rail/wagons", object : TypeToken<List<RailWagon>>() {}.type)

    suspend fun saveRailWagon(wagon: RailWagon, isUpdate: Boolean): ApiResult<String> =
        executeMutation(
            method = if (isUpdate) "PUT" else "POST",
            path = if (isUpdate) "/api/rail/wagons/${wagon.id}" else "/api/rail/wagons",
            payload = wagon
        )

    suspend fun deleteRailWagon(wagonId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/rail/wagons/$wagonId")

    suspend fun saveRailAllocation(wagonId: String, locomotiveId: String?): ApiResult<String> =
        executeMutation(
            method = "POST",
            path = "/api/rail/allocations",
            payload = mapOf("wagonId" to wagonId, "locomotiveId" to locomotiveId)
        )

    suspend fun getRailArrivals(): ApiResult<List<RailArrival>> =
        executeGet("/api/rail/arrivals", object : TypeToken<List<RailArrival>>() {}.type)

    suspend fun saveRailArrival(arrival: RailArrival, isUpdate: Boolean): ApiResult<String> =
        executeMutation(
            method = if (isUpdate) "PUT" else "POST",
            path = if (isUpdate) "/api/rail/arrivals/${arrival.id}" else "/api/rail/arrivals",
            payload = arrival
        )

    suspend fun deleteRailArrival(arrivalId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/rail/arrivals/$arrivalId")

    // -------------------------------------------------------------------------
    // Módulo RODOVIA (RF017–RF022)
    // -------------------------------------------------------------------------

    suspend fun getHighwayLines(includeTrucks: Boolean = true): ApiResult<List<HighwayLine>> =
        executeGet(
            "/api/highway/lines?includeTrucks=$includeTrucks",
            object : TypeToken<List<HighwayLine>>() {}.type
        )

    suspend fun saveHighwaySchedule(
        lineId: String,
        schedule: TruckSchedule,
        isUpdate: Boolean
    ): ApiResult<String> {
        val payload = mapOf("lineId" to lineId, "schedule" to schedule)
        return executeMutation(
            method = if (isUpdate) "PUT" else "POST",
            path = if (isUpdate) "/api/highway/schedules/${schedule.id}" else "/api/highway/schedules",
            payload = payload
        )
    }

    suspend fun deleteHighwaySchedule(scheduleId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/highway/schedules/$scheduleId")

    suspend fun getHighwaySectors(): ApiResult<List<HighwaySector>> =
        executeGet("/api/highway/sectors", object : TypeToken<List<HighwaySector>>() {}.type)

    suspend fun getHighwayTrucks(): ApiResult<List<RegisteredTruck>> =
        executeGet("/api/highway/trucks", object : TypeToken<List<RegisteredTruck>>() {}.type)

    suspend fun saveHighwayTruck(truck: RegisteredTruck, isUpdate: Boolean): ApiResult<String> =
        executeMutation(
            method = if (isUpdate) "PUT" else "POST",
            path = if (isUpdate) "/api/highway/trucks/${truck.id}" else "/api/highway/trucks",
            payload = truck
        )

    suspend fun deleteHighwayTruck(truckId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/highway/trucks/$truckId")

    suspend fun getHighwayCargos(): ApiResult<List<HighwayCargoItem>> =
        executeGet("/api/highway/cargos", object : TypeToken<List<HighwayCargoItem>>() {}.type)

    suspend fun saveHighwayCargo(cargo: HighwayCargoItem, isUpdate: Boolean): ApiResult<String> =
        executeMutation(
            method = if (isUpdate) "PUT" else "POST",
            path = if (isUpdate) "/api/highway/cargos/${cargo.id}" else "/api/highway/cargos",
            payload = cargo
        )

    suspend fun deleteHighwayCargo(cargoId: String): ApiResult<String> =
        executeMutation("DELETE", "/api/highway/cargos/$cargoId")
}
