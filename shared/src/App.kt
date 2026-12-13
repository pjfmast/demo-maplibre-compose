package com.example.demo_maplibre_compose

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.demo_maplibre_compose.ui.theme.DemoMapLibreTheme
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    DemoMapLibreTheme {
        MapScreen(Modifier.fillMaxSize())
    }
}
