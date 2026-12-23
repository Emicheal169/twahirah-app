package com.twahirah.center.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.Location
import android.location.LocationManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.GoldAccent
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.SurfaceWhite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private const val KAABA_LAT = 21.422487
private const val KAABA_LON = 39.826206
// Default: Wakiso / Kampala, Uganda (Twahirah Islamic Center location)
private const val DEFAULT_LAT = 0.3476
private const val DEFAULT_LON = 32.5825

private fun calculateQiblaBearing(latDeg: Double, lonDeg: Double): Float {
    val lat1 = latDeg * PI / 180.0
    val lat2 = KAABA_LAT * PI / 180.0
    val dLon = (KAABA_LON - lonDeg) * PI / 180.0
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    val deg = atan2(y, x) * 180.0 / PI
    return ((deg + 360.0) % 360.0).toFloat()
}

private fun calculateDistanceKm(latDeg: Double, lonDeg: Double): Int {
    val earthRadiusKm = 6371.0
    val dLat = (KAABA_LAT - latDeg) * PI / 180.0
    val dLon = (KAABA_LON - lonDeg) * PI / 180.0
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(latDeg * PI / 180.0) * cos(KAABA_LAT * PI / 180.0) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (earthRadiusKm * c).roundToInt()
}

@SuppressLint("MissingPermission")
private fun readLastKnownLocation(context: Context): Location? {
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return null
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    return providers.mapNotNull { provider ->
        try {
            lm.getLastKnownLocation(provider)
        } catch (_: Exception) {
            null
        }
    }.maxByOrNull { it.time }
}

@Composable
fun QiblaFinderScreen() {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var latitude by remember { mutableDoubleStateOf(DEFAULT_LAT) }
    var longitude by remember { mutableDoubleStateOf(DEFAULT_LON) }
    var usingGps by remember { mutableStateOf(false) }
    var locationLabel by remember { mutableStateOf("Wakiso / Kampala, Uganda (default)") }
    var sensorAvailable by remember { mutableStateOf(true) }
    var azimuthDeg by remember { mutableFloatStateOf(0f) }

    val refreshLocation: () -> Unit = {
        val loc = readLastKnownLocation(context)
        if (loc != null) {
            latitude = loc.latitude
            longitude = loc.longitude
            usingGps = true
            locationLabel = "GPS: ${String.format("%.4f", loc.latitude)}, ${String.format("%.4f", loc.longitude)}"
        } else {
            usingGps = false
            locationLabel = "Wakiso / Kampala, Uganda (default)"
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) {
            refreshLocation()
        }
    }

    LaunchedEffect(Unit) {
        refreshLocation()
    }

    // Live device heading via SensorManager + DisplayManager axis remapping
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magSensor == null))) {
            sensorAvailable = false
            onDispose { }
        } else {
            val accel = FloatArray(3)
            val mag = FloatArray(3)
            val rotMatrix = FloatArray(9)
            val remapped = FloatArray(9)
            val orientation = FloatArray(3)

            val applyMatrix: () -> Unit = {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                when (rotation) {
                    Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remapped)
                    Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remapped)
                    Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remapped)
                    else -> rotMatrix.copyInto(remapped)
                }
                SensorManager.getOrientation(remapped, orientation)
                val deg = ((orientation[0] * 180f / PI.toFloat()) + 360f) % 360f
                azimuthDeg = deg
            }

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                            applyMatrix()
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, accel, 0, 3)
                            if (SensorManager.getRotationMatrix(rotMatrix, null, accel, mag)) applyMatrix()
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, mag, 0, 3)
                            if (SensorManager.getRotationMatrix(rotMatrix, null, accel, mag)) applyMatrix()
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    val qiblaBearing = remember(latitude, longitude) { calculateQiblaBearing(latitude, longitude) }
    val distanceKm = remember(latitude, longitude) { calculateDistanceKm(latitude, longitude) }
    val turnDelta = remember(qiblaBearing, azimuthDeg) {
        var diff = (qiblaBearing - azimuthDeg) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        diff
    }
    val aligned = sensorAvailable && abs(turnDelta) <= 5f

    LaunchedEffect(aligned) {
        if (aligned) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val smoothDialRotation by animateFloatAsState(
        targetValue = if (sensorAvailable) -azimuthDeg else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "qibla_dial"
    )
    val smoothNeedleRotation by animateFloatAsState(
        targetValue = if (sensorAvailable) qiblaBearing - azimuthDeg else qiblaBearing,
        animationSpec = tween(durationMillis = 120),
        label = "qibla_needle"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Qibla Finder",
                subtitle = "Point your phone flat and rotate until the emerald Qibla needle faces straight up toward the Kaaba in Makkah."
            )
        }

        // Alignment status banner
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (aligned) EmeraldWash else SurfaceWhite,
                border = BorderStroke(1.dp, if (aligned) EmeraldBorder else Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (aligned) Icons.Outlined.CheckCircle else Icons.Outlined.Explore,
                        contentDescription = null,
                        tint = if (aligned) EmeraldBrand else GoldAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                !sensorAvailable -> "Qibla Bearing: ${qiblaBearing.roundToInt()}° from North"
                                aligned -> "Aligned with Qibla"
                                turnDelta > 0 -> "Turn right ${turnDelta.roundToInt()}°"
                                else -> "Turn left ${abs(turnDelta).roundToInt()}°"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (aligned) EmeraldBrand else Ink
                        )
                        Text(
                            text = if (sensorAvailable) {
                                "Heading ${azimuthDeg.roundToInt()}° · Distance to Makkah: $distanceKm km"
                            } else {
                                "Compass sensor unavailable on this device. Use ${qiblaBearing.roundToInt()}° clockwise from North."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        }

        // Compass dial
        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        val dialColor = Hairline
                        val emerald = EmeraldBrand
                        val gold = GoldAccent
                        val inkColor = Ink
                        val mutedColor = InkMuted

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = size.minDimension / 2f - 18f

                            // Outer ring
                            drawCircle(
                                color = if (aligned) emerald else dialColor,
                                radius = radius,
                                style = Stroke(width = if (aligned) 8f else 4f)
                            )
                            drawCircle(
                                color = if (aligned) emerald.copy(alpha = 0.08f) else mutedColor.copy(alpha = 0.04f),
                                radius = radius - 6f
                            )

                            // Rotating degree ticks
                            rotate(degrees = smoothDialRotation, pivot = Offset(cx, cy)) {
                                for (deg in 0 until 360 step 15) {
                                    val isCardinal = deg % 90 == 0
                                    val tickLen = if (isCardinal) 22f else 10f
                                    rotate(degrees = deg.toFloat(), pivot = Offset(cx, cy)) {
                                        drawLine(
                                            color = if (deg == 0) gold else mutedColor.copy(alpha = if (isCardinal) 0.8f else 0.4f),
                                            start = Offset(cx, cy - radius + 8f),
                                            end = Offset(cx, cy - radius + 8f + tickLen),
                                            strokeWidth = if (isCardinal) 4f else 2f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }

                            // Qibla directional pointer arrow
                            rotate(degrees = smoothNeedleRotation, pivot = Offset(cx, cy)) {
                                val tipY = cy - radius + 34f
                                val arrowPath = Path().apply {
                                    moveTo(cx, tipY)
                                    lineTo(cx - 22f, tipY + 56f)
                                    lineTo(cx, tipY + 42f)
                                    lineTo(cx + 22f, tipY + 56f)
                                    close()
                                }
                                drawPath(path = arrowPath, color = emerald)
                                drawLine(
                                    color = emerald,
                                    start = Offset(cx, cy),
                                    end = Offset(cx, tipY + 44f),
                                    strokeWidth = 7f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // Center Kaaba marker dot
                            drawCircle(color = inkColor, radius = 14f)
                            drawCircle(color = gold, radius = 7f)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 64.dp)
                        ) {
                            Text(
                                text = "${qiblaBearing.roundToInt()}°",
                                fontFamily = IbmPlexMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = EmeraldBrand
                            )
                            Text(
                                text = "QIBLA",
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 10.sp,
                                color = InkMuted
                            )
                        }
                    }

                    Text(
                        text = locationLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )

                    EmeraldPrimaryButton(
                        text = if (usingGps) "Refresh GPS Location" else "Use My GPS Location",
                        onClick = {
                            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                refreshLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        testTag = "qibla_use_gps_button",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}
