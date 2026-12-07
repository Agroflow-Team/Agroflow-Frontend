package com.agroflow.feature.auth.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClienteRegistrationValidatorTest {

    @Test
    fun `rejects completely blank registration`() {
        val result = ClienteRegistrationValidator.validate(nombre = "", correo = "", clave = "")

        assertFalse(result.isValid)
        assertEquals("El nombre completo es obligatorio", result.nombreError)
        assertEquals("El correo electrónico es obligatorio", result.correoError)
        assertEquals("La contraseña es obligatoria", result.claveError)
    }

    @Test
    fun `rejects whitespace-only fields`() {
        val result = ClienteRegistrationValidator.validate(nombre = "   ", correo = "  ", clave = "      ")

        assertFalse(result.isValid)
        assertEquals("El nombre completo es obligatorio", result.nombreError)
        assertEquals("El correo electrónico es obligatorio", result.correoError)
        assertEquals("La contraseña es obligatoria", result.claveError)
    }

    @Test
    fun `rejects invalid email format`() {
        val result = ClienteRegistrationValidator.validate(
            nombre = "Juan Pérez",
            correo = "correo-invalido",
            clave = "password123"
        )

        assertFalse(result.isValid)
        assertNull(result.nombreError)
        assertEquals("Ingresa un correo electrónico válido", result.correoError)
        assertNull(result.claveError)
    }

    @Test
    fun `rejects password shorter than minimum length`() {
        val result = ClienteRegistrationValidator.validate(
            nombre = "Juan Pérez",
            correo = "juan@agroflow.com",
            clave = "12345"
        )

        assertFalse(result.isValid)
        assertNull(result.nombreError)
        assertNull(result.correoError)
        assertEquals("La contraseña debe tener al menos 6 caracteres", result.claveError)
    }

    @Test
    fun `accepts valid client registration data`() {
        val result = ClienteRegistrationValidator.validate(
            nombre = "  Juan Pérez  ",
            correo = " juan.perez@agroflow.co ",
            clave = "password123"
        )

        assertTrue(result.isValid)
        assertNull(result.nombreError)
        assertNull(result.correoError)
        assertNull(result.claveError)
    }
}
