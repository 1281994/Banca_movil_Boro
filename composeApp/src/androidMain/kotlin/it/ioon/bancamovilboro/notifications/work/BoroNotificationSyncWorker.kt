package it.ioon.bancamovilboro.notifications.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import it.ioon.bancamovilboro.auth.SessionPreferences
import it.ioon.bancamovilboro.auth.UserSessionCache
import it.ioon.bancamovilboro.notifications.NotificationDeliveryCoordinator
import it.ioon.bancamovilboro.notifications.data.NotificationUserScope

/**
 * Revisa la sesión guardada y entrega notificaciones aunque la app esté en segundo plano.
 */
class BoroNotificationSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val session = SessionPreferences.loadSession() ?: return Result.success()
        NotificationUserScope.setActiveUser(session.userId)
        UserSessionCache.syncFromLogin(session)
        NotificationDeliveryCoordinator.syncDeliverAndNotify(session.estadosCuenta)
        return Result.success()
    }
}
