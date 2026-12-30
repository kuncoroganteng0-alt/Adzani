package com.example.ui.screens

import android.hardware.SensorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.compass.CompassManager
import com.example.compass.CompassReading
import com.example.data.calc.QiblaCalculator
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.PrayerUiState
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val AlignedMint = Color(0xFF69F0AE)

@Composable
fun KiblatScreen(
    uiState: PrayerUiState,
    onOpenCityPicker: () -> Unit,
    onRefreshGps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val compassManager = remember(context) { CompassManager(context) }
    val reading by remember(uiState.city.latitude, uiState.city.longitude) {
        compassManager.observeAzimuth(uiState.city.latitude, uiState.city.longitude)
    }.collectAsStateWithLifecycle(initialValue = CompassReading())

    var showCalibrationDialog by remember { mutableStateOf(false) }

    val qiblaBearing = uiState.qiblaBearing.toFloat()
    val relativeAngle = ((qiblaBearing - reading.azimuthDegrees) % 360f + 540f) % 360f - 180f
    val isAligned = reading.sensorAvailable && reading.hasReading && abs(relativeAngle) <= 3.0f

    // Continuous shortest-path angles prevent spinning 350° backward across 0°/360°
    var continuousDialTarget by remember { mutableFloatStateOf(-reading.azimuthDegrees) }
    var continuousQiblaTarget by remember { mutableFloatStateOf(relativeAngle) }
    var didSnapInitial by remember { mutableStateOf(false) }

    LaunchedEffect(reading.azimuthDegrees, relativeAngle, reading.hasReading) {
        if (!reading.hasReading) return@LaunchedEffect
        if (!didSnapInitial) {
            continuousDialTarget = -reading.azimuthDegrees
            continuousQiblaTarget = relativeAngle
            didSnapInitial = true
        } else {
            val dialDelta = ((-reading.azimuthDegrees - continuousDialTarget) % 360f + 540f) % 360f - 180f
            continuousDialTarget += dialDelta

            val qiblaDelta = ((relativeAngle - continuousQiblaTarget) % 360f + 540f) % 360f - 180f
            continuousQiblaTarget += qiblaDelta
        }
    }

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = continuousDialTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "dial_rotation",
    )
    val animatedQiblaNeedle by animateFloatAsState(
        targetValue = continuousQiblaTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "qibla_needle",
    )

    val accuracyInfo = remember(reading.accuracy, reading.sensorAvailable, reading.hasReading, reading.hasInterference) {
        when {
            !reading.sensorAvailable -> "Tanpa Sensor" to Color(0xFFC62828)
            !reading.hasReading -> "Membaca..." to Color(0xFF9E7718)
            reading.hasInterference -> "Gangguan Magnet" to Color(0xFFE65100)
            reading.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "Akurasi Tinggi" to EmeraldPrimary
            reading.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Akurasi Sedang" to Color(0xFF9E7718)
            else -> "Perlu Kalibrasi" to Color(0xFFC62828)
        }
    }

    val citySummary = remember(uiState.city.district, uiState.city.name) {
        buildList {
            if (uiState.city.district.isNotBlank()) add(uiState.city.district)
            add(uiState.city.name)
        }.joinToString(", ")
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CompassCalibration,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                )
            },
            title = { Text("Cara Kalibrasi Kompas") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. Jauhkan ponsel dari casing magnet, laptop, speaker, atau rangka besi.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "2. Putar ponsel perlahan membentuk pola angka 8 di udara sebanyak 3–5 kali.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "3. Pegang ponsel datar sejajar tanah saat membaca arah Ka'bah.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (reading.magneticFieldUt > 0f) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Medan magnet terbaca: ${"%.1f".format(localeId, reading.magneticFieldUt)} µT (normal: 25–65 µT).",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (reading.hasInterference) Color(0xFFE65100) else EmeraldPrimary,
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showCalibrationDialog = false }) {
                    Text("Mengerti")
                }
            },
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Emerald-Gold Header Strip
            item {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    color = EmeraldMidnight,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF0A4D3E).copy(alpha = 0.72f),
                                            EmeraldMidnight,
                                        )
                                    )
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, GoldAccent.copy(alpha = 0.8f), Color.Transparent)
                                    )
                                ),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.qibla_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "$citySummary • ${QiblaCalculator.cardinalDirection(uiState.qiblaBearing)} (${"%.1f".format(localeId, uiState.qiblaBearing)}°)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldLight,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                onClick = onRefreshGps,
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("qibla_gps_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MyLocation,
                                        contentDescription = stringResource(R.string.cd_location_gps),
                                        tint = GoldLight,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "GPS",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Direction Guidance & Calibration Status Card
            item {
                val bannerBg by animateColorAsState(
                    targetValue = when {
                        isAligned -> EmeraldPrimary.copy(alpha = 0.14f)
                        reading.hasInterference -> Color(0xFFE65100).copy(alpha = 0.08f)
                        else -> MaterialTheme.colorScheme.surface
                    },
                    label = "qibla_banner_bg",
                )
                val guidanceText = when {
                    !reading.sensorAvailable -> stringResource(R.string.qibla_no_sensor)
                    !reading.hasReading -> "Membaca sensor kompas..."
                    isAligned -> stringResource(R.string.qibla_aligned)
                    relativeAngle < 0 -> "${stringResource(R.string.qibla_turn_left)} ${abs(relativeAngle).roundToInt()}°"
                    else -> "${stringResource(R.string.qibla_turn_right)} ${abs(relativeAngle).roundToInt()}°"
                }
                val guidanceIcon = when {
                    isAligned -> Icons.Default.CheckCircle
                    !reading.hasReading -> Icons.Default.Explore
                    relativeAngle < 0 -> Icons.AutoMirrored.Filled.RotateLeft
                    else -> Icons.AutoMirrored.Filled.RotateRight
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bannerBg,
                    border = BorderStroke(
                        width = if (isAligned) 1.6.dp else 1.dp,
                        color = when {
                            isAligned -> EmeraldPrimary
                            reading.hasInterference -> Color(0xFFE65100).copy(alpha = 0.5f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                if (reading.sensorAvailable && !reading.hasReading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = EmeraldPrimary,
                                    )
                                } else {
                                    Icon(
                                        imageVector = guidanceIcon,
                                        contentDescription = null,
                                        tint = if (isAligned) EmeraldPrimary else GoldAccent,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = guidanceText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAligned) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            Spacer(Modifier.width(8.dp))
                            Surface(
                                onClick = { showCalibrationDialog = true },
                                shape = RoundedCornerShape(50),
                                color = accuracyInfo.second.copy(alpha = 0.14f),
                                modifier = Modifier.heightIn(min = 36.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Info kalibrasi kompas",
                                        tint = accuracyInfo.second,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = accuracyInfo.first,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accuracyInfo.second,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = reading.sensorAvailable && reading.hasInterference) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFE65100).copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = Color(0xFFE65100),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Terdeteksi gangguan magnet (${"%.0f".format(localeId, reading.magneticFieldUt)} µT). Jauhkan dari benda logam.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = reading.sensorAvailable && reading.hasReading && !reading.isLevel) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GoldAccent.copy(alpha = 0.16f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ScreenRotation,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Pegang ponsel lebih datar/rata untuk akurasi kompas terbaik.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Upgraded Astrolabe Compass Dial with Outer Top Alignment Chevron
            item {
                val ringBorderColor by animateColorAsState(
                    targetValue = if (isAligned) AlignedMint else GoldAccent.copy(alpha = 0.65f),
                    label = "astrolabe_border",
                )
                val pointerColor by animateColorAsState(
                    targetValue = if (isAligned) AlignedMint else GoldLight,
                    label = "top_pointer_color",
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    // Fixed Top Phone-Heading Pointer Chevron
                    Canvas(modifier = Modifier.size(width = 24.dp, height = 14.dp)) {
                        val p = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path = p, color = pointerColor)
                    }
                    Spacer(Modifier.height(4.dp))

                    Surface(
                        shape = CircleShape,
                        color = EmeraldMidnight,
                        border = BorderStroke(if (isAligned) 3.5.dp else 2.5.dp, ringBorderColor),
                        tonalElevation = 10.dp,
                        shadowElevation = if (isAligned) 12.dp else 6.dp,
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .widthIn(max = 336.dp)
                            .aspectRatio(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            if (isAligned) Color(0xFF0E6A52) else Color(0xFF0B5242),
                                            EmeraldMidnight,
                                            Color(0xFF04140F),
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                            ) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val radius = size.minDimension / 2f

                                // Outer concentric astrolabe rings
                                drawCircle(
                                    color = GoldAccent.copy(alpha = 0.28f),
                                    radius = radius * 0.96f,
                                    style = Stroke(width = 1.5.dp.toPx()),
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.12f),
                                    radius = radius * 0.72f,
                                    style = Stroke(width = 1.dp.toPx()),
                                )
                                drawCircle(
                                    color = GoldAccent.copy(alpha = if (isAligned) 0.55f else 0.18f),
                                    radius = radius * 0.36f,
                                    style = Stroke(width = 1.5.dp.toPx()),
                                )

                                // Live angular gap arc between phone top (0°) and Qibla needle
                                if (reading.hasReading && !isAligned && abs(relativeAngle) <= 180f) {
                                    val arcRadius = radius * 0.91f
                                    drawArc(
                                        color = GoldLight.copy(alpha = 0.36f),
                                        startAngle = -90f,
                                        sweepAngle = relativeAngle,
                                        useCenter = false,
                                        topLeft = Offset(cx - arcRadius, cy - arcRadius),
                                        size = Size(arcRadius * 2f, arcRadius * 2f),
                                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                } else if (isAligned) {
                                    drawCircle(
                                        color = AlignedMint.copy(alpha = 0.28f),
                                        radius = radius * 0.91f,
                                        style = Stroke(width = 6.dp.toPx()),
                                    )
                                }

                                // Subtle fixed crosshair referencing phone top axis
                                drawLine(
                                    color = Color.White.copy(alpha = 0.10f),
                                    start = Offset(cx, cy - radius * 0.92f),
                                    end = Offset(cx, cy + radius * 0.92f),
                                    strokeWidth = 1.dp.toPx(),
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.10f),
                                    start = Offset(cx - radius * 0.92f, cy),
                                    end = Offset(cx + radius * 0.92f, cy),
                                    strokeWidth = 1.dp.toPx(),
                                )

                                // Rotating Compass Rose (True North Dial)
                                rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                                    for (deg in 0 until 360 step 5) {
                                        val rad = Math.toRadians(deg.toDouble() - 90.0)
                                        val isCardinal = deg % 90 == 0
                                        val isThirty = deg % 30 == 0
                                        val isFifteen = deg % 15 == 0
                                        val innerFactor = when {
                                            isCardinal -> 0.78f
                                            isThirty -> 0.84f
                                            isFifteen -> 0.87f
                                            else -> 0.91f
                                        }
                                        val inner = radius * innerFactor
                                        val outer = radius * 0.95f
                                        val tickColor = when {
                                            deg == 0 -> Color(0xFFFF6E6E)
                                            isCardinal -> GoldLight
                                            isThirty -> Color.White.copy(alpha = 0.80f)
                                            else -> Color.White.copy(alpha = 0.24f)
                                        }
                                        drawLine(
                                            color = tickColor,
                                            start = Offset(
                                                cx + (cos(rad) * inner).toFloat(),
                                                cy + (sin(rad) * inner).toFloat(),
                                            ),
                                            end = Offset(
                                                cx + (cos(rad) * outer).toFloat(),
                                                cy + (sin(rad) * outer).toFloat(),
                                            ),
                                            strokeWidth = when {
                                                isCardinal -> 3.2.dp.toPx()
                                                isThirty -> 2.dp.toPx()
                                                else -> 1.dp.toPx()
                                            },
                                            cap = StrokeCap.Round,
                                        )
                                    }

                                    // Upright Cardinal Labels (counter-rotated so text never flips upside-down)
                                    drawUprightLabel(textMeasurer, "U", 0.0, animatedDialRotation, cx, cy, radius * 0.67f, Color(0xFFFF8A80), 15f, true)
                                    drawUprightLabel(textMeasurer, "T", 90.0, animatedDialRotation, cx, cy, radius * 0.67f, GoldLight, 14f, true)
                                    drawUprightLabel(textMeasurer, "S", 180.0, animatedDialRotation, cx, cy, radius * 0.67f, Color.White.copy(alpha = 0.86f), 14f, true)
                                    drawUprightLabel(textMeasurer, "B", 270.0, animatedDialRotation, cx, cy, radius * 0.67f, GoldLight, 14f, true)

                                    // Subtle Intercardinal Labels
                                    drawUprightLabel(textMeasurer, "TL", 45.0, animatedDialRotation, cx, cy, radius * 0.66f, Color.White.copy(alpha = 0.48f), 10f, false)
                                    drawUprightLabel(textMeasurer, "TG", 135.0, animatedDialRotation, cx, cy, radius * 0.66f, Color.White.copy(alpha = 0.48f), 10f, false)
                                    drawUprightLabel(textMeasurer, "BD", 225.0, animatedDialRotation, cx, cy, radius * 0.66f, Color.White.copy(alpha = 0.48f), 10f, false)
                                    drawUprightLabel(textMeasurer, "BL", 315.0, animatedDialRotation, cx, cy, radius * 0.66f, Color.White.copy(alpha = 0.48f), 10f, false)
                                }

                                // Rotating Qibla Beam & Ka'bah Needle
                                rotate(degrees = animatedQiblaNeedle, pivot = Offset(cx, cy)) {
                                    val needleColor = if (isAligned) AlignedMint else GoldAccent

                                    // Golden/Emerald luminous directional beam
                                    drawLine(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                if (isAligned) AlignedMint else GoldLight,
                                                Color.Transparent,
                                            ),
                                            startY = cy - radius * 0.86f,
                                            endY = cy,
                                        ),
                                        start = Offset(cx, cy),
                                        end = Offset(cx, cy - radius * 0.80f),
                                        strokeWidth = 4.5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )

                                    // Crisp Needle Arrowhead
                                    val tipY = cy - radius * 0.85f
                                    val wingY = cy - radius * 0.58f
                                    val arrowPath = Path().apply {
                                        moveTo(cx, tipY)
                                        lineTo(cx + 12.dp.toPx(), wingY)
                                        lineTo(cx, wingY + 6.dp.toPx())
                                        lineTo(cx - 12.dp.toPx(), wingY)
                                        close()
                                    }
                                    drawPath(path = arrowPath, color = needleColor)

                                    // Subtle tail counterweight
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.25f),
                                        start = Offset(cx, cy),
                                        end = Offset(cx, cy + radius * 0.28f),
                                        strokeWidth = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )

                                    // Ka'bah Miniature Gold-Trimmed Icon inside the needle
                                    val kaabaSize = 20.dp.toPx()
                                    val kaabaTop = cy - radius * 0.46f
                                    drawRoundRect(
                                        color = Color(0xFF141414),
                                        topLeft = Offset(cx - kaabaSize / 2f, kaabaTop),
                                        size = Size(kaabaSize, kaabaSize),
                                        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                                    )
                                    drawRoundRect(
                                        color = if (isAligned) AlignedMint else GoldLight,
                                        topLeft = Offset(cx - kaabaSize / 2f, kaabaTop),
                                        size = Size(kaabaSize, kaabaSize),
                                        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                                        style = Stroke(width = 1.6.dp.toPx()),
                                    )
                                    // Kiswah golden band
                                    drawLine(
                                        color = GoldLight,
                                        start = Offset(cx - kaabaSize / 2f + 2.dp.toPx(), kaabaTop + 5.5.dp.toPx()),
                                        end = Offset(cx + kaabaSize / 2f - 2.dp.toPx(), kaabaTop + 5.5.dp.toPx()),
                                        strokeWidth = 2.2.dp.toPx(),
                                    )
                                }

                                // Center Astrolabe Pivot Jewel
                                drawCircle(
                                    color = if (isAligned) AlignedMint else GoldAccent,
                                    radius = 12.dp.toPx(),
                                    center = Offset(cx, cy),
                                )
                                drawCircle(
                                    color = EmeraldMidnight,
                                    radius = 6.dp.toPx(),
                                    center = Offset(cx, cy),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isAligned) "Bagian atas ponsel sudah menghadap Ka'bah" else "Arahkan panah emas ke segitiga di puncak kompas",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAligned) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isAligned) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Live Heading & Difference Strip
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CompassStatMini(
                            label = "Arah Ponsel",
                            value = if (reading.hasReading) {
                                "${reading.azimuthDegrees.roundToInt()}°"
                            } else {
                                "—"
                            },
                        )
                        CompassStatDivider()
                        CompassStatMini(
                            label = "Sudut Kiblat",
                            value = "${uiState.qiblaBearing.roundToInt()}°",
                        )
                        CompassStatDivider()
                        CompassStatMini(
                            label = "Selisih",
                            value = when {
                                !reading.hasReading -> "—"
                                isAligned -> "0°"
                                else -> "${abs(relativeAngle).roundToInt()}°"
                            },
                            highlight = isAligned,
                        )
                    }
                }
            }

            // Metrics Row: Qibla Bearing & Distance to Ka'bah
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.qibla_bearing_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${"%.1f".format(localeId, uiState.qiblaBearing)}°",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = "${QiblaCalculator.cardinalDirection(uiState.qiblaBearing)} (True North)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.qibla_distance_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${"%,d".format(localeId, uiState.qiblaDistanceKm.roundToInt())} km",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = "Ke Masjidil Haram",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Location Metadata, Calibration Guide & City Change CTA
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val gpsInfoText = buildList {
                            add(uiState.city.formattedCoords())
                            uiState.city.accuracyMeters?.let { add("±${it.toInt()} m") }
                            uiState.city.altitudeMeters?.let { add("${it.toInt()} mdpl") }
                            if (uiState.city.providerLabel.isNotBlank()) add(uiState.city.providerLabel)
                        }.joinToString(" • ")
                        Text(
                            text = gpsInfoText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = stringResource(R.string.qibla_calibration_tip),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showCalibrationDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("qibla_calibrate_button"),
                            ) {
                                Icon(Icons.Default.CompassCalibration, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kalibrasi")
                            }
                            OutlinedButton(
                                onClick = onOpenCityPicker,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("qibla_change_city_button"),
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ubah Kota")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompassStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    )
}

@Composable
private fun CompassStatMini(
    label: String,
    value: String,
    highlight: Boolean = false,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun DrawScope.drawUprightLabel(
    textMeasurer: TextMeasurer,
    label: String,
    angleDeg: Double,
    dialRotationDeg: Float,
    cx: Float,
    cy: Float,
    distance: Float,
    color: Color,
    fontSizeSp: Float,
    bold: Boolean,
) {
    val rad = Math.toRadians(angleDeg - 90.0)
    val x = cx + (cos(rad) * distance).toFloat()
    val y = cy + (sin(rad) * distance).toFloat()
    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = color,
            fontSize = fontSizeSp.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        ),
    )
    // Counter-rotate around label's own center so letters remain upright at every heading
    rotate(degrees = -dialRotationDeg, pivot = Offset(x, y)) {
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(
                x - measured.size.width / 2f,
                y - measured.size.height / 2f,
            ),
        )
    }
}
