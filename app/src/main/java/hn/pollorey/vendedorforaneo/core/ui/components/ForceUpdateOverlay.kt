package hn.pollorey.vendedorforaneo.core.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import hn.pollorey.vendedorforaneo.BuildConfig
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.update.AppVersionState

@Composable
fun MandatoryUpdateBanner(state: AppVersionState) {
    val context = LocalContext.current
    val cleanVersion = state.latestVersionName
        .trim()
        .removePrefix("v")
        .removePrefix("V")
        .ifBlank { state.minVersionCode.toString() }

    Surface(
        color = Color(0xFFD97706),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Nueva versión v$cleanVersion disponible. Actualiza al finalizar tu ruta.",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val targetUrl = state.downloadUrl.ifBlank { "https://www.depositoolanchito.com/" }
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF92400E)
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text(
                    text = "Descargar",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun ForceUpdateOverlay(state: AppVersionState) {
    val context = LocalContext.current
    var openError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { /* Bloqueado: actualización obligatoria */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        BackHandler(enabled = true) {
            // Bloquea el botón Atrás mientras la actualización obligatoria esté activa
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PolloReyColors.SurfaceBackground)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = PolloReyColors.CrimsonPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = null,
                            tint = PolloReyColors.CrimsonPrimary,
                            modifier = Modifier
                                .padding(16.dp)
                                .size(48.dp)
                        )
                    }

                    Text(
                        text = "Actualización obligatoria",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PolloReyColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    val cleanLatest = state.latestVersionName
                        .trim()
                        .removePrefix("v")
                        .removePrefix("V")
                        .ifBlank { state.minVersionCode.toString() }

                    Surface(
                        color = PolloReyColors.InfoBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Tu versión actual: v${BuildConfig.VERSION_NAME} (código ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = PolloReyColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Versión requerida: v$cleanLatest (código ${state.minVersionCode})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = PolloReyColors.InfoBlue,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Text(
                        text = state.updateMessage.ifBlank {
                            "Hay una nueva versión obligatoria de la aplicación. Descárgala e instálala para continuar trabajando."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (!openError.isNullOrBlank()) {
                        NoticeBanner(text = openError!!, isError = true)
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            val targetUrl = state.downloadUrl.ifBlank { "https://www.depositoolanchito.com/" }
                            val res = runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                            if (res.isFailure) {
                                openError = "No se pudo abrir el navegador. Ingresa a $targetUrl"
                            } else {
                                openError = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PolloReyColors.CrimsonPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = "Descargar actualización",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
