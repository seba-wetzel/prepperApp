package ar.nuestramerica.prepper.despensa

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import ar.nuestramerica.prepper.ui.format.dateFormat
import ar.nuestramerica.prepper.ui.format.parseDateOrNull
import ar.nuestramerica.prepper.ui.format.toArgentineDateInput
import java.time.LocalDate

@Composable
internal fun ExpirationDateField(
    value: String,
    label: String,
    guidance: String,
    onValueChange: (String) -> Unit,
) {
    val context = LocalContext.current
    val parsed = value.parseDateOrNull()
    val digits = value.filter(Char::isDigit)
    val complete = digits.length == 6 || digits.length == 8
    val invalid = complete && parsed == null
    OutlinedTextField(
        value = digits,
        onValueChange = { input ->
            val next = input.filter(Char::isDigit)
            if (next.length <= 8) onValueChange(next)
        },
        visualTransformation = ArgentineDateMask,
        label = { Text(label) },
        placeholder = { Text("DD/MM/AAAA") },
        supportingText = {
            Text(
                if (invalid) "Revisá el día y el mes." else guidance,
                modifier = Modifier.semantics {
                    if (invalid) liveRegion = LiveRegionMode.Polite
                },
            )
        },
        isError = invalid,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        trailingIcon = {
            IconButton(
                onClick = {
                    val initial = parsed ?: LocalDate.now()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            onValueChange(LocalDate.of(year, month + 1, day).format(dateFormat).filter(Char::isDigit))
                        },
                        initial.year,
                        initial.monthValue - 1,
                        initial.dayOfMonth,
                    ).show()
                },
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = "Elegir fecha en el calendario")
            }
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
    )
    if (value.isNotBlank()) {
        TextButton(onClick = { onValueChange("") }) { Text("Quitar fecha") }
    }
}

internal object ArgentineDateMask : VisualTransformation, OffsetMapping {
    override fun filter(text: AnnotatedString) =
        TransformedText(AnnotatedString(text.text.toArgentineDateInput()), this)

    // Las barras solo existen en pantalla. Ambos lados de cada barra
    // corresponden a la misma posición entre dígitos.
    override fun originalToTransformed(offset: Int) = when {
        offset <= 2 -> offset
        offset <= 4 -> offset + 1
        else -> offset + 2
    }

    override fun transformedToOriginal(offset: Int) = when {
        offset <= 2 -> offset
        offset <= 5 -> offset - 1
        else -> offset - 2
    }
}
