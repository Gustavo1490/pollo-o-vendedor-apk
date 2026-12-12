package hn.pollorey.vendedorforaneo.ui.tasks

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.ui.components.SyncStatusBadge
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.entity.ManagementTaskEntity
import hn.pollorey.vendedorforaneo.data.repository.WorkflowRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncWorkScheduler
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.TaskStatus
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import kotlinx.coroutines.launch
import java.math.BigDecimal

/**
 * Módulo "Encargos de gerencia" (Sección 7).
 * Un encargo nunca se convierte automáticamente en factura ni en venta.
 */
@Composable
fun ManagementTasksScreen(
    workflowRepository: WorkflowRepository,
    connectivityMonitor: ConnectivityMonitor
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val tasks by workflowRepository.observeManagementTasks().collectAsState(initial = emptyList())

    var isRefreshing by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var dialogTarget by remember { mutableStateOf<Pair<ManagementTaskEntity, TaskStatus>?>(null) }

    fun refreshTasks() {
        scope.launch {
            isRefreshing = true
            banner = null
            val res = workflowRepository.fetchManagementTasksFromServer()
            isRefreshing = false
            if (res.isFailure) {
                banner = (res.exceptionOrNull()?.message ?: "No se pudieron actualizar encargos.") to true
            }
        }
    }

    LaunchedEffect(isOnline) {
        if (isOnline) refreshTasks()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Encargos Asignados (${tasks.size})", style = MaterialTheme.typography.titleMedium)
                Button(
                    enabled = isOnline && !isRefreshing,
                    onClick = { refreshTasks() }
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isRefreshing) "Actualizando..." else "Actualizar")
                }
            }
        }

        item {
            NoticeBanner(
                text = "Los encargos de gerencia son trabajos asignados independientes y no generan facturas ni ventas automáticamente."
            )
        }

        if (banner != null) {
            item { NoticeBanner(text = banner!!.first, isError = banner!!.second) }
        }

        if (tasks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Assignment,
                    title = "Sin encargos de gerencia asignados",
                    message = "Cuando Gerencia te asigne un encargo aparecerá aquí con sus instrucciones, destino y productos."
                )
            }
        } else {
            items(tasks, key = { it.remoteId }) { task ->
                ManagementTaskCard(
                    task = task,
                    workflowRepository = workflowRepository,
                    onRequestTransition = { targetStatus ->
                        if (targetStatus == TaskStatus.COMPLETADO || targetStatus == TaskStatus.NO_COMPLETADO) {
                            dialogTarget = task to targetStatus
                        } else {
                            scope.launch {
                                val res = workflowRepository.updateTaskStatus(
                                    taskId = task.remoteId,
                                    newStatus = targetStatus,
                                    resultObservations = task.sellerResult
                                )
                                if (res.isSuccess) {
                                    val (updated, msg) = res.getOrThrow()
                                    if (updated.pendingStatusSync) {
                                        SyncWorkScheduler.enqueueImmediateSync(context)
                                    }
                                    banner = msg to (updated.syncStatus == SyncStatus.ERROR)
                                } else {
                                    banner = (res.exceptionOrNull()?.message ?: "Error al actualizar.") to true
                                }
                            }
                        }
                    }
                )
            }
        }
    }

    if (dialogTarget != null) {
        val (task, targetStatus) = dialogTarget!!
        TaskResultDialog(
            task = task,
            targetStatus = targetStatus,
            onDismiss = { dialogTarget = null },
            onConfirm = { notes ->
                dialogTarget = null
                scope.launch {
                    val res = workflowRepository.updateTaskStatus(
                        taskId = task.remoteId,
                        newStatus = targetStatus,
                        resultObservations = notes
                    )
                    if (res.isSuccess) {
                        val (updated, msg) = res.getOrThrow()
                        if (updated.pendingStatusSync) {
                            SyncWorkScheduler.enqueueImmediateSync(context)
                        }
                        banner = msg to (updated.syncStatus == SyncStatus.ERROR)
                    } else {
                        banner = (res.exceptionOrNull()?.message ?: "Error al reportar encargo.") to true
                    }
                }
            }
        )
    }
}

@Composable
private fun ManagementTaskCard(
    task: ManagementTaskEntity,
    workflowRepository: WorkflowRepository,
    onRequestTransition: (TaskStatus) -> Unit
) {
    val lines = remember(task.linesJson) { workflowRepository.parseTaskLines(task.linesJson) }
    val status = TaskStatus.fromCode(task.statusCode)
    val (bg, fg) = when (status) {
        TaskStatus.COMPLETADO -> PolloReyColors.SuccessSoft to PolloReyColors.SuccessGreen
        TaskStatus.EN_EJECUCION, TaskStatus.RECIBIDO -> PolloReyColors.InfoSoft to PolloReyColors.InfoBlue
        TaskStatus.NO_COMPLETADO, TaskStatus.CANCELADO -> PolloReyColors.ErrorSoft to PolloReyColors.ErrorRed
        TaskStatus.PENDIENTE -> PolloReyColors.WarningSoft to PolloReyColors.WarningAmber
    }

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${task.code} • ${Formatters.formatIsoDate(task.scheduledDate)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = PolloReyColors.CrimsonPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(task.subject, style = MaterialTheme.typography.titleMedium)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = task.statusLabel,
                        color = fg,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (task.pendingStatusSync || task.syncStatus != SyncStatus.SYNCED) {
                    SyncStatusBadge(status = task.syncStatus)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        if (task.routeDestination.isNotBlank()) {
            Text("Ruta / Destino: ${task.routeDestination}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        if (task.vehicleName.isNotBlank()) {
            Text("Vehículo: ${task.vehicleName}", style = MaterialTheme.typography.bodyMedium, color = PolloReyColors.TextSecondary)
        }
        if (task.assignedByName.isNotBlank()) {
            Text("Asignado por: ${task.assignedByName}", style = MaterialTheme.typography.labelMedium, color = PolloReyColors.TextSecondary)
        }
        if (task.description.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(task.description, style = MaterialTheme.typography.bodyMedium)
        }
        if (task.instructions.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            NoticeBanner(text = "Instrucciones: ${task.instructions}")
        }

        if (lines.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(6.dp))
            Text("Productos incluidos en el encargo:", style = MaterialTheme.typography.labelLarge)
            lines.forEach { line ->
                val unit = UnitOfMeasure.fromBackend(line.unidad, null)
                val qty = Formatters.parseDecimal(line.cantidad) ?: BigDecimal.ZERO
                Text(
                    text = "• ${line.productoNombre}: ${Formatters.quantity(qty, unit)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (task.sellerResult.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Observación vendedor: ${task.sellerResult}",
                style = MaterialTheme.typography.bodyMedium,
                color = PolloReyColors.InfoBlue,
                fontWeight = FontWeight.Medium
            )
        }

        if (task.syncError.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(task.syncError, style = MaterialTheme.typography.labelMedium, color = PolloReyColors.ErrorRed)
        }

        // Acciones disponibles según estado del encargo
        if (status != TaskStatus.COMPLETADO && status != TaskStatus.NO_COMPLETADO && status != TaskStatus.CANCELADO) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (status) {
                    TaskStatus.PENDIENTE -> {
                        Button(
                            onClick = { onRequestTransition(TaskStatus.RECIBIDO) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Confirmar recibido")
                        }
                    }
                    TaskStatus.RECIBIDO -> {
                        Button(
                            onClick = { onRequestTransition(TaskStatus.EN_EJECUCION) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Iniciar ejecución")
                        }
                    }
                    TaskStatus.EN_EJECUCION -> {
                        Button(
                            onClick = { onRequestTransition(TaskStatus.COMPLETADO) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Completado")
                        }
                        OutlinedButton(
                            onClick = { onRequestTransition(TaskStatus.NO_COMPLETADO) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("No completado", color = PolloReyColors.ErrorRed)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun TaskResultDialog(
    task: ManagementTaskEntity,
    targetStatus: TaskStatus,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var notes by remember { mutableStateOf(task.sellerResult) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Reportar encargo: ${targetStatus.displayName}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${task.code} – ${task.subject}", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observaciones / resultado") },
                    placeholder = { Text("Describe entrega, firma o incidencia...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(notes) }) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
