package hn.pollorey.vendedorforaneo.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import hn.pollorey.vendedorforaneo.PolloReyApp
import java.util.concurrent.TimeUnit

/**
 * Trabajo en segundo plano de WorkManager que sincroniza clientes y facturas pendientes
 * automáticamente cuando Android detecta conectividad de red.
 */
class SyncPendingOperationsWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? PolloReyApp ?: return Result.failure()
        val syncManager = app.container.syncManager
        val outcome = syncManager.syncPendingOperations(includeCatalogRefresh = false)
        return if (outcome.isSuccess) {
            val summary = outcome.getOrNull()
            if (summary != null &&
                (summary.invoicesErrors > 0 || summary.customersErrors > 0 || summary.tasksErrors > 0 || summary.finishesErrors > 0)
            ) {
                Result.retry()
            } else {
                Result.success()
            }
        } else {
            Result.retry()
        }
    }
}

object SyncWorkScheduler {
    private const val IMMEDIATE_SYNC_WORK = "pollorey_sync_immediate"
    private const val PERIODIC_SYNC_WORK = "pollorey_sync_periodic"

    private fun connectedConstraints(): Constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun enqueueImmediateSync(context: Context) {
        val request = OneTimeWorkRequestBuilder<SyncPendingOperationsWorker>()
            .setConstraints(connectedConstraints())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(IMMEDIATE_SYNC_WORK, ExistingWorkPolicy.KEEP, request)
    }

    fun schedulePeriodicSync(context: Context) {
        val request = PeriodicWorkRequestBuilder<SyncPendingOperationsWorker>(15, TimeUnit.MINUTES)
            .setConstraints(connectedConstraints())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(PERIODIC_SYNC_WORK, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
