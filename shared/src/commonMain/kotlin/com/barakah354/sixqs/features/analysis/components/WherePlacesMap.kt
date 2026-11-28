package com.barakah354.sixqs.features.analysis.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.barakah354.sixqs.features.analysis.data.entities.PlaceEntity
import com.barakah354.sixqs.ui.theme.LocalThemeState
import com.barakah354.sixqs.ui.theme.SixQsTheme
import eu.buney.maps.CameraPosition
import eu.buney.maps.CameraPositionState
import eu.buney.maps.CameraUpdateFactory
import eu.buney.maps.GoogleMap
import eu.buney.maps.LatLng
import eu.buney.maps.MapProperties
import eu.buney.maps.MapUiSettings
import eu.buney.maps.MarkerComposable
import eu.buney.maps.rememberCameraPositionState
import eu.buney.maps.rememberUpdatedMarkerState
import org.jetbrains.compose.resources.stringResource
import sixqs.shared.generated.resources.Res
import sixqs.shared.generated.resources.close_map
import sixqs.shared.generated.resources.error_place_no_coordinates
import sixqs.shared.generated.resources.expand_map
import sixqs.shared.generated.resources.next_card
import sixqs.shared.generated.resources.open_in_maps
import sixqs.shared.generated.resources.previous_card
import sixqs.shared.generated.resources.question_where

private const val PLACE_FOCUS_ZOOM = 11f
private const val PACIFIC_OCEAN_ZOOM = 2f
private val PACIFIC_OCEAN_LAT_LNG = LatLng(0.0, -160.0)

/**
 * Inline Google Maps card for the WHERE question with an expand-to-fullscreen button,
 * custom UI pins, and a theme-matched place navigator card below the map (or at the
 * bottom of the screen when expanded). Places without coordinates remain navigable
 * and display an error banner on the map when selected.
 */
@Composable
fun WherePlacesMapSection(
    places: List<PlaceEntity>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    if (places.isEmpty()) return

    val themeState = LocalThemeState.current
    var isFullScreen by rememberSaveable { mutableStateOf(false) }
    var selectedIndex by rememberSaveable(places.size) { mutableStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, places.lastIndex)
    val selectedPlace = places[safeIndex]
    val hasCoordinates = selectedPlace.lat != null && selectedPlace.lng != null

    val initialTarget = remember(places) {
        val first = places.first()
        if (first.lat != null && first.lng != null) {
            LatLng(first.lat, first.lng) to PLACE_FOCUS_ZOOM
        } else {
            PACIFIC_OCEAN_LAT_LNG to PACIFIC_OCEAN_ZOOM
        }
    }
    val inlineCameraState = rememberCameraPositionState {
        position = CameraPosition(target = initialTarget.first, zoom = initialTarget.second)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
        ) {
            PlacesGoogleMapContent(
                places = places,
                selectedIndex = safeIndex,
                accentColor = accentColor,
                cameraPositionState = inlineCameraState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    compassEnabled = false,
                    mapToolbarEnabled = false
                ),
                onSelectIndex = { selectedIndex = it }
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = if (themeState.isDark) 0.dp else 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = selectedPlace.name,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                onClick = { isFullScreen = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = if (themeState.isDark) 0.dp else 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = stringResource(Res.string.expand_map),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(18.dp)
                )
            }

            if (!hasCoordinates) {
                NoCoordinatesMapErrorBanner(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(10.dp)
                )
            }
        }

        PlaceDetailNavigatorCard(
            place = selectedPlace,
            currentIndex = safeIndex,
            totalCount = places.size,
            accentColor = accentColor,
            onPrevious = {
                if (safeIndex > 0) selectedIndex = safeIndex - 1
            },
            onNext = {
                if (safeIndex < places.lastIndex) selectedIndex = safeIndex + 1
            }
        )
    }

    if (isFullScreen) {
        FullScreenPlacesMapDialog(
            places = places,
            selectedIndex = safeIndex,
            accentColor = accentColor,
            isDarkTheme = themeState.isDark,
            onSelectIndex = { selectedIndex = it },
            onDismiss = { isFullScreen = false }
        )
    }
}

@Composable
private fun NoCoordinatesMapErrorBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(Res.string.error_place_no_coordinates),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun FullScreenPlacesMapDialog(
    places: List<PlaceEntity>,
    selectedIndex: Int,
    accentColor: Color,
    isDarkTheme: Boolean,
    onSelectIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val safeIndex = selectedIndex.coerceIn(0, places.lastIndex)
    val selectedPlace = places[safeIndex]
    val hasCoordinates = selectedPlace.lat != null && selectedPlace.lng != null
    val initialTarget = remember(places) {
        if (selectedPlace.lat != null && selectedPlace.lng != null) {
            LatLng(selectedPlace.lat, selectedPlace.lng) to PLACE_FOCUS_ZOOM
        } else {
            PACIFIC_OCEAN_LAT_LNG to PACIFIC_OCEAN_ZOOM
        }
    }
    val fullScreenCameraState = rememberCameraPositionState {
        position = CameraPosition(target = initialTarget.first, zoom = initialTarget.second)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SixQsTheme(darkTheme = isDarkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                PlacesGoogleMapContent(
                    places = places,
                    selectedIndex = safeIndex,
                    accentColor = accentColor,
                    cameraPositionState = fullScreenCameraState,
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = false,
                        compassEnabled = true,
                        mapToolbarEnabled = false
                    ),
                    onSelectIndex = onSelectIndex
                )

                // Floating Top Bar with WHERE badge & Close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        shadowElevation = if (isDarkTheme) 0.dp else 6.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${stringResource(Res.string.question_where)} (${safeIndex + 1}/${places.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        shadowElevation = if (isDarkTheme) 0.dp else 6.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(Res.string.close_map),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(20.dp)
                        )
                    }
                }

                // Place details + Next/Previous bar at bottom of full-screen map
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!hasCoordinates) {
                        NoCoordinatesMapErrorBanner(
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                    PlaceDetailNavigatorCard(
                        place = selectedPlace,
                        currentIndex = safeIndex,
                        totalCount = places.size,
                        accentColor = accentColor,
                        onPrevious = {
                            if (safeIndex > 0) onSelectIndex(safeIndex - 1)
                        },
                        onNext = {
                            if (safeIndex < places.lastIndex) onSelectIndex(safeIndex + 1)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlacesGoogleMapContent(
    places: List<PlaceEntity>,
    selectedIndex: Int,
    accentColor: Color,
    cameraPositionState: CameraPositionState,
    uiSettings: MapUiSettings,
    onSelectIndex: (Int) -> Unit
) {
    var isMapLoaded by remember { mutableStateOf(false) }
    var hasMovedInitially by remember { mutableStateOf(false) }

    val selectedPlace = places.getOrNull(selectedIndex)
    val targetLat = selectedPlace?.lat
    val targetLng = selectedPlace?.lng

    LaunchedEffect(isMapLoaded, selectedIndex, targetLat, targetLng) {
        if (!isMapLoaded) return@LaunchedEffect
        val update = if (targetLat != null && targetLng != null) {
            CameraUpdateFactory.newLatLngZoom(LatLng(targetLat, targetLng), PLACE_FOCUS_ZOOM)
        } else {
            CameraUpdateFactory.newLatLngZoom(PACIFIC_OCEAN_LAT_LNG, PACIFIC_OCEAN_ZOOM)
        }
        if (!hasMovedInitially) {
            runCatching { cameraPositionState.move(update) }
            hasMovedInitially = true
        } else {
            runCatching { cameraPositionState.animate(update, durationMs = 450) }
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isBuildingEnabled = false),
        uiSettings = uiSettings,
        onMapLoaded = { isMapLoaded = true }
    ) {
        places.forEachIndexed { index, place ->
            val lat = place.lat ?: return@forEachIndexed
            val lng = place.lng ?: return@forEachIndexed
            val latLng = remember(lat, lng) { LatLng(lat, lng) }
            val isSelected = index == selectedIndex

            MarkerComposable(
                keys = arrayOf<Any>(place.id, place.name, lat, lng, isSelected),
                state = rememberUpdatedMarkerState(position = latLng),
                anchor = Offset(0.5f, 1.0f),
                zIndex = if (isSelected) 2f else 1f,
                onClick = {
                    onSelectIndex(index)
                    true
                }
            ) {
                PlaceMapPin(
                    name = place.name,
                    isSelected = isSelected,
                    pinColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Custom pin UI inspired by .res/MapScreen.kt with a floating label when selected,
 * circular icon head, and bottom pointer triangle.
 */
@Composable
private fun PlaceMapPin(
    name: String,
    isSelected: Boolean,
    pinColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isSelected && name.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, pinColor.copy(alpha = 0.35f)),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = pinColor
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(if (isSelected) 42.dp else 34.dp)
                .shadow(elevation = 6.dp, shape = CircleShape)
                .background(color = pinColor, shape = CircleShape)
                .border(
                    width = if (isSelected) 2.5.dp else 2.dp,
                    color = Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (isSelected) 22.dp else 18.dp)
            )
        }

        Canvas(
            modifier = Modifier
                .size(width = 10.dp, height = 6.dp)
                .offset(y = (-1).dp)
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2, size.height)
                close()
            }
            drawPath(path = path, color = pinColor)
        }
    }
}

/**
 * Theme-matched place detail card with Previous / Next controls to cycle through
 * places and zoom the map camera onto the selected place.
 */
@Composable
private fun PlaceDetailNavigatorCard(
    place: PlaceEntity,
    currentIndex: Int,
    totalCount: Int,
    accentColor: Color,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val themeState = LocalThemeState.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (themeState.isDark) 0.dp else 6.dp,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (place.contextHint.isNotBlank()) {
                        Text(
                            text = place.contextHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    place.wikipediaUrl?.takeIf { it.isNotBlank() }?.let { wikiUrl ->
                        IconButton(
                            onClick = { runCatching { uriHandler.openUri(wikiUrl) } },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (place.lat != null && place.lng != null) {
                        IconButton(
                            onClick = {
                                val geoUri = "geo:${place.lat},${place.lng}?q=${place.lat},${place.lng}"
                                val webUri = "https://maps.google.com/?q=${place.lat},${place.lng}"
                                try {
                                    uriHandler.openUri(geoUri)
                                } catch (_: Exception) {
                                    runCatching { uriHandler.openUri(webUri) }
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = stringResource(Res.string.open_in_maps),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (totalCount > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = stringResource(Res.string.previous_card),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Text(
                        text = "${currentIndex + 1} / $totalCount",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = onNext,
                        enabled = currentIndex < totalCount - 1,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.next_card),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
