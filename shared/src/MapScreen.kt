package com.example.demo_maplibre_compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.dp
import com.example.demo_maplibre_compose.ui.icons.LocationOn
import com.example.demo_maplibre_compose.ui.icons.Marker
import com.example.demo_maplibre_compose.ui.icons.TrainStation
import com.example.demo_maplibre_compose.ui.icons.TrainStationOther
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asNumber
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.case
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.condition
import org.maplibre.compose.expressions.dsl.convertToString
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.gte
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.expressions.dsl.not
import org.maplibre.compose.expressions.dsl.plus
import org.maplibre.compose.expressions.dsl.step
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.expressions.dsl.textOffset
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.CircleLayer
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
import org.maplibre.compose.sources.GeoJsonOptions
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(modifier: Modifier = Modifier) {
    val locationState = rememberLocationState(
        provider = rememberDefaultLocationProvider(),
        headingProvider = rememberDefaultHeadingProvider(),
    )
    var trackingLocation by remember { mutableStateOf(false) }
    var selectedDemo by remember { mutableStateOf(MapDemo.Campus) }
    var selectedStation by remember { mutableStateOf<StationInfo?>(null) }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        initialCameraPosition = CameraPosition(
            center = avansHA,
            zoom = 12.0,
            pitch = 45.0,
            bearing = 270.0,
        ),
    ) {
        when (selectedDemo) {
            MapDemo.Campus -> {
                CampusFillLayer()
                BuildingLayer()
            }
            MapDemo.Stations -> StationClusterLayers(
                selectedStation = selectedStation,
                onStationClick = { selectedStation = it },
                onClearSelection = { selectedStation = null },
            )
        }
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
            callbacks {
                click {
                    onUnhandled {
                        selectedStation = null
                        ClickResult.Pass
                    }
                }
            }
        },
        uiOptions = MapUiOptions.Standard,
    ) {
        Box(Modifier.fillMaxSize()) {
            DemoSelector(
                selectedDemo = selectedDemo,
                onSelected = {
                    selectedDemo = it
                    trackingLocation = false
                    selectedStation = null
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp),
            )
            OverlayOrnaments(
                locationState = locationState,
                trackingLocation = trackingLocation,
                onTrackingLocationChange = { trackingLocation = it },
            )
        }
        selectedStation?.let { station ->
            StationInfoCard(
                station = station,
                onClose = { selectedStation = null },
                modifier = Modifier
                    .placedAt(station.position, Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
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

    LaunchedEffect(mapState, selectedDemo) {
        when (selectedDemo) {
            MapDemo.Campus -> {
                val camera = mapState.cameraForCoordinates(
                    coordinates = buildings.map { it.position },
                    fit = CameraFit(
                        pitch = 20.0,
                        fitPadding = DpPadding.all(24.dp),
                    ),
                ) ?: return@LaunchedEffect

                mapState.animateCamera(
                    update = camera.copy(zoom = minOf(camera.zoom, 17.0)).toCameraUpdate(),
                    animation = CameraAnimation.Fly { duration = 2.seconds },
                )
            }
            MapDemo.Stations -> {
                mapState.animateCameraToBounds(
                    boundingBox = BoundingBox(west = 3.3, south = 50.7, east = 7.3, north = 53.6),
                    fit = CameraFit(pitch = 0.0, fitPadding = DpPadding.all(24.dp)),
                    animation = CameraAnimation.Fly { duration = 2.seconds },
                )
            }
        }
    }
}

private enum class MapDemo(val label: String) {
    Campus("Avans"),
    Stations("Treinstations"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoSelector(
    selectedDemo: MapDemo,
    onSelected: (MapDemo) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        MapDemo.entries.forEachIndexed { index, demo ->
            SegmentedButton(
                selected = selectedDemo == demo,
                onClick = { onSelected(demo) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = MapDemo.entries.size),
                label = { Text(demo.label) },
            )
        }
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
                        "Deze app gebruikt je locatie alleen om je positie op de kaart te tonen en de kaart " +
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

private fun DpPadding.Companion.all(padding: Dp) = DpPadding(padding, padding, padding, padding)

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

private const val PDOK_STATIONS_URL =
    "https://api.pdok.nl/prorail/spoorwegen/ogc/v1/collections/station/items?f=json&limit=1000"

@Composable
private fun StationClusterLayers(
    selectedStation: StationInfo?,
    onStationClick: (StationInfo) -> Unit,
    onClearSelection: () -> Unit,
) {
    val stations = rememberGeoJsonSource(GeoJsonData.Uri(PDOK_STATIONS_URL)) {
        cluster = true
        clusterRadius = 40
        clusterMaxZoom = 11
        clusterProperties = mapOf(
            "other_operator_count" to GeoJsonOptions.ClusterPropertyAggregator(
                mapper = switch(
                    input = feature["beheerder"],
                    case(label = "ProRail", output = const(0)),
                    fallback = const(1),
                ),
                reducer = feature["other_operator_count"].asNumber() + feature.accumulated().asNumber(),
            ),
        )
    }
    val pointCount = feature["point_count"].asNumber()
    val otherOperatorCount = feature["other_operator_count"].asNumber()
    val mapState = checkNotNull(LocalMapState.current)
    val scope = rememberCoroutineScope()

    CircleLayer(
        id = "station-clusters",
        source = stations,
        filter = feature.has("point_count"),
        radius = step(pointCount, const(14.dp), 25 to const(20.dp), 100 to const(28.dp)),
        color = step(
            pointCount,
            const(Color(0xFF4FC3F7)),
            25 to const(Color(0xFFFFB74D)),
            100 to const(Color(0xFFE57373)),
        ),
        strokeWidth = const(2.dp),
        strokeColor = switch(
            condition(
                test = otherOperatorCount gte const(1),
                output = const(Color(0xFF6D4C41)),
            ),
            fallback = const(Color.White),
        ),
        onClick = { features ->
            onClearSelection()
            features.firstOrNull()?.let { cluster ->
                scope.launch {
                    val handle = mapState.style.sources[stations] ?: return@launch
                    val zoom = handle.getClusterExpansionZoom(cluster) ?: return@launch
                    val center = (cluster.geometry as? Point)?.coordinates ?: return@launch
                    mapState.animateCamera(CameraUpdate(center = center, zoom = zoom))
                }
            }
            ClickResult.Consume
        },
    )

    SymbolLayer(
        id = "station-cluster-counts",
        source = stations,
        filter = feature.has("point_count"),
        textField = feature["point_count_abbreviated"].convertToString(),
        textFont = const(listOf("Noto Sans Regular")),
    )

    selectedStation?.let { station ->
        CircleLayer(
            id = "selected-station",
            source = stations,
            filter = feature["objectid"].convertToString() eq const(station.objectId),
            radius = const(16.dp),
            color = const(Color(0x66FFFFFF)),
            strokeWidth = const(3.dp),
            strokeColor = const(Color(0xFF1565C0)),
        )
    }

    SymbolLayer(
        id = "station-points",
        source = stations,
        filter = !feature.has("point_count"),
        iconImage = switch(
            input = feature["beheerder"],
            case(
                label = "ProRail",
                output = image(value = rememberVectorPainter(image = TrainStation)),
            ),
            fallback = image(value = rememberVectorPainter(image = TrainStationOther)),
        ),
        iconAllowOverlap = const(true),
        hitPadding = 4.dp,
        onClick = { features ->
            features.firstOrNull()?.toStationInfo()?.let(onStationClick)
            ClickResult.Consume
        },
    )

    SymbolLayer(
        id = "station-labels",
        source = stations,
        minZoom = 9f,
        filter = !feature.has("point_count"),
        textField = feature["naam"].asString(),
        textFont = const(listOf("Noto Sans Regular")),
        textAnchor = const(SymbolAnchor.Top),
        textOffset = textOffset(0f.em, 1.1f.em),
        textColor = const(Color(0xFF003082)),
        textHaloColor = const(Color.White),
        textHaloWidth = const(1.5.dp),
    )
}

private data class StationInfo(
    val objectId: String,
    val position: Position,
    val name: String?,
    val abbreviation: String?,
    val operator: String?,
    val route: String?,
    val region: String?,
)

private fun Feature<*, JsonObject?>.toStationInfo(): StationInfo? {
    val properties = properties ?: return null
    val position = (geometry as? Point)?.coordinates ?: return null
    val objectId = properties["objectid"]?.jsonPrimitive?.contentOrNull ?: return null

    fun property(name: String): String? =
        properties[name]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank)

    return StationInfo(
        objectId = objectId,
        position = position,
        name = property("naam"),
        abbreviation = property("afkorting"),
        operator = property("beheerder"),
        route = property("kmlint_omschrijving"),
        region = property("pgo_gebied_naam"),
    )
}

@Composable
private fun StationInfoCard(
    station: StationInfo,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.widthIn(max = 300.dp),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = station.name ?: "Treinstation",
                style = MaterialTheme.typography.titleMedium,
            )
            station.abbreviation?.let { Text("Afkorting: $it") }
            station.operator?.let { Text("Beheerder: $it") }
            station.route?.let { Text("Traject: $it") }
            station.region?.let { Text("Regio: $it") }
            Row {
                TextButton(onClick = onClose) {
                    Text("Sluiten")
                }
            }
        }
    }
}