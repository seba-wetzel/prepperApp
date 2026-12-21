package ar.nuestramerica.prepper.tareas

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import ar.nuestramerica.prepper.MaintenanceTask
import ar.nuestramerica.prepper.SMN_TASK_ID

@Composable
internal fun SmnButton(task: MaintenanceTask, markOnOpen: Boolean, onComplete: () -> Unit) {
    if (task.id != SMN_TASK_ID || !task.active) return

    val context = LocalContext.current
    var failed by remember { mutableStateOf(false) }
    OutlinedButton(onClick = {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.argentina.gob.ar/smn"))
        failed = try {
            context.startActivity(intent)
            false
        } catch (_: ActivityNotFoundException) {
            true
        } catch (_: SecurityException) {
            true
        }
        if (!failed && markOnOpen) onComplete()
    }) {
        Text("Abrir SMN")
    }
    if (failed) {
        Text(
            "No se pudo abrir el sitio del SMN. Verificá que tengas un navegador habilitado.",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    } else if (markOnOpen) {
        Text("Al abrir el sitio, la tarea se marcará como hecha.", style = MaterialTheme.typography.bodySmall)
    }
}
