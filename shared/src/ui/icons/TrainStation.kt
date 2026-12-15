package com.example.demo_maplibre_compose.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Stationsmarkers: witte trein (Material Symbols "train", Apache 2.0) op een gekleurde cirkel met witte rand.
val TrainStation: ImageVector
    get() {
        if (_trainStation != null) return _trainStation!!

        return trainStationIcon(name = "TrainStation", background = Color(0xFF003082))
            .also { _trainStation = it }
    }

val TrainStationOther: ImageVector
    get() {
        if (_trainStationOther != null) return _trainStationOther!!

        return trainStationIcon(name = "TrainStationOther", background = Color(0xFF616161))
            .also { _trainStationOther = it }
    }

private fun trainStationIcon(name: String, background: Color): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 960f,
    viewportHeight = 960f,
).apply {
    path(fill = SolidColor(Color.White)) {
        circle(radius = 470f)
    }
    path(fill = SolidColor(background)) {
        circle(radius = 420f)
    }
    group(
        scaleX = 0.6f,
        scaleY = 0.6f,
        pivotX = 480f,
        pivotY = 480f,
        translationY = 12f,
    ) {
        path(fill = SolidColor(Color.White)) {
            // Treinstel
            moveTo(160f, 620f)
            verticalLineToRelative(-380f)
            quadToRelative(0f, -53f, 27.5f, -84.5f)
            reflectiveQuadToRelative(72.5f, -48f)
            quadToRelative(45f, -16.5f, 102.5f, -22f)
            reflectiveQuadTo(480f, 80f)
            quadToRelative(66f, 0f, 124.5f, 5.5f)
            reflectiveQuadToRelative(102f, 22f)
            quadToRelative(43.5f, 16.5f, 68.5f, 48f)
            reflectiveQuadToRelative(25f, 84.5f)
            verticalLineToRelative(380f)
            quadToRelative(0f, 59f, -40.5f, 99.5f)
            reflectiveQuadTo(660f, 760f)
            lineToRelative(60f, 60f)
            verticalLineToRelative(20f)
            horizontalLineToRelative(-80f)
            lineToRelative(-80f, -80f)
            horizontalLineTo(400f)
            lineToRelative(-80f, 80f)
            horizontalLineToRelative(-80f)
            verticalLineToRelative(-20f)
            lineToRelative(60f, -60f)
            quadToRelative(-59f, 0f, -99.5f, -40.5f)
            reflectiveQuadTo(160f, 620f)
            close()
            // Ramen (gaten, tegengestelde draairichting)
            moveTo(240f, 400f)
            horizontalLineToRelative(200f)
            verticalLineToRelative(-120f)
            horizontalLineTo(240f)
            verticalLineToRelative(120f)
            close()
            moveTo(520f, 400f)
            horizontalLineToRelative(200f)
            verticalLineToRelative(-120f)
            horizontalLineTo(520f)
            verticalLineToRelative(120f)
            close()
            // Koplampen (gaten)
            headlight(centerX = 340f)
            headlight(centerX = 620f)
        }
    }
}.build()

private fun PathBuilder.circle(radius: Float, centerX: Float = 480f, centerY: Float = 480f) {
    moveTo(centerX, centerY - radius)
    arcTo(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, centerX, centerY + radius)
    arcTo(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, centerX, centerY - radius)
    close()
}

private fun PathBuilder.headlight(centerX: Float, centerY: Float = 580f) {
    moveTo(centerX, centerY + 60f)
    quadToRelative(26f, 0f, 43f, -17f)
    reflectiveQuadToRelative(17f, -43f)
    quadToRelative(0f, -26f, -17f, -43f)
    reflectiveQuadToRelative(-43f, -17f)
    quadToRelative(-26f, 0f, -43f, 17f)
    reflectiveQuadToRelative(-17f, 43f)
    quadToRelative(0f, 26f, 17f, 43f)
    reflectiveQuadToRelative(43f, 17f)
    close()
}

@Suppress("ObjectPropertyName")
private var _trainStation: ImageVector? = null

@Suppress("ObjectPropertyName")
private var _trainStationOther: ImageVector? = null
