package com.tutorias.app.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android

/** 10.0.2.2 es la IP con la que el emulador de Android ve el localhost de tu PC. */
actual fun urlLocalPlataforma(): String = "http://10.0.2.2:8081"

actual fun crearHttpClientPlataforma(): HttpClient = HttpClient(Android)
