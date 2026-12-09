package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.remote.BackendConfig
import com.portodesantos.lineup.ui.viewmodel.ApiConnectionStatus

/**
 * Tela de Configurações com Endereço REST dinâmico, 3 presets rápidos (Wi-Fi, Emulador, Local)
 * e Teste de Conexão com sincronização automática (RF002 / RNF010).
 */
@Composable
fun SettingsScreen(
    apiBaseUrl: String,
    useRemoteApi: Boolean,
    apiStatus: ApiConnectionStatus,
    apiLastLatencyMs: Long?,
    apiLastTestDetail: String,
    totalBerths: Int,
    totalCargos: Int,
    totalVessels: Int,
    totalLocomotives: Int,
    totalHighwayDocks: Int,
    totalHighwayAppointments: Int,
    activeTideMonth: String,
    onApiBaseUrlChange: (String) -> Unit,
    onApplyPreset: (String) -> Unit,
    onToggleRemoteApi: (Boolean) -> Unit,
    onTestConnection: () -> Unit,
    onResetDefaultUrl: () -> Unit
) {
    val statusColor = when (apiStatus) {
        ApiConnectionStatus.CONNECTED -> Color(0xFF00796B)
        ApiConnectionStatus.TESTING -> Color(0xFFE65100)
        ApiConnectionStatus.MOCK_LOCAL -> Color(0xFFEF6C00)
        ApiConnectionStatus.ERROR -> Color(0xFFC62828)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card RF002: Configuração Dinâmica de Endereço REST e Teste de Conexão
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Conexão API REST (RF002)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Text(
                                text = apiStatus.label,
                                color = statusColor,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Usar API REST Remota (LineupBackend)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (useRemoteApi) "Sincronizando via OkHttp + Gson (porta 8080)" else "Operando offline com fallback local (RN025)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = useRemoteApi,
                        onCheckedChange = onToggleRemoteApi
                    )
                }

                // 3 Presets rápidos oficiais do DERS (RF002)
                Text(
                    text = "Presets Rápidos de Endereço:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = apiBaseUrl == BackendConfig.PRESET_WIFI,
                        onClick = { onApplyPreset(BackendConfig.PRESET_WIFI) },
                        label = { Text("Wi-Fi") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = apiBaseUrl == BackendConfig.PRESET_EMULATOR,
                        onClick = { onApplyPreset(BackendConfig.PRESET_EMULATOR) },
                        label = { Text("Emulador") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = apiBaseUrl == BackendConfig.PRESET_LOCAL,
                        onClick = { onApplyPreset(BackendConfig.PRESET_LOCAL) },
                        label = { Text("Local") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = apiBaseUrl,
                    onValueChange = onApiBaseUrlChange,
                    label = { Text("Endereço Base da API REST") },
                    placeholder = { Text(BackendConfig.DEFAULT_BASE_URL) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTestConnection,
                        enabled = apiStatus != ApiConnectionStatus.TESTING,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (apiStatus == ApiConnectionStatus.TESTING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Testando...")
                        } else {
                            Icon(
                                imageVector = Icons.Filled.NetworkCheck,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salvar e Testar Conexão")
                        }
                    }

                    OutlinedButton(onClick = onResetDefaultUrl) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Restaurar padrão",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    color = statusColor.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = apiLastTestDetail,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColor,
                            fontWeight = FontWeight.Medium
                        )
                        if (apiLastLatencyMs != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Latência medida: ${apiLastLatencyMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Gêmeo Digital do Porto de Santos (APS • FIPS)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Cliente Multimodal (Portos • Ferrovia • Rodovia) — MVVM + Compose M3 + OkHttp/Gson",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Resumo da Base Multimodal em Memória",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("• Portos: $totalBerths berços | $totalCargos cargas | $totalVessels navios", style = MaterialTheme.typography.bodyMedium)
                Text("• Tábua de marés ativa: $activeTideMonth", style = MaterialTheme.typography.bodyMedium)
                Text("• Ferrovia: $totalLocomotives locomotivas cadastradas", style = MaterialTheme.typography.bodyMedium)
                Text("• Rodovia: $totalHighwayDocks docas físicas | $totalHighwayAppointments agendamentos", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
