package fr.paris8.machinelink.ui.machines

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.paris8.machinelink.R

@Composable
fun MachinesRoute(
    onMachineClick: (String) -> Unit,
    onAjouterClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MachinesViewModel = viewModel(factory = MachinesViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var showRefuseMessage by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            showRefuseMessage = true
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            val granted = ContextCompat.checkSelfPermission(context, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                showPermissionDialog = true
            }
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text(text = stringResource(id = R.string.notification_permission_title)) },
            text = { Text(text = stringResource(id = R.string.notification_permission_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                ) {
                    Text(text = stringResource(id = android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPermissionDialog = false
                        showRefuseMessage = true
                    }
                ) {
                    Text(text = stringResource(id = android.R.string.cancel))
                }
            }
        )
    }

    if (showRefuseMessage) {
        val refuseText = stringResource(id = R.string.notification_permission_refuse_message)
        val settingsText = stringResource(id = R.string.notification_permission_settings_action)
        LaunchedEffect(showRefuseMessage) {
            val result = snackbarHostState.showSnackbar(
                message = refuseText,
                actionLabel = settingsText
            )
            if (result == SnackbarResult.ActionPerformed) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }
            showRefuseMessage = false
        }
    }

    MachinesScreen(
        uiState = uiState,
        modifier = modifier,
        onMachineClick = onMachineClick,
        onAjouterClick = onAjouterClick,
        onRetry = { viewModel.retry() },
        snackbarHostState = snackbarHostState
    )
}
