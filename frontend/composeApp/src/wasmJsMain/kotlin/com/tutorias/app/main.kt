package com.tutorias.app

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

/** Punto de entrada de la versión WEB: dibuja la misma App() dentro del <div id="app"> de index.html. */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport("app") {
        App()
    }
}
