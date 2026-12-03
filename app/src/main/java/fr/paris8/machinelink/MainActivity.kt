package fr.paris8.machinelink

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import fr.paris8.machinelink.data.MachineNotificationManager
import fr.paris8.machinelink.navigation.AppNavigation
import fr.paris8.machinelink.ui.theme.MachineLinkTheme

class MainActivity : ComponentActivity() {

    private val machineIdIntentState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            val machineId = intent?.getStringExtra(MachineNotificationManager.EXTRA_MACHINE_ID)
            if (machineId != null) {
                machineIdIntentState.value = machineId
                intent?.removeExtra(MachineNotificationManager.EXTRA_MACHINE_ID)
            }
        }
        setContent {
            MachineLinkTheme {
                AppNavigation(
                    machineIdFromNotification = machineIdIntentState.value,
                    onNotificationConsumed = {
                        machineIdIntentState.value = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val machineId = intent.getStringExtra(MachineNotificationManager.EXTRA_MACHINE_ID)
        if (machineId != null) {
            machineIdIntentState.value = machineId
            intent.removeExtra(MachineNotificationManager.EXTRA_MACHINE_ID)
        }
    }
}
