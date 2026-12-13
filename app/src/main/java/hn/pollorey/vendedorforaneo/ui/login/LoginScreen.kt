package hn.pollorey.vendedorforaneo.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.BuildConfig
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.network.ServerConfigManager
import hn.pollorey.vendedorforaneo.core.session.SecureSessionStore
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.MandatoryUpdateBanner
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.OfflineStatusBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SecondaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.update.AppVersionState
import hn.pollorey.vendedorforaneo.data.repository.CatalogRepository
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.repository.SessionRepository
import hn.pollorey.vendedorforaneo.data.repository.WorkflowRepository
import hn.pollorey.vendedorforaneo.printer.PrinterConnectionState
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    sessionRepository: SessionRepository,
    catalogRepository: CatalogRepository,
    routeRepository: RouteOperationsRepository,
    workflowRepository: WorkflowRepository,
    sessionStore: SecureSessionStore,
    serverConfigManager: ServerConfigManager,
    connectivityMonitor: ConnectivityMonitor,
    pendingCount: Int = 0,
    externalErrorMessage: String? = null,
    mandatoryUpdateBannerState: AppVersionState? = null,
    onLoginSuccess: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val savedSession by sessionRepository.observeSession().collectAsState(initial = null)
    val serverConfig by serverConfigManager.config.collectAsState()

    var username by remember { mutableStateOf(savedSession?.username ?: "vendedor") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var showServerDialog by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }
    val focusManager = LocalFocusManager.current
    val passwordFocusRequester = remember { FocusRequester() }

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf(externalErrorMessage) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(externalErrorMessage) {
        if (!externalErrorMessage.isNullOrBlank()) {
            errorMessage = externalErrorMessage
        }
    }

    val submitLogin: () -> Unit = {
        if (!isLoading) {
            focusManager.clearFocus()
            scope.launch {
                isLoading = true
                errorMessage = null
                statusMessage = "Validando credenciales en servidor..."
                try {
                    val loginRes = sessionRepository.loginOnline(username = username, password = password)
                    if (loginRes.isSuccess) {
                        val logged = loginRes.getOrThrow()
                        statusMessage = "Descargando catálogo, solicitudes, encargos e inventario..."
                        runCatching { catalogRepository.syncCatalogFromServer(forceFull = false) }
                        runCatching {
                            routeRepository.fetchCentralWarehouseAndVehicleLoad(
                                sellerName = logged.sellerName,
                                vehicleLabel = logged.vehicleId
                            )
                        }
                        runCatching { workflowRepository.fetchLoadRequestsFromServer() }
                        runCatching { workflowRepository.fetchManagementTasksFromServer() }
                        onLoginSuccess()
                    } else {
                        statusMessage = null
                        errorMessage = loginRes.exceptionOrNull()?.message ?: "Error al iniciar sesión."
                    }
                } catch (t: Throwable) {
                    statusMessage = null
                    errorMessage = "No se pudo completar el inicio de sesión. Intente de nuevo."
                } finally {
                    isLoading = false
                }
            }
        }
    }

    val canResumeOffline = savedSession?.offlineAuthorized == true && sessionRepository.hasOfflineAuthorizedSession()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PolloReyColors.SurfaceBackground)
            .navigationBarsPadding()
            .imePadding()
    ) {
        OfflineStatusBanner(
            routeStatus = null,
            printerState = PrinterConnectionState.Disconnected,
            isOnline = isOnline,
            pendingCount = pendingCount
        )

        if (mandatoryUpdateBannerState != null) {
            MandatoryUpdateBanner(state = mandatoryUpdateBannerState)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Encabezado institucional limpio
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PolloReyColors.CrimsonPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(34.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "DEPÓSITO OLANCHITO",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Distribuidora Pollo Rey • Olanchito, Yoro",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = PolloReyColors.AmberSoft,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (BuildConfig.DEBUG) {
                                "VENDEDORES FORÁNEOS • ${BuildConfig.API_ENV_NAME}"
                            } else {
                                "VENDEDORES FORÁNEOS"
                            },
                            color = PolloReyColors.AmberDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Estado de conexión con servidor central Django
            SectionCard(title = "Conexión con Sistema Central Django") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = if (isOnline) PolloReyColors.SuccessGreen else PolloReyColors.WarningAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isOnline) "Red disponible (Wi-Fi / Datos)" else "Sin conexión (Modo offline)",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isOnline) PolloReyColors.SuccessGreen else PolloReyColors.WarningAmber
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (BuildConfig.DEBUG && serverConfig.isLocalMode) {
                        "Servidor: Local (${serverConfig.localIpUrl})"
                    } else {
                        "Servidor: Producción (depositoolanchito.com)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PolloReyColors.TextSecondary
                )

                if (BuildConfig.DEBUG && serverConfig.isLocalMode) {
                    Spacer(Modifier.height(8.dp))
                    NoticeBanner(
                        text = "Conectado a Servidor Local: ${serverConfig.localIpUrl}",
                        isError = false
                    )
                }
            }

            // Formulario de inicio de sesión Django
            SectionCard(
                title = "Acceso del Vendedor",
                subtitle = "Ingrese sus credenciales del sistema central Django. La primera autenticación requiere conexión."
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        errorMessage = null
                    },
                    label = { Text("Usuario Django") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() }
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Mostrar contraseña"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submitLogin() }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(passwordFocusRequester)
                )

                if (statusMessage != null) {
                    Spacer(Modifier.height(10.dp))
                    NoticeBanner(text = statusMessage!!)
                }

                if (errorMessage != null) {
                    Spacer(Modifier.height(10.dp))
                    NoticeBanner(text = errorMessage!!, isError = true)
                }

                Spacer(Modifier.height(14.dp))

                PrimaryActionButton(
                    text = if (isLoading) "AUTENTICANDO Y DESCARGANDO..." else "INICIAR SESIÓN EN DJANGO",
                    icon = Icons.AutoMirrored.Filled.Login,
                    enabled = !isLoading,
                    onClick = submitLogin
                )

                if (canResumeOffline) {
                    Spacer(Modifier.height(10.dp))
                    SecondaryActionButton(
                        text = "Continuar en modo offline (${savedSession?.sellerName ?: ""})",
                        icon = Icons.Default.CloudOff,
                        enabled = !isLoading,
                        onClick = {
                            scope.launch {
                                val res = sessionRepository.resumeOfflineSession()
                                if (res.isSuccess) {
                                    onLoginSuccess()
                                } else {
                                    errorMessage = res.exceptionOrNull()?.message
                                }
                            }
                        }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PolloReyColors.CardWhite,
                border = BorderStroke(1.dp, PolloReyColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Seguridad de sesión",
                        style = MaterialTheme.typography.labelLarge,
                        color = PolloReyColors.TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "• Los tokens JWT se cifran mediante Android Keystore.\n" +
                            "• Nunca se guardan contraseñas en texto plano.\n" +
                            "• Tras autenticarse en línea, podrá operar offline en ruta.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Versión instalada: v${BuildConfig.VERSION_NAME} (código ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodySmall,
                    color = PolloReyColors.TextSecondary,
                    modifier = if (BuildConfig.DEBUG) {
                        Modifier
                            .clickable {
                                versionTapCount++
                                if (versionTapCount >= 5) {
                                    versionTapCount = 0
                                    showServerDialog = true
                                }
                            }
                            .padding(vertical = 8.dp)
                    } else {
                        Modifier.padding(vertical = 8.dp)
                    }
                )
                if (BuildConfig.DEBUG) {
                    IconButton(
                        onClick = { showServerDialog = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configuración de Servidor",
                            tint = PolloReyColors.TextSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (BuildConfig.DEBUG && showServerDialog) {
        var selectedLocalMode by remember(serverConfig) { mutableStateOf(serverConfig.isLocalMode) }
        var localUrlInput by remember(serverConfig) { mutableStateOf(serverConfig.localIpUrl) }
        var validationError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("Configuración de Servidor (Pruebas)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedLocalMode = false
                                validationError = null
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !selectedLocalMode,
                            onClick = {
                                selectedLocalMode = false
                                validationError = null
                            }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Producción (depositoolanchito.com)")
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedLocalMode = true
                                validationError = null
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedLocalMode,
                            onClick = {
                                selectedLocalMode = true
                                validationError = null
                            }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Servidor Local (Wi-Fi)")
                    }

                    if (selectedLocalMode) {
                        OutlinedTextField(
                            value = localUrlInput,
                            onValueChange = {
                                localUrlInput = it
                                validationError = null
                            },
                            label = { Text("URL Servidor Local") },
                            placeholder = { Text("http://192.168.1.100:8000/") },
                            singleLine = true,
                            isError = validationError != null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            color = PolloReyColors.ErrorRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = localUrlInput.trim()
                        if (selectedLocalMode) {
                            if (!trimmed.startsWith("http://") || !trimmed.endsWith("/")) {
                                validationError = "La URL local debe comenzar con http:// y terminar en / (ej. http://192.168.1.100:8000/)."
                                return@Button
                            }
                        }
                        serverConfigManager.saveConfig(
                            isLocalMode = selectedLocalMode,
                            localIpUrl = trimmed.ifBlank { ServerConfigManager.DEFAULT_LOCAL_URL }
                        )
                        scope.launch {
                            sessionRepository.clearLocalSessionAndOperationalData()
                        }
                        statusMessage = if (selectedLocalMode) {
                            "Entorno cambiado a Servidor Local ($trimmed). Sesión anterior limpiada."
                        } else {
                            "Entorno cambiado a Producción (depositoolanchito.com). Sesión anterior limpiada."
                        }
                        errorMessage = null
                        showServerDialog = false
                    }
                ) {
                    Text("Guardar y limpiar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
