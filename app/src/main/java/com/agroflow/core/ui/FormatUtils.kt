package com.agroflow.core.ui

import java.text.NumberFormat
import java.util.Locale

private val coCurrencyFormatter: ThreadLocal<NumberFormat> = object : ThreadLocal<NumberFormat>() {
    override fun initialValue(): NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"))
}

/**
 * Cached currency formatter for COP (`es-CO`) to avoid creating a new
 * NumberFormat instance on every Compose recomposition or list row.
 */
fun formatCurrencyCOP(amount: Double): String {
    return coCurrencyFormatter.get()?.format(amount) ?: "\$$amount"
}

data class ParsedPublicacionMeta(
    val cleanDescription: String,
    val phone: String?,
    val location: String?
)

// Tolerates both legacy emoji-prefixed descriptions stored in DB and clean text format.
private val PHONE_LINE_REGEX = Regex("""(?m)^\s*[^\w\r\n]*(?:Tel:?|Contacto:?)\s*([0-9+\s-]+)\s*$""")
private val PHONE_INLINE_REGEX = Regex("""(?:Tel:?|Contacto:?)\s*([0-9+\s-]+)""")
private val LOCATION_LINE_REGEX = Regex("""(?m)^\s*[^\w\r\n]*Ubicaci[oó]n:?\s*([^\n\r]+)\s*$""")
private val LOCATION_INLINE_REGEX = Regex("""Ubicaci[oó]n:?\s*([^\n\r]+)""")

/**
 * Extracts phone & location from publication descriptions cleanly, stripping
 * both modern and legacy emoji prefixes so no raw emojis leak into the UI.
 */
fun parsePublicacionDescription(rawDescription: String?): ParsedPublicacionMeta {
    val fullDesc = rawDescription.orEmpty()
    val phoneMatch = PHONE_LINE_REGEX.find(fullDesc) ?: PHONE_INLINE_REGEX.find(fullDesc)
    val phone = phoneMatch?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() }

    val locationMatch = LOCATION_LINE_REGEX.find(fullDesc) ?: LOCATION_INLINE_REGEX.find(fullDesc)
    val location = locationMatch?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() }

    val cleanDesc = fullDesc
        .replace(PHONE_LINE_REGEX, "")
        .replace(LOCATION_LINE_REGEX, "")
        .replace(PHONE_INLINE_REGEX, "")
        .replace(LOCATION_INLINE_REGEX, "")
        .trim()

    return ParsedPublicacionMeta(
        cleanDescription = cleanDesc,
        phone = phone,
        location = location
    )
}

/**
 * Formats clean emoji-free publication metadata while keeping full regex compatibility
 * with existing parsers across producer and client screens.
 */
fun buildPublicacionDescription(desc: String, telefono: String, ubicacion: String): String = buildString {
    append(desc.trim())
    if (telefono.isNotBlank()) {
        append("\n\nTel: ${telefono.trim()}")
    }
    if (ubicacion.isNotBlank()) {
        append("\nUbicación: ${ubicacion.trim()}")
    }
}
