package ar.nuestramerica.prepper.actualizacion

import android.app.Activity
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.core.content.edit
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal sealed interface InAppUpdateUiState {
    data object Hidden : InAppUpdateUiState
    data class Available(val versionCode: Int) : InAppUpdateUiState
    data object ReadyToInstall : InAppUpdateUiState
}

internal class InAppUpdateCoordinator(
    private val activity: ComponentActivity,
    private val updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
    private val notify: (String) -> Unit,
    private val updateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity),
) {
    private val preferences =
        activity.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val _uiState = MutableStateFlow<InAppUpdateUiState>(InAppUpdateUiState.Hidden)

    val uiState = _uiState.asStateFlow()

    private var listenerRegistered = false
    private var checking = false
    private var readyPromptDismissed = false

    private val installStateListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADED -> {
                if (!readyPromptDismissed) {
                    _uiState.value = InAppUpdateUiState.ReadyToInstall
                }
            }

            InstallStatus.FAILED -> {
                _uiState.value = InAppUpdateUiState.Hidden
                notify("No se pudo descargar la actualización")
            }

            InstallStatus.CANCELED -> {
                _uiState.value = InAppUpdateUiState.Hidden
            }
        }
    }

    fun start() {
        if (!listenerRegistered) {
            updateManager.registerListener(installStateListener)
            listenerRegistered = true
        }
        checkForUpdate()
    }

    fun onResume() {
        checkForUpdate()
    }

    fun dismissAvailable(versionCode: Int) {
        preferences.edit { putInt(DISMISSED_VERSION_CODE, versionCode) }
        _uiState.value = InAppUpdateUiState.Hidden
    }

    fun startFlexibleUpdate() {
        _uiState.value = InAppUpdateUiState.Hidden
        updateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                if (
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                ) {
                    val started = runCatching {
                        updateManager.startUpdateFlowForResult(
                            info,
                            updateLauncher,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                        )
                    }.getOrDefault(false)
                    if (!started) {
                        notify("No se pudo iniciar la actualización")
                    }
                } else {
                    notify("La actualización ya no está disponible")
                }
            }
            .addOnFailureListener {
                notify("No se pudo consultar la actualización")
            }
    }

    fun onUpdateFlowResult(resultCode: Int) {
        when (resultCode) {
            Activity.RESULT_OK -> notify("La actualización se está descargando")
            Activity.RESULT_CANCELED -> Unit
            else -> notify("No se pudo iniciar la actualización")
        }
    }

    fun completeUpdate() {
        _uiState.value = InAppUpdateUiState.Hidden
        updateManager.completeUpdate()
            .addOnFailureListener {
                _uiState.value = InAppUpdateUiState.ReadyToInstall
                notify("No se pudo instalar la actualización")
            }
    }

    fun dismissReadyToInstall() {
        readyPromptDismissed = true
        _uiState.value = InAppUpdateUiState.Hidden
    }

    fun dispose() {
        if (listenerRegistered) {
            updateManager.unregisterListener(installStateListener)
            listenerRegistered = false
        }
    }

    private fun checkForUpdate() {
        if (checking) return
        checking = true
        updateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED && !readyPromptDismissed -> {
                        _uiState.value = InAppUpdateUiState.ReadyToInstall
                    }

                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) &&
                        preferences.getInt(DISMISSED_VERSION_CODE, NO_VERSION) !=
                        info.availableVersionCode() -> {
                        _uiState.value =
                            InAppUpdateUiState.Available(info.availableVersionCode())
                    }
                }
            }
            .addOnCompleteListener {
                checking = false
            }
    }

    private companion object {
        const val PREFERENCES_NAME = "in_app_updates"
        const val DISMISSED_VERSION_CODE = "dismissed_version_code"
        const val NO_VERSION = -1
    }
}
