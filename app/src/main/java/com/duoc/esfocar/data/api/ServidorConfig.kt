package com.duoc.esfocar.data.api

/**
 * Direcciones de los microservicios Spring Boot.
 * 10.0.2.2 es la dirección con la que el emulador de Android ve el computador anfitrión.
 * En un teléfono físico se cambia por la IP del computador en la red WiFi.
 */
object ServidorConfig {
    const val URL_RUBRICAS = "http://10.0.2.2:8081/"
    const val URL_EVALUACIONES = "http://10.0.2.2:8082/"
}
