package hn.pollorey.vendedorforaneo.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.PrintDisabled
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.domain.model.PrintStatus
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.printer.PrinterConnectionState

/**
 * Ícono/badge compacto de estado real de la impresora Zebra ZQ320 en la barra superior global.
 */
@Composable
fun PrinterStatusIconBadge(
    isConnected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isConnected) Color(0xFF15803D) else Color(0xFF475569),
        border = BorderStroke(
            width = if (isConnected) 1.5.dp else 1.dp,
            color = if (isConnected) Color(0xFF86EFAC) else Color(0xFFCBD5E1)
        ),
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isConnected) Icons.Default.Print else Icons.Default.PrintDisabled,
            contentDescription = if (isConnected) {
                "Impresora conectada"
            } else {
                "Impresora desconectada. Tocar para reconectar"
            },
            tint = if (isConnected) Color.White else Color(0xFFE2E8F0),
            modifier = Modifier
                .padding(7.dp)
                .size(18.dp)
        )
    }
}

/**
 * Indicador permanente de conectividad real, estado de sincronización, ruta activa e impresora Zebra ZQ320.
 */
@Composable
fun OfflineStatusBanner(
    routeStatus: RouteStatus?,
    printerState: PrinterConnectionState,
    isOnline: Boolean = false,
    isSyncing: Boolean = false,
    pendingCount: Int = 0,
    conflictCount: Int = 0,
    onSyncClick: (() -> Unit)? = null,
    onPrinterClick: (() -> Unit)? = null
) {
    val barBg = when {
        conflictCount > 0 -> Color(0xFF991B1B)
        isSyncing -> Color(0xFF1D4ED8)
        isOnline -> Color(0xFF15803D)
        else -> Color(0xFFEA580C)
    }
    val statusIcon = when {
        conflictCount > 0 -> Icons.Default.Warning
        isSyncing -> Icons.Default.Sync
        isOnline -> Icons.Default.CloudDone
        else -> Icons.Default.CloudOff
    }
    val statusText = when {
        isSyncing -> "Sincronizando ($pendingCount)..."
        conflictCount > 0 -> "Conflicto ($conflictCount) · Revisar en Historial"
        isOnline && pendingCount > 0 -> "En línea · $pendingCount pendiente(s) por subir"
        isOnline -> "En línea · Todo sincronizado"
        else -> "Sin conexión — $pendingCount operaciones guardadas en el teléfono"
    }
    val textColor = Color.White

    Surface(
        color = barBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = { onSyncClick?.invoke() },
                enabled = onSyncClick != null && !isSyncing,
                color = Color.Transparent,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = statusText,
                        tint = textColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        color = textColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (routeStatus == RouteStatus.EN_RUTA) {
                    Surface(
                        color = PolloReyColors.SuccessGreen,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "RUTA ACTIVA",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (onPrinterClick != null) {
                    val isConnected = printerState is PrinterConnectionState.Connected
                    Surface(
                        onClick = onPrinterClick,
                        color = if (isConnected) PolloReyColors.SuccessGreen.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = "Impresora",
                                tint = if (isConnected) Color(0xFF86EFAC) else Color(0xFFE2E8F0),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isConnected) "ZQ320 OK" else "BT",
                                color = if (isConnected) Color(0xFF86EFAC) else Color(0xFFE2E8F0),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SyncStatusBadge(status: SyncStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        SyncStatus.SYNCED -> PolloReyColors.SuccessSoft to PolloReyColors.SuccessGreen
        SyncStatus.SYNCING -> PolloReyColors.InfoSoft to PolloReyColors.InfoBlue
        SyncStatus.PENDING -> PolloReyColors.WarningSoft to PolloReyColors.WarningAmber
        SyncStatus.CONFLICT -> PolloReyColors.ErrorSoft to PolloReyColors.ErrorRed
        SyncStatus.ERROR -> PolloReyColors.ErrorSoft to PolloReyColors.ErrorRed
    }
    Surface(color = bg, shape = RoundedCornerShape(6.dp), modifier = modifier) {
        Text(
            text = status.displayName,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun RouteStatusChip(status: RouteStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        RouteStatus.SIN_CARGA -> Color(0xFFE5E7EB) to Color(0xFF374151)
        RouteStatus.SOLICITUD_PENDIENTE -> PolloReyColors.WarningSoft to PolloReyColors.WarningAmber
        RouteStatus.CARGA_APROBADA -> PolloReyColors.InfoSoft to PolloReyColors.InfoBlue
        RouteStatus.CHEQUEO_SALIDA_PENDIENTE -> PolloReyColors.WarningSoft to PolloReyColors.WarningAmber
        RouteStatus.CARGA_CONFIRMADA -> PolloReyColors.InfoSoft to PolloReyColors.InfoBlue
        RouteStatus.EN_RUTA -> PolloReyColors.SuccessSoft to PolloReyColors.SuccessGreen
        RouteStatus.REGRESO_PENDIENTE_SYNC -> PolloReyColors.ErrorSoft to PolloReyColors.ErrorRed
        RouteStatus.REGRESO_PENDIENTE_CHEQUEO -> PolloReyColors.AmberSoft to PolloReyColors.AmberDark
        RouteStatus.FINALIZADA -> Color(0xFFE5E7EB) to Color(0xFF374151)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalShipping,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = status.displayName.uppercase(),
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PrintStatusBadge(status: PrintStatus, printCount: Int = 0) {
    val (bg, fg) = when (status) {
        PrintStatus.IMPRESA -> PolloReyColors.SuccessSoft to PolloReyColors.SuccessGreen
        PrintStatus.REIMPRESA -> PolloReyColors.InfoSoft to PolloReyColors.InfoBlue
        PrintStatus.PENDIENTE -> PolloReyColors.WarningSoft to PolloReyColors.WarningAmber
        PrintStatus.ERROR -> PolloReyColors.ErrorSoft to PolloReyColors.ErrorRed
    }
    val label = if (printCount > 1) "${status.displayName} ($printCount)" else status.displayName
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PolloReyColors.CardWhite),
        border = BorderStroke(1.dp, PolloReyColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PolloReyColors.TextPrimary
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
            content()
        }
    }
}

@Composable
fun KpiTile(
    label: String,
    value: String,
    accentColor: Color = PolloReyColors.CrimsonPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PolloReyColors.CardWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PolloReyColors.BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PolloReyColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = PolloReyColors.CrimsonPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, if (enabled) PolloReyColors.CrimsonPrimary else PolloReyColors.BorderSubtle)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun NoticeBanner(
    text: String,
    isWarning: Boolean = false,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when {
        isError -> Triple(PolloReyColors.ErrorSoft, PolloReyColors.ErrorRed, Icons.Default.Warning)
        isWarning -> Triple(PolloReyColors.WarningSoft, PolloReyColors.WarningAmber, Icons.Default.Warning)
        else -> Triple(PolloReyColors.InfoSoft, PolloReyColors.InfoBlue, Icons.Default.Info)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                color = fg,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    SectionCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PolloReyColors.TextSecondary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PolloReyColors.TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = PolloReyColors.TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                PrimaryActionButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) PolloReyColors.ErrorRed else PolloReyColors.CrimsonPrimary
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * Vista previa fiel del recibo térmico de 80 mm (48 columnas / 72 mm imprimibles).
 */
@Composable
fun ThermalPaperPreview(
    previewText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFFFFFDF7),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFFD6D3C9))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            Text(
                text = previewText,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = Color(0xFF1A1A1A)
            )
        }
    }
}
