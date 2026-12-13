package com.example.demo_maplibre_compose

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
