package fr.paris8.machinelink.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import fr.paris8.machinelink.ui.machines.MachinesRoute
import kotlinx.serialization.Serializable

@Serializable
data object Liste : NavKey

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(Liste)

    NavDisplay(
        backStack = backStack,
        modifier = modifier.fillMaxSize(),
        entryProvider = entryProvider {
            entry<Liste> {
                MachinesRoute(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars),
                    onMachineClick = { machineId ->
                        // TODO: Navigation vers l'écran de détail de la machine (MachineId: $machineId)
                    }
                )
            }
        }
    )
}
