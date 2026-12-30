package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import java.text.NumberFormat
import java.util.Locale

private enum class FidyahMode(val label: String, val desc: String) {
    MAKAN_BAZNAS("Makanan Siap Saji (SK BAZNAS)", "Standar nilai makan layak 1 porsi/hari (umumnya Rp 50.000 - Rp 60.000)"),
    BERAS_MUD("Beras 1 Mud (~675 Gram)", "Takaran bahan pokok 1 mud (0,675 kg) atau 1,5 kg menurut sebagian mazhab"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FidyahScreen(
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    BackHandler(
        onBack = {
            audioManager.stop()
            onBack()
        }
    )

    var missedDays by remember { mutableIntStateOf(7) }
    var mode by remember { mutableStateOf(FidyahMode.MAKAN_BAZNAS) }
    var ratePerDayText by remember { mutableStateOf("60000") }
    var multiplierYears by remember { mutableIntStateOf(1) }

    val ratePerDay = ratePerDayText.filter { it.isDigit() }.toLongOrNull() ?: 60_000L
    val totalDaysFactor = missedDays * multiplierYears
    val totalFidyahRp = totalDaysFactor * ratePerDay
    val totalRiceKg = totalDaysFactor * 0.675

    val niatFidyahArabic = "نَوَيْتُ أَنْ أُخْرِجَ هٰذِهِ الْفِدْيَةَ عَنْ إِفْطَارِ صَوْمِ رَمَضَانَ فَرْضًا لِلّٰهِ تَعَالَى"
    val niatFidyahLatin = "Nawaitu an ukhrija hāżihil-fidyata 'an ifṭāri ṣaumi Ramaḍāna farḍan lillāhi ta'ālā."
    val niatFidyahMean = "Aku niat mengeluarkan fidyah ini sebagai pengganti puasa Ramadhan yang ditinggalkan fardhu karena Allah Ta'ala."

    val formattedTotal = remember(totalFidyahRp) {
        "Rp ${NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(totalFidyahRp)}"
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_fidyah),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Hitung Kewajiban Fidyah Puasa & Niat",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        audioManager.stop()
                        onBack()
                    },
                    modifier = Modifier.testTag("fidyah_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmeraldMidnight,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(EmeraldMidnight, EmeraldPrimary.copy(alpha = 0.88f))
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Ketentuan Syariat Fidyah (QS. Al-Baqarah: 184)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = "Diwajibkan bagi lansia lemah, sakit menahun yang sulit sembuh, atau ibu hamil/menyusui sesuai ketentuan fikih per hari yang ditinggalkan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldLight,
                            )
                        }
                    }
                }

                // Input Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(FidyahMode.entries) { m ->
                                    FilterChip(
                                        selected = mode == m,
                                        onClick = {
                                            mode = m
                                            ratePerDayText = if (m == FidyahMode.MAKAN_BAZNAS) "60000" else "12000"
                                        },
                                        label = { Text(if (m == FidyahMode.MAKAN_BAZNAS) "Makanan Siap Saji" else "Beras 1 Mud") },
                                    )
                                }
                            }
                            Text(
                                text = mode.desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Jumlah Hari Puasa Ditinggalkan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("1 hari = memberi makan 1 orang miskin", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { missedDays = (missedDays - 1).coerceAtLeast(1) }) {
                                        Icon(Icons.Default.Remove, contentDescription = "Kurangi hari")
                                    }
                                    Text("$missedDays", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { missedDays = (missedDays + 1).coerceAtMost(365) }) {
                                        Icon(Icons.Default.Add, contentDescription = "Tambah hari")
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Faktor Keterlambatan (Tahun)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("Biarkan 1× jika tidak menunda lintas Ramadhan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { multiplierYears = (multiplierYears - 1).coerceAtLeast(1) }) {
                                        Icon(Icons.Default.Remove, contentDescription = "Kurangi tahun")
                                    }
                                    Text("${multiplierYears}×", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { multiplierYears = (multiplierYears + 1).coerceAtMost(10) }) {
                                        Icon(Icons.Default.Add, contentDescription = "Tambah tahun")
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = ratePerDayText,
                                onValueChange = { ratePerDayText = it.filter { c -> c.isDigit() } },
                                label = {
                                    Text(
                                        if (mode == FidyahMode.MAKAN_BAZNAS) "Nilai 1 Porsi Makan Layak / Hari (Rp)"
                                        else "Harga 1 Mud Beras (~675g) (Rp)"
                                    )
                                },
                                prefix = { Text("Rp ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // Result Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.5.dp, EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Total Kewajiban Fidyah Anda",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = formattedTotal,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldMidnight,
                            )
                            if (mode == FidyahMode.BERAS_MUD) {
                                Text(
                                    text = "Atau setara ${"%.2f".format(totalRiceKg)} kg beras ($totalDaysFactor mud untuk $totalDaysFactor orang miskin).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            } else {
                                Text(
                                    text = "Setara $totalDaysFactor porsi makanan pokok layak untuk kaum fakir miskin.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            HorizontalDivider(color = EmeraldPrimary.copy(alpha = 0.25f))
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString("Perhitungan Fidyah (Adzani): $missedDays hari × ${multiplierYears}× = $formattedTotal ($totalDaysFactor porsi/mud)")
                                    )
                                    onShowMessage("Hasil fidyah disalin")
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Salin Rincian Fidyah")
                            }
                        }
                    }
                }

                // Niat Fidyah Card with Audio
                item {
                    val fidyahTrackId = "niat_fidyah"
                    val isPlaying = audioState.currentTrackId == fidyahTrackId && audioState.isPlaying
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Bacaan Niat Menunaikan Fidyah",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                IbadahAudioIconButton(
                                    isActive = audioState.currentTrackId == fidyahTrackId,
                                    isPlaying = isPlaying,
                                    isPreparing = audioState.currentTrackId == fidyahTrackId && audioState.isPreparing,
                                    contentDescription = "Putar audio niat fidyah",
                                    onClick = {
                                        audioManager.toggleSingle(
                                            context,
                                            IbadahAudioTrack(
                                                id = fidyahTrackId,
                                                title = "Niat Menunaikan Fidyah",
                                                rawResId = R.raw.fidyah_niat,
                                                ttsArabicText = niatFidyahArabic,
                                                ttsIndonesianText = "Niat Fidyah. $niatFidyahMean",
                                                preferArabicTts = true,
                                            ),
                                            onUnavailable = { onShowMessage("Audio niat fidyah tidak dapat diputar saat ini") },
                                        )
                                    },
                                    testTag = "play_niat_fidyah",
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString("$niatFidyahArabic\n$niatFidyahLatin\n\"$niatFidyahMean\""))
                                        onShowMessage("Niat fidyah disalin")
                                    },
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.cd_copy), tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = niatFidyahArabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 23.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = niatFidyahLatin,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = EmeraldPrimary,
                                    )
                                    Text(
                                        text = "\"$niatFidyahMean\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Niat Fidyah Puasa",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}
