package com.agroflow.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun `builds clean description without emojis and parses it back`() {
        val built = buildPublicacionDescription(
            desc = "Tomate chonto fresco de la finca",
            telefono = "300 123 4567",
            ubicacion = "Vereda La Esperanza, Boyacá"
        )

        assertFalse(built.contains("\uD83D"))
        val parsed = parsePublicacionDescription(built)
        assertEquals("Tomate chonto fresco de la finca", parsed.cleanDescription)
        assertEquals("300 123 4567", parsed.phone)
        assertEquals("Vereda La Esperanza, Boyacá", parsed.location)
    }

    @Test
    fun `parses legacy emoji-prefixed description and strips symbols from clean body`() {
        val legacy = "Papa criolla recien cosechada\n\n\uD83D\uDCDE Tel: 311 555 0199\n\uD83D\uDCCD Ubicación: Tunja, Boyacá"

        val parsed = parsePublicacionDescription(legacy)
        assertEquals("Papa criolla recien cosechada", parsed.cleanDescription)
        assertEquals("311 555 0199", parsed.phone)
        assertEquals("Tunja, Boyacá", parsed.location)
        assertFalse(parsed.cleanDescription.contains("\uD83D"))
    }
}
