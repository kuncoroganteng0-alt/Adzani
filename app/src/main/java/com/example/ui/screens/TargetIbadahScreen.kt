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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.IbadahUiState
import kotlin.math.roundToInt

private data class DailySunnahGoal(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardNote: String,
)

private val dailySunnahGoals = listOf(
    DailySunnahGoal(
        id = "tahajud",
        title = "Sholat Tahajud / Witir",
        subtitle = "Minimal 2 rakaat di sepertiga malam terakhir",
        rewardNote = "Sholat paling utama setelah sholat fardhu (HR. Muslim)",
    ),
    DailySunnahGoal(
        id = "rawatib",
        title = "Sholat Sunnah Rawatib",
        subtitle = "Qabliyah Subuh atau 12 rakaat pengiring fardhu",
        rewardNote = "Dua rakaat sebelum Subuh lebih baik dari dunia dan seisinya",
    ),
    DailySunnahGoal(
        id = "dhuha",
        title = "Sholat Dhuha",
        subtitle = "2–8 rakaat pada waktu pagi hingga menjelang Dzuhur",
        rewardNote = "Sedekah bagi seluruh 360 persendian tubuh setiap pagi",
    ),
    DailySunnahGoal(
        id = "tilawah",
        title = "Tilawah Al-Quran Harian",
        subtitle = "Minimal 1 halaman atau 10 ayat dengan tadabbur",
        rewardNote = "Satu huruf dibalas sepuluh kebaikan (HR. Tirmidzi)",
    ),
    DailySunnahGoal(
        id = "dzikir_pp",
        title = "Dzikir Pagi & Petang",
        subtitle = "Menjaga benteng perlindungan diri pagi & sore",
        rewardNote = "Membawa ketenangan jiwa dan kecukupan urusan",
    ),
    DailySunnahGoal(
        id = "sedekah",
        title = "Sedekah Subuh / Infaq Harian",
        subtitle = "Berbagi harta, senyuman, atau bantuan kepada sesama",
        rewardNote = "Malaikat mendoakan ganti bagi orang yang berinfak di pagi hari",
    ),
    DailySunnahGoal(
        id = "istighfar_100",
        title = "Istighfar & Shalawat Harian",
        subtitle = "Memperbanyak istighfar & shalawat atas Nabi SAW",
        rewardNote = "Membuka pintu rahmat dan pengampunan dosa",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetIbadahScreen(
    ibadahState: IbadahUiState,
    onToggleTarget: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val completedSunnah = dailySunnahGoals.count { ibadahState.dailyTargetItems.contains(it.id) }
    val obligatoryDone = ibadahState.completedPrayersToday.count { it.isObligatory }
    val totalScoreRatio = ((completedSunnah + obligatoryDone).toFloat() / (dailySunnahGoals.size + 5).toFloat()).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_target_ibadah),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Evaluasi Amal & Istiqomah Harian",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("target_ibadah_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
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
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "Skor Konsistensi Hari Ini",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = "${(totalScoreRatio * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.displayMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldLight,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$obligatoryDone/5 Sholat Wajib",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "$completedSunnah/${dailySunnahGoals.size} Amalan Sunnah",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldLight,
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { totalScoreRatio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = GoldLight,
                                trackColor = Color.White.copy(alpha = 0.2f),
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = GoldAccent)
                            Text(
                                text = "\"Amalan yang paling dicintai oleh Allah adalah amalan yang terus-menerus (istiqomah) walaupun sedikit.\" (HR. Bukhari & Muslim)",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                items(dailySunnahGoals, key = { it.id }) { goal ->
                    val checked = ibadahState.dailyTargetItems.contains(goal.id)
                    Surface(
                        onClick = { onToggleTarget(goal.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (checked) 1.5.dp else 1.dp,
                            color = if (checked) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("target_goal_${goal.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (checked) "${goal.title} selesai" else "Tandai ${goal.title}",
                                tint = if (checked) EmeraldPrimary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = goal.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = goal.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = goal.rewardNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
