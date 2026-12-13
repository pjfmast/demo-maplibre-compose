package com.example.demo_maplibre_compose

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.maplibre.compose.desktop.ProvideMapPresentationHost
import org.maplibre.compose.desktop.rememberAwtComposeMapPresentationHost

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "demo-maplibre-compose") {
        ProvideMapPresentationHost(rememberAwtComposeMapPresentationHost(window)) {
            App()
        }
    }
}
