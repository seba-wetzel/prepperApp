package ar.nuestramerica.prepper.despensa

import androidx.compose.ui.text.AnnotatedString
import ar.nuestramerica.prepper.ui.format.parseDateOrNull
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArgentineDateMaskTest {
    @Test
    fun cursorTracksDigitsWhileTypingAndDeleting() {
        val digits = "31122027"
        val expected = listOf("", "3", "31", "31/1", "31/12", "31/12/2", "31/12/20", "31/12/202", "31/12/2027")
        expected.forEachIndexed { length, display ->
            val result = ArgentineDateMask.filter(AnnotatedString(digits.take(length)))
            assertEquals(display, result.text.text)
            val mapping = result.offsetMapping
            for (cursor in 0..length) {
                val visual = mapping.originalToTransformed(cursor)
                assertEquals(cursor, mapping.transformedToOriginal(visual))
                assertEquals(cursor, display.take(visual).count(Char::isDigit))
            }
            for (cursor in 0..display.length) {
                assertEquals(display.take(cursor).count(Char::isDigit), mapping.transformedToOriginal(cursor))
            }
        }
    }

    @Test
    fun acceptsShortAndFullYearsAndRejectsInvalidDates() {
        assertEquals(LocalDate.of(2028, 2, 29), "290228".parseDateOrNull())
        assertEquals(LocalDate.of(2028, 2, 29), "29022028".parseDateOrNull())
        assertNull("29022027".parseDateOrNull())
        assertNull("2902202".parseDateOrNull())
    }
}
