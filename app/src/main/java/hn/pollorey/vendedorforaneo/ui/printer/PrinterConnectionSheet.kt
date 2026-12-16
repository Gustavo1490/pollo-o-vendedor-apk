package hn.pollorey.vendedorforaneo.ui.printer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.printer.PrinterConnectionSheetState
import kotlinx.coroutines.delay

/**
 * Panel desplegable interno que informa el estado de conexión/reconexión Bluetooth
 * con la impresora Zebra ZQ320 sin bloquear permanentemente el flujo del vendedor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrinterConnectionBottomSheet(
    state: PrinterConnectionSheetState,
    onRetry: (deviceName: String, macAddress: String) -> Unit,
    onDismiss: () -> Unit
) {
    if (state is PrinterConnectionSheetState.Hidden) return

    LaunchedEffect(state) {
        if (state is PrinterConnectionSheetState.Connected) {
            delay(1000L)
            onDismiss()
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PolloReyColors.CardWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (state) {
                is PrinterConnectionSheetState.Connecting -> {
                    CircularProgressIndicator(
                        color = PolloReyColors.InfoBlue,
                        modifier = Modifier.size(44.dp),
                        strokeWidth = 4.dp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Conectando con impresora...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${state.deviceName} • ${state.macAddress}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                is PrinterConnectionSheetState.Connected -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Impresora conectada",
                        tint = PolloReyColors.SuccessGreen,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Impresora conectada",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PolloReyColors.SuccessGreen,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${state.deviceName} • ${state.macAddress}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                is PrinterConnectionSheetState.Error -> {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error de conexión",
                        tint = PolloReyColors.ErrorRed,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No se pudo conectar con la impresora",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PolloReyColors.ErrorRed,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${state.deviceName} • ${state.macAddress}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    if (state.detailMessage.isNotBlank()) {
                        Text(
                            text = state.detailMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = PolloReyColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cerrar")
                        }
                        Button(
                            onClick = { onRetry(state.deviceName, state.macAddress) },
                            colors = ButtonDefaults.buttonColors(containerColor = PolloReyColors.CrimsonPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                PrinterConnectionSheetState.Hidden -> Unit
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
