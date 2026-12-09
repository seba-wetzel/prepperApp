package ar.nuestramerica.prepper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ar.nuestramerica.prepper.ui.theme.Bad
import ar.nuestramerica.prepper.ui.theme.Ok
import ar.nuestramerica.prepper.ui.theme.Warn

@Composable
internal fun StatusChip(
    text: String,
    color: Color,
    background: Color? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val (contentColor, containerColor) = when {
        background != null -> color to background
        color == Bad -> scheme.onPrimaryContainer to scheme.primaryContainer
        color == Warn -> scheme.onTertiaryContainer to scheme.tertiaryContainer
        color == Ok -> scheme.onSecondaryContainer to scheme.secondaryContainer
        else -> color to color.copy(alpha = .12f)
    }
    Text(
        text.uppercase(),
        modifier = Modifier
            .background(containerColor, RoundedCornerShape(2.dp))
            .border(1.dp, contentColor.copy(alpha = .65f), RoundedCornerShape(2.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        color = contentColor,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
    )
}
