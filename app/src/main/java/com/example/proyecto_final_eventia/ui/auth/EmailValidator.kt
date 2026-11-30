package com.example.proyecto_final_eventia.ui.auth

private val EMAIL_PATTERN = Regex("""^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$""")

// Valida antes de iniciar la petición para mostrar el error junto al campo.
// Comprueba localmente el formato del correo antes de enviar el formulario.
internal fun isValidEmail(email: String): Boolean = EMAIL_PATTERN.matches(email.trim())

