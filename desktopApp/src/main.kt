package com.example.demo_maplibre_compose

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.maplibre.compose.map.ProvideDesktopMapPresentationHost
import org.maplibre.compose.map.rememberDesktopAwtMapPresentationHost

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "demo-maplibre-compose") {
        ProvideDesktopMapPresentationHost(rememberDesktopAwtMapPresentationHost(window)) {
            App()
        }
    }
}
