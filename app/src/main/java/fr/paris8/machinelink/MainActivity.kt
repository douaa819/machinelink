package fr.paris8.machinelink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import fr.paris8.machinelink.navigation.AppNavigation
import fr.paris8.machinelink.ui.theme.MachineLinkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MachineLinkTheme {
                AppNavigation()
            }
        }
    }
}
