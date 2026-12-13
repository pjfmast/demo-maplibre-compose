package com.example.demo_maplibre_compose

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import org.maplibre.compose.browser.installMaplibreCompose

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    installMaplibreCompose()
    ComposeViewport {
        App()
    }
}
