package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.DzikirPreset
import com.example.ui.viewmodel.DzikirPresets
import com.example.ui.viewmodel.IbadahUiState
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    uiState: IbadahUiState,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (DzikirPreset) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val haptics = LocalHapticFeedback.current
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val preset = uiState.activePreset
    val safeTarget = uiState.tasbihTarget.coerceAtLeast(1)
    val progress = (uiState.tasbihCount.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbih_ring_progress",
    )
    val targetReached = uiState.tasbihCount >= safeTarget

    // Track completed rounds accurately inside the active session (independent of lifetime total / target switches)
    var sessionCompletedRounds by rememberSaveable { mutableIntStateOf(0) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var customTargetInput by remember { mutableStateOf("") }

    val nextPreset = remember(preset.id) {
        val idx = DzikirPresets.all.indexOfFirst { it.id == preset.id }
        DzikirPresets.all[(idx + 1) % DzikirPresets.all.size]
    }

    val tapInteractionSource = remember { MutableInteractionSource() }
    val isPressed by tapInteractionSource.collectIsPressedAsState()
    val orbScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tasbih_orb_scale",
    )
    val activeRingColor by animateColorAsState(
        targetValue = if (targetReached) GoldAccent else EmeraldPrimary,
        label = "tasbih_ring_color",
    )
    val arabicFontSize = remember(preset.arabic.length) {
        when {
            preset.arabic.length > 26 -> 27.sp
            preset.arabic.length > 18 -> 30.sp
            else -> 34.sp
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                )
            },
            title = { Text("Reset Hitungan?") },
            text = {
                Text(
                    "Hitungan putaran saat ini (${uiState.tasbihCount}×) akan dikembalikan ke 0. Total dzikir sepanjang waktu tetap tersimpan."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReset()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Batal")
                }
            },
        )
    }

    if (showCustomTargetDialog) {
        val parsed = customTargetInput.toIntOrNull()
        val isValid = parsed != null && parsed in 1..9999
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text("Target Dzikir Kustom") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Masukkan jumlah target hitungan per putaran (1–9.999).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = customTargetInput,
                        onValueChange = { text ->
                            customTargetInput = text.filter { it.isDigit() }.take(4)
                        },
                        label = { Text("Jumlah Target") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (parsed != null) {
                            onSelectTarget(parsed)
                        }
                        showCustomTargetDialog = false
                    },
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (onBack != null) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Tasbih Digital",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Putaran sesi: $sessionCompletedRounds selesai • Tersimpan otomatis",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("tasbih_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onToggleVibrate(!uiState.tasbihVibrate) },
                        modifier = Modifier.testTag("tasbih_vibrate_toggle"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = if (uiState.tasbihVibrate) "Matikan getar tasbih" else "Nyalakan getar tasbih",
                            tint = if (uiState.tasbihVibrate) {
                                EmeraldPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Emerald-Styled Dzikir Preset Selector
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(DzikirPresets.all, key = { it.id }) { item ->
                            val selected = item.id == preset.id
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectPreset(item) },
                                label = {
                                    Text(
                                        text = item.title,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tasbih_preset_${item.id}"),
                            )
                        }
                    }
                }

                // Active Dzikir Reading Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.42f)),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = preset.arabic,
                                fontFamily = AmiriArabic,
                                fontSize = arabicFontSize,
                                lineHeight = arabicFontSize * 1.48f,
                                textAlign = TextAlign.Center,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = preset.latin,
                                style = MaterialTheme.typography.titleMedium,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "\"${preset.meaning}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Tactile Glowing Bead-Ring Tasbih Orb
                item {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val beadCount = remember(safeTarget) {
                        when {
                            safeTarget <= 33 -> safeTarget
                            else -> 33
                        }
                    }
                    val litBeads = (progress * beadCount).roundToInt()

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .size(268.dp),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val outerRadius = size.minDimension / 2f
                            val beadOrbit = outerRadius - 6.dp.toPx()

                            // Outer Tasbih Beads
                            for (i in 0 until beadCount) {
                                val angleRad = Math.toRadians((i * 360.0 / beadCount) - 90.0)
                                val bx = cx + (cos(angleRad) * beadOrbit).toFloat()
                                val by = cy + (sin(angleRad) * beadOrbit).toFloat()
                                val isLit = i < litBeads
                                drawCircle(
                                    color = when {
                                        targetReached -> GoldAccent
                                        isLit -> EmeraldPrimary
                                        else -> trackColor.copy(alpha = 0.85f)
                                    },
                                    radius = if (isLit || targetReached) 3.8.dp.toPx() else 2.6.dp.toPx(),
                                    center = Offset(bx, by),
                                )
                            }

                            // Smooth Progress Ring
                            val strokePx = 10.dp.toPx()
                            val inset = 22.dp.toPx()
                            val arcSize = size.minDimension - inset * 2f
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
                                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = activeRingColor,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
                                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(204.dp)
                                .scale(orbScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        if (targetReached) {
                                            listOf(GoldAccent, Color(0xFF9A6F18), EmeraldMidnight)
                                        } else {
                                            listOf(EmeraldPrimary, Color(0xFF095143), EmeraldMidnight)
                                        }
                                    )
                                )
                                .clickable(
                                    interactionSource = tapInteractionSource,
                                    indication = ripple(bounded = true, color = GoldLight),
                                ) {
                                    val willReachTarget = uiState.tasbihCount + 1 == safeTarget
                                    if (willReachTarget) {
                                        sessionCompletedRounds += 1
                                    }
                                    if (uiState.tasbihVibrate) {
                                        haptics.performHapticFeedback(
                                            if (willReachTarget) {
                                                HapticFeedbackType.LongPress
                                            } else {
                                                HapticFeedbackType.TextHandleMove
                                            }
                                        )
                                    }
                                    onIncrement()
                                }
                                .testTag("tasbih_tap_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = "${(progress * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldLight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = uiState.tasbihCount.toString(),
                                    fontSize = if (uiState.tasbihCount >= 1000) 44.sp else 54.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Target ${"%,d".format(localeId, uiState.tasbihTarget)}×",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.90f),
                                )
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (targetReached) Icons.Default.CheckCircle else Icons.Default.TouchApp,
                                        contentDescription = null,
                                        tint = if (targetReached) GoldLight else Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = if (targetReached) "Selesai! Ketuk ulang" else "Ketuk di sini",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Celebration CTA to Continue Next Wirid Preset when Target Reached
                item {
                    androidx.compose.animation.AnimatedVisibility(visible = targetReached) {
                        Surface(
                            onClick = { onSelectPreset(nextPreset) },
                            shape = RoundedCornerShape(16.dp),
                            color = GoldAccent.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("tasbih_next_preset_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Alhamdulillah! Lanjut ke ${nextPreset.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldMidnight,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = EmeraldMidnight,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                // Target Chips (+ Custom) & Control Buttons (-1 Undo / Reset with confirm)
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            items(listOf(33, 99, 100, 1000)) { target ->
                                val selected = uiState.tasbihTarget == target
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTarget(target) },
                                    label = {
                                        Text(
                                            text = "${target}×",
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = EmeraldPrimary,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("tasbih_target_$target"),
                                )
                            }
                            item {
                                val isCustom = uiState.tasbihTarget !in listOf(33, 99, 100, 1000)
                                FilterChip(
                                    selected = isCustom,
                                    onClick = {
                                        customTargetInput = uiState.tasbihTarget.toString()
                                        showCustomTargetDialog = true
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    label = {
                                        Text(if (isCustom) "${uiState.tasbihTarget}×" else "Kustom")
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = EmeraldPrimary,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("tasbih_target_custom"),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onDecrement,
                                enabled = uiState.tasbihCount > 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tasbih_undo_button"),
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kurangi (-1)")
                            }

                            OutlinedButton(
                                onClick = {
                                    if (uiState.tasbihCount > 0) {
                                        showResetConfirm = true
                                    } else {
                                        onReset()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tasbih_reset_button"),
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Reset Hitungan")
                            }
                        }
                    }
                }

                // Summary & Progress Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Total Dzikir Sepanjang Waktu",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Sisa putaran ini: ${(safeTarget - uiState.tasbihCount).coerceAtLeast(0)}× lagi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "${"%,d".format(localeId, uiState.tasbihTotalLifetime)}×",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = activeRingColor,
                                trackColor = MaterialTheme.colorScheme.surface,
                            )
                        }
                    }
                }
            }
        }
    }
}
