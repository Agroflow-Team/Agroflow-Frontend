package com.agroflow.feature.auth.presentation

data class ClienteRegistrationValidationResult(
    val nombreError: String? = null,
    val correoError: String? = null,
    val claveError: String? = null
) {
    val isValid: Boolean
        get() = nombreError == null && correoError == null && claveError == null

    val firstError: String?
        get() = nombreError ?: correoError ?: claveError
}

object ClienteRegistrationValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")
    const val MIN_PASSWORD_LENGTH = 6

    fun validate(nombre: String, correo: String, clave: String): ClienteRegistrationValidationResult {
        val nombreTrimmed = nombre.trim()
        val correoTrimmed = correo.trim()

        val nombreError = when {
            nombreTrimmed.isBlank() -> "El nombre completo es obligatorio"
            else -> null
        }

        val correoError = when {
            correoTrimmed.isBlank() -> "El correo electrónico es obligatorio"
            !EMAIL_REGEX.matches(correoTrimmed) -> "Ingresa un correo electrónico válido"
            else -> null
        }

        val claveError = when {
            clave.isBlank() -> "La contraseña es obligatoria"
            clave.length < MIN_PASSWORD_LENGTH -> "La contraseña debe tener al menos $MIN_PASSWORD_LENGTH caracteres"
            else -> null
        }

        return ClienteRegistrationValidationResult(
            nombreError = nombreError,
            correoError = correoError,
            claveError = claveError
        )
    }
}
