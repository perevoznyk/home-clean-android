package eu.belgium.perevoznyk.home.clean

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import eu.belgium.perevoznyk.home.clean.reminders.runReminderCheckNow
import eu.belgium.perevoznyk.home.clean.reminders.scheduleReminderWork
import eu.belgium.perevoznyk.home.clean.ui.HomeCleanScreen
import eu.belgium.perevoznyk.home.clean.ui.HomeCleanTheme

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        scheduleReminderWork(this)
        runReminderCheckNow(this)

        setContent {
            HomeCleanTheme {
                HomeCleanScreen()
            }
        }
    }
}
