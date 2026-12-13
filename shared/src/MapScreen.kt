package com.example.demo_maplibre_compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import com.example.demo_maplibre_compose.ui.icons.LocationOn
import com.example.demo_maplibre_compose.ui.icons.Marker
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.FillLayer
import org.maplibre.compose.layers.LocationIndicatorLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.location.LocationBackendAvailability
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.LocationState
import org.maplibre.compose.location.LocationTrackingEffect
import org.maplibre.compose.location.LocationTrackingStatus
import org.maplibre.compose.location.LocationUnavailableReason
import org.maplibre.compose.location.rememberDefaultHeadingProvider
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState
import org.maplibre.compose.location.rememberSystemSettingsLauncher
import org.maplibre.compose.location.updateCamera
import org.maplibre.compose.map.LocalMapState
import org.maplibre.compose.map.MapUiOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.material3.DisappearingCompassButton
import org.maplibre.compose.material3.ScaleBar
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.GeoJsonSource
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.DpPadding
import org.maplibre.spatialk.geojson.BoundingBox
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Polygon
import org.maplibre.spatialk.geojson.Position
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Duration.Companion.seconds

@Composable
fun MapScreen(modifier: Modifier = Modifier) {
    val locationState = rememberLocationState(
        provider = rememberDefaultLocationProvider(),
        headingProvider = rememberDefaultHeadingProvider(),
    )
    var trackingLocation by remember { mutableStateOf(false) }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        initialCameraPosition = CameraPosition(
            center = avansHA,
            zoom = 12.0,
            pitch = 45.0,
            bearing = 270.0,
        ),
    ) {
        CampusFillLayer()
        BuildingLayer()
        LocationIndicatorLayer(id = "user-location", locationState = locationState)
    }

    MaplibreMap(
        modifier = modifier,
        state = mapState,
        interactions = MapInteractions {
            camera {
                pan { onStart { trackingLocation = false } }
                zoom { onStart { trackingLocation = false } }
                rotate { onStart { trackingLocation = false } }
                pitch { onStart { trackingLocation = false } }
            }
        },
        uiOptions = MapUiOptions.Standard,
    ) {
        Box(Modifier.fillMaxSize()) {
            OverlayOrnaments(
                locationState = locationState,
                trackingLocation = trackingLocation,
                onTrackingLocationChange = { trackingLocation = it },
            )
        }
    }

    LocationTrackingEffect(locationState = locationState, enabled = trackingLocation) {
        if (previousLocation == null) {
            mapState.animateCamera(CameraUpdate(center = currentLocation.position, zoom = 17.0))
        } else {
            updateCamera(mapState)
        }
    }

    LaunchedEffect(mapState) {
        val bounds = buildingsToBoundingBox(buildings.map { it.position }) ?: return@LaunchedEffect
        mapState.animateCameraToBounds(
            boundingBox = bounds,
            fit = CameraFit(
                pitch = 20.0,
                fitPadding = DpPadding(left = 24.dp, top = 24.dp, right = 24.dp, bottom = 24.dp),
            ),
            animation = CameraAnimation.Fly { duration = 2.seconds },
        )
    }
}

@Composable
private fun BoxScope.OverlayOrnaments(
    locationState: LocationState,
    trackingLocation: Boolean,
    onTrackingLocationChange: (Boolean) -> Unit,
) {
    val mapState = checkNotNull(LocalMapState.current) { "Map controls must be inside a map overlay" }

    ScaleBar(
        metersPerDp = { mapState.viewport?.metersPerDpAtCenter ?: 0.0 },
        modifier = Modifier.align(Alignment.TopStart),
    )
    DisappearingCompassButton(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(16.dp),
    )

    val permission = locationState.permission
    Column(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (trackingLocation) LocationStatusCard(locationState)

        FloatingActionButton(
            onClick = {
                val shouldStartTracking = !trackingLocation
                onTrackingLocationChange(shouldStartTracking)
                // When Android asks for a rationale, show the explanation in the status card first.
                val showRationaleFirst =
                    permission is LocationPermission.NotGranted && permission.shouldShowRationale == true
                if (shouldStartTracking && permission !is LocationPermission.Granted && !showRationaleFirst) {
                    locationState.requestPermission()
                }
            },
        ) {
            Icon(
                imageVector = LocationOn,
                contentDescription = if (trackingLocation) "Stop location tracking" else "Show my location",
            )
        }
    }
}

@Composable
private fun LocationStatusCard(locationState: LocationState) {
    val settings = rememberSystemSettingsLauncher()

    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val permission = locationState.permission
            if (permission is LocationPermission.NotGranted) {
                if (permission.shouldShowRationale == true) {
                    Text(
                        "Deze app gebruikt je locatie alleen om je positie op de campuskaart te tonen en de kaart " +
                            "met je mee te laten bewegen. Je locatie wordt niet opgeslagen of gedeeld.",
                    )
                } else {
                    Text("Locatietoegang is nodig om je positie te tonen.")
                }
                if (permission.canRequest == false) {
                    if (settings.canOpenApplicationSettings) {
                        Button(onClick = { settings.openApplicationSettings() }) {
                            Text("Open app-instellingen")
                        }
                    }
                } else {
                    Button(onClick = locationState::requestPermission) {
                        Text("Locatietoegang toestaan")
                    }
                }
            }

            if (locationState.availability != LocationBackendAvailability.Available) {
                Text("Locatie is niet beschikbaar op dit apparaat.")
            }

            val status = locationState.status
            if (status is LocationTrackingStatus.Unavailable) {
                if (status.reason == LocationUnavailableReason.ServicesDisabled) {
                    Text("Schakel de locatiediensten in om je positie te zien.")
                    if (settings.canOpenLocationServicesSettings) {
                        Button(onClick = { settings.openLocationServicesSettings() }) {
                            Text("Open locatie-instellingen")
                        }
                    }
                } else {
                    Text("Je locatie is op dit moment niet beschikbaar.")
                }
                Button(onClick = locationState::retry) {
                    Text("Opnieuw proberen")
                }
            } else if (permission is LocationPermission.Granted &&
                locationState.availability == LocationBackendAvailability.Available
            ) {
                Text("Je locatie wordt bijgewerkt.")
            }
        }
    }
}

private val avansHA = Position(latitude = 51.58491297414899, longitude = 4.797505832424382)
private val avansLA = Position(latitude = 51.58568343253529, longitude = 4.791634926186674)
private val avansLD = Position(latitude = 51.58585008956246, longitude = 4.7946282714871895)

private data class Building(
    val position: Position,
    val name: String,
    val shortName: String,
    val description: String? = null,
)

private val buildings = listOf(
    Building(avansHA, "Avans Hogeschoollaan", "HA", "In dit gebouw zit ook OpenX"),
    Building(avansLA, "Avans Lovensdijkstraat LA", "LA", "voltijd technische studies"),
    Building(avansLD, "Avans Lovensdijkstraat LD", "LD", "oa studie chemie en MNEXT"),
)

private fun Building.toFeature(): Feature<Point, JsonObject> =
    Feature(
        geometry = Point(coordinates = position),
        properties = buildJsonObject {
            put("name", name)
            put("shortName", shortName)
            put("description", description)
        },
    )

private fun campusPolygonFeature(): Feature<Polygon, JsonObject> =
    Feature(
        geometry = Polygon(
            coordinates = listOf(
                listOf(
                    avansHA,
                    avansLD,
                    avansLA,
                    avansHA,
                ),
            ),
        ),
        properties = buildJsonObject {
            put("name", "Avans campus (demo polygon)")
        },
    )

@Composable
private fun CampusFillLayer() {
    val source: GeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.Features(
            geoJson = FeatureCollection(features = listOf(campusPolygonFeature())),
        ),
    )

    FillLayer(
        id = "campus-fill-layer",
        source = source,
        color = const(Color(0x334CAF50)),
        outlineColor = const(Color(0xFF2E7D32)),
    )
}

@Composable
private fun BuildingLayer() {
    val buildingsSource: GeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.Features(
            geoJson = FeatureCollection(features = buildings.map { it.toFeature() }),
        ),
    )
    SymbolLayer(
        id = "building-symbol-layer",
        source = buildingsSource,
        iconImage = image(
            value = rememberVectorPainter(image = Marker),
            drawAsSdf = true,
        ),
        iconColor = const(Color.hsv(347.27f, 1f, 0.7765f, 0.5f)),
        iconSize = const(1.5f),
        textFont = const(listOf("Noto Sans Regular")),
        textField = feature["shortName"].asString(),
    )
}

private fun buildingsToBoundingBox(positions: List<Position>): BoundingBox? {
    if (positions.isEmpty()) return null

    var minLat = Double.POSITIVE_INFINITY
    var maxLat = Double.NEGATIVE_INFINITY
    var minLon = Double.POSITIVE_INFINITY
    var maxLon = Double.NEGATIVE_INFINITY

    for (position in positions) {
        minLat = min(minLat, position.latitude)
        maxLat = max(maxLat, position.latitude)
        minLon = min(minLon, position.longitude)
        maxLon = max(maxLon, position.longitude)
    }

    return BoundingBox(
        southwest = Position(longitude = minLon, latitude = minLat),
        northeast = Position(longitude = maxLon, latitude = maxLat),
    )
}