package com.tutorias.app.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js

actual fun urlLocalPlataforma(): String = "http://localhost:8081"

actual fun crearHttpClientPlataforma(): HttpClient = HttpClient(Js)
