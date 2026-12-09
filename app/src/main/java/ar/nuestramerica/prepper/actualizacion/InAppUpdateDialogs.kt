package ar.nuestramerica.prepper.actualizacion

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
internal fun InAppUpdateDialogs(
    state: InAppUpdateUiState,
    startUpdate: () -> Unit,
    dismissAvailable: (Int) -> Unit,
    installUpdate: () -> Unit,
    dismissInstallation: () -> Unit,
) {
    when (state) {
        InAppUpdateUiState.Hidden -> Unit

        is InAppUpdateUiState.Available -> {
            AlertDialog(
                onDismissRequest = { dismissAvailable(state.versionCode) },
                title = { Text("Actualización disponible") },
                text = {
                    Text(
                        "Hay una nueva versión de Prepper App. Podés descargarla desde Google Play y seguir usando la app mientras se prepara."
                    )
                },
                confirmButton = {
                    TextButton(onClick = startUpdate) {
                        Text("Actualizar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { dismissAvailable(state.versionCode) }) {
                        Text("Ahora no")
                    }
                },
            )
        }

        InAppUpdateUiState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = dismissInstallation,
                title = { Text("Actualización lista") },
                text = {
                    Text(
                        "La descarga terminó. Para instalarla, Prepper App se cerrará y volverá a abrir con la nueva versión."
                    )
                },
                confirmButton = {
                    TextButton(onClick = installUpdate) {
                        Text("Instalar ahora")
                    }
                },
                dismissButton = {
                    TextButton(onClick = dismissInstallation) {
                        Text("Más tarde")
                    }
                },
            )
        }
    }
}
