package it.ioon.bancamovilboro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import it.ioon.bancamovilboro.auth.BiometricAuthenticator
import it.ioon.bancamovilboro.support.data.SupportContactLauncherAndroidInit
import it.ioon.bancamovilboro.auth.BiometricPreferences
import it.ioon.bancamovilboro.auth.SessionPreferences
import it.ioon.bancamovilboro.theme.DarkModePreferences
import it.ioon.bancamovilboro.notifications.data.NotificationInboxPreferences
import it.ioon.bancamovilboro.notifications.data.NotificationReadPreferences
import it.ioon.bancamovilboro.notifications.data.NotificationSoundPreferences
import it.ioon.bancamovilboro.notifications.data.NotificationsDedupPreferences
import it.ioon.bancamovilboro.notifications.sound.NotificationSoundCache
import it.ioon.bancamovilboro.notifications.sound.NotificationSoundPlayerAndroidInit
import it.ioon.bancamovilboro.notifications.system.SystemNotificationPresenter
import it.ioon.bancamovilboro.notifications.work.BoroNotificationWorkScheduler

class MainActivity : FragmentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        DarkModePreferences.init(applicationContext)
        BiometricPreferences.init(applicationContext)
        SessionPreferences.init(applicationContext)
        NotificationsDedupPreferences.init(applicationContext)
        NotificationReadPreferences.init(applicationContext)
        NotificationSoundPreferences.init(applicationContext)
        NotificationInboxPreferences.init(applicationContext)
        NotificationSoundCache.init(applicationContext)
        NotificationSoundPlayerAndroidInit.init(applicationContext)
        SystemNotificationPresenter.init(applicationContext)
        BiometricAuthenticator.init(this)
        SupportContactLauncherAndroidInit(applicationContext)

        requestPostNotificationsIfNeeded()
        BoroNotificationWorkScheduler.schedule(applicationContext)

        setContent {
            App()
        }
    }

    private fun requestPostNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
