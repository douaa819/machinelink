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
import fr.paris8.machinelink.ui.ajout.AjoutRoute
import fr.paris8.machinelink.ui.detail.DetailRoute
import fr.paris8.machinelink.ui.machines.MachinesRoute
import kotlinx.serialization.Serializable

@Serializable
data object Liste : NavKey

@Serializable
data class Detail(val machineId: String) : NavKey

@Serializable
data object Ajout : NavKey

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    machineIdFromNotification: String? = null,
    onNotificationConsumed: () -> Unit = {}
) {
    val backStack = rememberNavBackStack(Liste)

    androidx.compose.runtime.LaunchedEffect(machineIdFromNotification) {
        if (machineIdFromNotification != null) {
            val target = Detail(machineIdFromNotification)
            val alreadyPresent = backStack.lastOrNull() == target || backStack.any { it is Detail && it.machineId == machineIdFromNotification }
            if (!alreadyPresent) {
                backStack.add(target)
            }
            onNotificationConsumed()
        }
    }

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
                        val target = Detail(machineId)
                        if (backStack.lastOrNull() != target) {
                            backStack.add(target)
                        }
                    },
                    onAjouterClick = {
                        if (backStack.lastOrNull() != Ajout) {
                            backStack.add(Ajout)
                        }
                    }
                )
            }
            entry<Detail> { key ->
                DetailRoute(
                    machineId = key.machineId,
                    onBackClick = {
                        if (backStack.size > 1) {
                            backStack.remove(key)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars)
                )
            }
            entry<Ajout> { key ->
                AjoutRoute(
                    onBackClick = {
                        if (backStack.size > 1) {
                            backStack.remove(key)
                        }
                    },
                    onSuccess = {
                        if (backStack.size > 1) {
                            backStack.remove(key)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars)
                )
            }
        }
    )
}
