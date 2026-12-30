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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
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
import com.example.data.local.ZakatSavedRecord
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

enum class ZakatType(val label: String) {
    FITRAH("Fitrah"),
    PENGHASILAN("Penghasilan"),
    MAAL("Maal / Harta"),
    EMAS_PERAK("Emas & Perak"),
    PERDAGANGAN("Perdagangan"),
}

private enum class IncomeBasis(val label: String) {
    BRUTO("Bruto (SK BAZNAS)"),
    NETO("Neto (Bersih)"),
}

private enum class GoldPurity(val label: String, val factor: Double) {
    K24("24K (99,9%)", 1.0),
    K22("22K (91,6%)", 0.916),
    K18("18K (75%)", 0.75),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatScreen(
    onShowMessage: (String) -> Unit,
    savedRecords: List<ZakatSavedRecord> = emptyList(),
    onSaveRecord: ((ZakatSavedRecord) -> Unit)? = null,
    onDeleteRecord: ((String) -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    if (onBack != null) {
        BackHandler(
            onBack = {
                audioManager.stop()
                onBack()
            }
        )
    }
    val clipboard = LocalClipboardManager.current
    var selectedType by remember { mutableStateOf(ZakatType.FITRAH) }

    // Fitrah state (2.5 kg or 3.5 liter per jiwa)
    var fitrahPeople by remember { mutableIntStateOf(1) }
    var fitrahUseLiter by remember { mutableStateOf(false) }
    var ricePriceText by remember { mutableStateOf("15000") }

    // Penghasilan state
    var incomeBasis by remember { mutableStateOf(IncomeBasis.BRUTO) }
    var incomeAnnualMode by remember { mutableStateOf(false) }
    var monthlySalaryText by remember { mutableStateOf("7500000") }
    var monthlyBonusText by remember { mutableStateOf("0") }
    var monthlyDebtText by remember { mutableStateOf("0") }

    // Maal state
    var savingsText by remember { mutableStateOf("120000000") }
    var investmentText by remember { mutableStateOf("30000000") }
    var receivableText by remember { mutableStateOf("0") }
    var shortTermDebtText by remember { mutableStateOf("0") }
    var maalHaulMet by remember { mutableStateOf(true) }

    // Emas & Perak state
    var isSilverMode by remember { mutableStateOf(false) }
    var goldPriceText by remember { mutableStateOf("1550000") }
    var silverPriceText by remember { mutableStateOf("18000") }
    var metalGramsText by remember { mutableStateOf("85") }
    var goldPurity by remember { mutableStateOf(GoldPurity.K24) }
    var metalHaulMet by remember { mutableStateOf(true) }

    // Perdagangan state
    var tradeInventoryText by remember { mutableStateOf("100000000") }
    var tradeProfitText by remember { mutableStateOf("45000000") }
    var tradeReceivableText by remember { mutableStateOf("15000000") }
    var tradeDebtText by remember { mutableStateOf("10000000") }
    var tradeHaulMet by remember { mutableStateOf(true) }

    val goldPricePerGram = goldPriceText.filter { it.isDigit() }.toLongOrNull() ?: 1_550_000L
    val silverPricePerGram = silverPriceText.filter { it.isDigit() }.toLongOrNull() ?: 18_000L
    val nisabAnnualRp = 85L * goldPricePerGram
    val nisabMonthlyRp = (nisabAnnualRp / 12.0).roundToLong()

    val resultSummary = remember(
        selectedType,
        fitrahPeople,
        fitrahUseLiter,
        ricePriceText,
        incomeBasis,
        incomeAnnualMode,
        monthlySalaryText,
        monthlyBonusText,
        monthlyDebtText,
        savingsText,
        investmentText,
        receivableText,
        shortTermDebtText,
        maalHaulMet,
        isSilverMode,
        goldPriceText,
        silverPriceText,
        metalGramsText,
        goldPurity,
        metalHaulMet,
        tradeInventoryText,
        tradeProfitText,
        tradeReceivableText,
        tradeDebtText,
        tradeHaulMet,
    ) {
        when (selectedType) {
            ZakatType.FITRAH -> {
                val ricePrice = ricePriceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val perPersonMeasure = if (fitrahUseLiter) 3.5 else 2.5
                val unitLabel = if (fitrahUseLiter) "liter" else "kg"
                val totalMeasure = fitrahPeople * perPersonMeasure
                val totalRp = (totalMeasure * ricePrice).roundToLong()
                ZakatCalculationResult(
                    status = if (fitrahPeople > 0 && ricePrice > 0) ZakatStatus.OBLIGATORY else ZakatStatus.NOT_YET,
                    amountRp = totalRp,
                    progressRatio = if (fitrahPeople > 0) 1f else 0f,
                    headline = "${formatRupiah(totalRp)} atau ${"%.1f".format(totalMeasure)} $unitLabel beras",
                    detail = "Takaran $fitrahPeople jiwa × $perPersonMeasure $unitLabel beras (setara 1 sha' standar BAZNAS RI & MUI).",
                    nisabLabel = "Wajib bagi setiap muslim yang memiliki kelebihan makanan pada malam & hari Idul Fitri.",
                    breakdownRows = listOf(
                        "Jumlah Jiwa" to "$fitrahPeople orang",
                        "Takaran / Jiwa" to "$perPersonMeasure $unitLabel beras",
                        "Total Beras" to "${"%.1f".format(totalMeasure)} $unitLabel",
                        "Harga Beras / $unitLabel" to formatRupiah(ricePrice),
                        "Total Zakat Fitrah" to formatRupiah(totalRp),
                    ),
                )
            }

            ZakatType.PENGHASILAN -> {
                val salary = monthlySalaryText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val bonus = monthlyBonusText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val debt = if (incomeBasis == IncomeBasis.NETO) {
                    monthlyDebtText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                } else {
                    0L
                }
                val baseIncome = (salary + bonus - debt).coerceAtLeast(0L)
                val targetNisab = if (incomeAnnualMode) nisabAnnualRp else nisabMonthlyRp
                val ratio = if (targetNisab > 0L) (baseIncome.toFloat() / targetNisab.toFloat()).coerceIn(0f, 1f) else 0f
                val reachesNisab = baseIncome >= targetNisab
                val zakatRp = if (reachesNisab) (baseIncome * 0.025).roundToLong() else 0L
                val periodSuffix = if (incomeAnnualMode) "/ tahun" else "/ bulan"
                val rows = buildList {
                    add("Gaji / Penghasilan Utama" to formatRupiah(salary))
                    add("Bonus / Pendapatan Tambahan" to formatRupiah(bonus))
                    if (incomeBasis == IncomeBasis.NETO) {
                        add("Pengurang (Kebutuhan & Cicilan)" to "- ${formatRupiah(debt)}")
                    }
                    add("Penghasilan Kena Zakat" to formatRupiah(baseIncome))
                    add("Nisab (${if (incomeAnnualMode) "Tahunan" else "Bulanan"})" to formatRupiah(targetNisab))
                    add("Tarif Zakat (2,5%)" to if (reachesNisab) formatRupiah(zakatRp) else "Rp 0 (Belum Nisab)")
                }
                ZakatCalculationResult(
                    status = if (reachesNisab) ZakatStatus.OBLIGATORY else ZakatStatus.NOT_YET,
                    amountRp = zakatRp,
                    progressRatio = ratio,
                    headline = if (reachesNisab) "${formatRupiah(zakatRp)} $periodSuffix" else "Belum Wajib Zakat",
                    detail = if (reachesNisab) {
                        "Dasar perhitungan (${incomeBasis.label}): ${formatRupiah(baseIncome)} $periodSuffix telah mencapai nisab. Zakat 2,5% wajib ditunaikan."
                    } else {
                        "Dasar perhitungan (${incomeBasis.label}): ${formatRupiah(baseIncome)} masih di bawah nisab (${formatRupiah(targetNisab)} $periodSuffix)."
                    },
                    nisabLabel = "Nisab Profesi SK BAZNAS = 85g emas (${formatRupiah(nisabAnnualRp)}/thn atau ${formatRupiah(nisabMonthlyRp)}/bln).",
                    breakdownRows = rows,
                )
            }

            ZakatType.MAAL -> {
                val savings = savingsText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val investments = investmentText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val receivables = receivableText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val debt = shortTermDebtText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val grossAssets = savings + investments + receivables
                val netAssets = (grossAssets - debt).coerceAtLeast(0L)
                val ratio = if (nisabAnnualRp > 0L) (netAssets.toFloat() / nisabAnnualRp.toFloat()).coerceIn(0f, 1f) else 0f
                val reachesNisab = netAssets >= nisabAnnualRp
                val zakatRp = if (reachesNisab && maalHaulMet) (netAssets * 0.025).roundToLong() else 0L
                val status = when {
                    reachesNisab && maalHaulMet -> ZakatStatus.OBLIGATORY
                    reachesNisab && !maalHaulMet -> ZakatStatus.WAITING_HAUL
                    else -> ZakatStatus.NOT_YET
                }
                ZakatCalculationResult(
                    status = status,
                    amountRp = zakatRp,
                    progressRatio = ratio,
                    headline = when (status) {
                        ZakatStatus.OBLIGATORY -> "${formatRupiah(zakatRp)} / tahun"
                        ZakatStatus.WAITING_HAUL -> "Menunggu Haul (1 Tahun)"
                        ZakatStatus.NOT_YET -> "Belum Mencapai Nisab"
                    },
                    detail = when (status) {
                        ZakatStatus.OBLIGATORY -> "Total harta bersih ${formatRupiah(netAssets)} telah mencapai nisab dan haul 1 tahun hijriah (2,5% wajib ditunaikan)."
                        ZakatStatus.WAITING_HAUL -> "Harta bersih ${formatRupiah(netAssets)} sudah melampaui nisab (${formatRupiah(nisabAnnualRp)}), namun wajib zakat setelah tersimpan genap 1 tahun hijriah."
                        ZakatStatus.NOT_YET -> "Harta bersih ${formatRupiah(netAssets)} masih di bawah nisab (${formatRupiah(nisabAnnualRp)})."
                    },
                    nisabLabel = "Rumus Maal: (Tabungan + Investasi + Piutang Lancar - Utang Jatuh Tempo) × 2,5%.",
                    breakdownRows = listOf(
                        "Tabungan & Saldo Kas" to formatRupiah(savings),
                        "Investasi & Surat Berharga" to formatRupiah(investments),
                        "Piutang Lancar" to formatRupiah(receivables),
                        "Utang Jatuh Tempo" to "- ${formatRupiah(debt)}",
                        "Total Harta Bersih" to formatRupiah(netAssets),
                        "Nisab (85g Emas)" to formatRupiah(nisabAnnualRp),
                        "Status Haul 1 Tahun" to if (maalHaulMet) "Terpenuhi" else "Belum 1 Tahun",
                        "Zakat Maal (2,5%)" to formatRupiah(zakatRp),
                    ),
                )
            }

            ZakatType.EMAS_PERAK -> {
                val rawGrams = metalGramsText.replace(',', '.').toDoubleOrNull() ?: 0.0
                if (isSilverMode) {
                    val nisabSilverGrams = 595.0
                    val ratio = (rawGrams / nisabSilverGrams).toFloat().coerceIn(0f, 1f)
                    val reachesNisab = rawGrams >= nisabSilverGrams
                    val valueRp = (rawGrams * silverPricePerGram).roundToLong()
                    val zakatRp = if (reachesNisab && metalHaulMet) (valueRp * 0.025).roundToLong() else 0L
                    val zakatGrams = if (reachesNisab && metalHaulMet) rawGrams * 0.025 else 0.0
                    val status = when {
                        reachesNisab && metalHaulMet -> ZakatStatus.OBLIGATORY
                        reachesNisab && !metalHaulMet -> ZakatStatus.WAITING_HAUL
                        else -> ZakatStatus.NOT_YET
                    }
                    ZakatCalculationResult(
                        status = status,
                        amountRp = zakatRp,
                        progressRatio = ratio,
                        headline = when (status) {
                            ZakatStatus.OBLIGATORY -> "${formatRupiah(zakatRp)} (${"%.2f".format(zakatGrams)} g perak)"
                            ZakatStatus.WAITING_HAUL -> "Menunggu Haul (1 Tahun)"
                            ZakatStatus.NOT_YET -> "Belum Mencapai Nisab"
                        },
                        detail = "Kepemilikan ${"%.1f".format(rawGrams)} gram perak dibanding nisab 595 gram perak.",
                        nisabLabel = "Nisab Perak: 595 gram (setara ${formatRupiah(595L * silverPricePerGram)}).",
                        breakdownRows = listOf(
                            "Berat Perak Dimiliki" to "${"%.1f".format(rawGrams)} gram",
                            "Harga Perak / Gram" to formatRupiah(silverPricePerGram),
                            "Total Nilai Perak" to formatRupiah(valueRp),
                            "Nisab Perak" to "595 gram",
                            "Status Haul 1 Tahun" to if (metalHaulMet) "Terpenuhi" else "Belum 1 Tahun",
                            "Zakat Perak (2,5%)" to "${formatRupiah(zakatRp)} (${"%.2f".format(zakatGrams)} g)",
                        ),
                    )
                } else {
                    val pureGoldGrams = rawGrams * goldPurity.factor
                    val nisabGoldGrams = 85.0
                    val ratio = (pureGoldGrams / nisabGoldGrams).toFloat().coerceIn(0f, 1f)
                    val reachesNisab = pureGoldGrams >= nisabGoldGrams
                    val valueRp = (pureGoldGrams * goldPricePerGram).roundToLong()
                    val zakatRp = if (reachesNisab && metalHaulMet) (valueRp * 0.025).roundToLong() else 0L
                    val zakatPureGrams = if (reachesNisab && metalHaulMet) pureGoldGrams * 0.025 else 0.0
                    val status = when {
                        reachesNisab && metalHaulMet -> ZakatStatus.OBLIGATORY
                        reachesNisab && !metalHaulMet -> ZakatStatus.WAITING_HAUL
                        else -> ZakatStatus.NOT_YET
                    }
                    ZakatCalculationResult(
                        status = status,
                        amountRp = zakatRp,
                        progressRatio = ratio,
                        headline = when (status) {
                            ZakatStatus.OBLIGATORY -> "${formatRupiah(zakatRp)} (${"%.2f".format(zakatPureGrams)} g emas)"
                            ZakatStatus.WAITING_HAUL -> "Menunggu Haul (1 Tahun)"
                            ZakatStatus.NOT_YET -> "Belum Mencapai Nisab"
                        },
                        detail = "Berat ${"%.1f".format(rawGrams)}g kadar ${goldPurity.label} setara ${"%.2f".format(pureGoldGrams)}g emas murni 24K (nisab 85g).",
                        nisabLabel = "Nisab Emas Murni: 85 gram 24K (${formatRupiah(nisabAnnualRp)}).",
                        breakdownRows = listOf(
                            "Berat Fisik Emas" to "${"%.1f".format(rawGrams)} gram (${goldPurity.label})",
                            "Setara Emas Murni 24K" to "${"%.2f".format(pureGoldGrams)} gram",
                            "Harga Emas 24K / Gram" to formatRupiah(goldPricePerGram),
                            "Total Nilai Emas" to formatRupiah(valueRp),
                            "Nisab Emas 24K" to "85 gram",
                            "Status Haul 1 Tahun" to if (metalHaulMet) "Terpenuhi" else "Belum 1 Tahun",
                            "Zakat Emas (2,5%)" to "${formatRupiah(zakatRp)} (${"%.2f".format(zakatPureGrams)} g)",
                        ),
                    )
                }
            }

            ZakatType.PERDAGANGAN -> {
                val inventory = tradeInventoryText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val profit = tradeProfitText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val receivable = tradeReceivableText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val debt = tradeDebtText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val netTradeAssets = (inventory + profit + receivable - debt).coerceAtLeast(0L)
                val ratio = if (nisabAnnualRp > 0L) (netTradeAssets.toFloat() / nisabAnnualRp.toFloat()).coerceIn(0f, 1f) else 0f
                val reachesNisab = netTradeAssets >= nisabAnnualRp
                val zakatRp = if (reachesNisab && tradeHaulMet) (netTradeAssets * 0.025).roundToLong() else 0L
                val status = when {
                    reachesNisab && tradeHaulMet -> ZakatStatus.OBLIGATORY
                    reachesNisab && !tradeHaulMet -> ZakatStatus.WAITING_HAUL
                    else -> ZakatStatus.NOT_YET
                }
                ZakatCalculationResult(
                    status = status,
                    amountRp = zakatRp,
                    progressRatio = ratio,
                    headline = when (status) {
                        ZakatStatus.OBLIGATORY -> "${formatRupiah(zakatRp)} / tahun"
                        ZakatStatus.WAITING_HAUL -> "Menunggu Haul (1 Tahun)"
                        ZakatStatus.NOT_YET -> "Belum Mencapai Nisab"
                    },
                    detail = when (status) {
                        ZakatStatus.OBLIGATORY -> "Aset usaha bersih ${formatRupiah(netTradeAssets)} telah mencapai nisab & haul 1 tahun (2,5% wajib ditunaikan)."
                        ZakatStatus.WAITING_HAUL -> "Aset usaha bersih ${formatRupiah(netTradeAssets)} mencapai nisab, zakat wajib ditunaikan setelah genap 1 tahun usaha."
                        ZakatStatus.NOT_YET -> "Aset usaha bersih ${formatRupiah(netTradeAssets)} masih di bawah nisab (${formatRupiah(nisabAnnualRp)})."
                    },
                    nisabLabel = "Rumus Niaga: (Stok/Modal Lancar + Laba + Piutang - Utang Jatuh Tempo) × 2,5%.",
                    breakdownRows = listOf(
                        "Modal Lancar & Stok Barang" to formatRupiah(inventory),
                        "Keuntungan Bersih Usaha" to formatRupiah(profit),
                        "Piutang Usaha Lancar" to formatRupiah(receivable),
                        "Utang Dagang Jatuh Tempo" to "- ${formatRupiah(debt)}",
                        "Aset Usaha Bersih" to formatRupiah(netTradeAssets),
                        "Nisab (85g Emas)" to formatRupiah(nisabAnnualRp),
                        "Status Haul 1 Tahun" to if (tradeHaulMet) "Terpenuhi" else "Belum 1 Tahun",
                        "Zakat Perdagangan (2,5%)" to formatRupiah(zakatRp),
                    ),
                )
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (onBack != null) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.nav_zakat),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Standar BAZNAS RI & Rincian Perhitungan",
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
                        modifier = Modifier.testTag("zakat_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        }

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
                                        listOf(EmeraldMidnight, EmeraldPrimary.copy(alpha = 0.85f))
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Acuan Nisab Emas 85 Gram",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = "Tahunan: ${formatRupiah(nisabAnnualRp)} • Bulanan: ${formatRupiah(nisabMonthlyRp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldLight,
                            )
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ZakatType.entries) { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type.label) },
                                modifier = Modifier.testTag("zakat_type_${type.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Input Form Card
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
                            Text(
                                text = "Hitung Zakat ${selectedType.label}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )

                            when (selectedType) {
                                ZakatType.FITRAH -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !fitrahUseLiter,
                                            onClick = { fitrahUseLiter = false },
                                            label = { Text("2,5 kg Beras") },
                                        )
                                        FilterChip(
                                            selected = fitrahUseLiter,
                                            onClick = { fitrahUseLiter = true },
                                            label = { Text("3,5 Liter Beras") },
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Jumlah Jiwa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = if (fitrahUseLiter) "3,5 liter per jiwa" else "2,5 kg per jiwa",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { fitrahPeople = (fitrahPeople - 1).coerceAtLeast(1) },
                                                modifier = Modifier.testTag("zakat_fitrah_minus"),
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Kurangi jiwa")
                                            }
                                            Text(
                                                text = "$fitrahPeople",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp),
                                            )
                                            IconButton(
                                                onClick = { fitrahPeople = (fitrahPeople + 1).coerceAtMost(30) },
                                                modifier = Modifier.testTag("zakat_fitrah_plus"),
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Tambah jiwa")
                                            }
                                        }
                                    }

                                    ZakatCurrencyField(
                                        label = if (fitrahUseLiter) "Harga Beras per Liter (Rp)" else "Harga Beras per Kg (Rp)",
                                        value = ricePriceText,
                                        onValueChange = { ricePriceText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_rice_price_input",
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("13000" to "13 rb", "15000" to "15 rb", "18000" to "18 rb").forEach { (v, lbl) ->
                                            FilterChip(
                                                selected = ricePriceText == v,
                                                onClick = { ricePriceText = v },
                                                label = { Text(lbl) },
                                            )
                                        }
                                    }
                                }

                                ZakatType.PENGHASILAN -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IncomeBasis.entries.forEach { basis ->
                                            FilterChip(
                                                selected = incomeBasis == basis,
                                                onClick = { incomeBasis = basis },
                                                label = { Text(basis.label) },
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !incomeAnnualMode,
                                            onClick = { incomeAnnualMode = false },
                                            label = { Text("Per Bulan") },
                                        )
                                        FilterChip(
                                            selected = incomeAnnualMode,
                                            onClick = { incomeAnnualMode = true },
                                            label = { Text("Per Tahun") },
                                        )
                                    }
                                    ZakatCurrencyField(
                                        label = if (incomeAnnualMode) "Penghasilan Utama Setahun (Rp)" else "Gaji / Penghasilan per Bulan (Rp)",
                                        value = monthlySalaryText,
                                        onValueChange = { monthlySalaryText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_salary_input",
                                    )
                                    ZakatCurrencyField(
                                        label = if (incomeAnnualMode) "Bonus / THR / Tambahan Setahun (Rp)" else "Bonus / Tambahan per Bulan (Rp)",
                                        value = monthlyBonusText,
                                        onValueChange = { monthlyBonusText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_bonus_input",
                                    )
                                    if (incomeBasis == IncomeBasis.NETO) {
                                        ZakatCurrencyField(
                                            label = if (incomeAnnualMode) "Kebutuhan Pokok & Cicilan Setahun (Rp)" else "Kebutuhan Pokok & Cicilan per Bulan (Rp)",
                                            value = monthlyDebtText,
                                            onValueChange = { monthlyDebtText = it.filter { c -> c.isDigit() } },
                                            testTag = "zakat_monthly_debt_input",
                                        )
                                    }
                                    ZakatCurrencyField(
                                        label = "Harga Emas 24K per Gram (Rp)",
                                        value = goldPriceText,
                                        onValueChange = { goldPriceText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_gold_price_input",
                                    )
                                }

                                ZakatType.MAAL -> {
                                    ZakatCurrencyField(
                                        label = "Tabungan, Deposito & Saldo Kas (Rp)",
                                        value = savingsText,
                                        onValueChange = { savingsText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_savings_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Investasi, Saham & Surat Berharga (Rp)",
                                        value = investmentText,
                                        onValueChange = { investmentText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_investment_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Piutang Lancar / Aset Simpanan Lain (Rp)",
                                        value = receivableText,
                                        onValueChange = { receivableText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_maal_receivable_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Utang Jatuh Tempo Saat Ini (Rp)",
                                        value = shortTermDebtText,
                                        onValueChange = { shortTermDebtText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_maal_debt_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Harga Emas 24K per Gram (Rp)",
                                        value = goldPriceText,
                                        onValueChange = { goldPriceText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_maal_gold_price_input",
                                    )
                                    HaulToggleRow(
                                        checked = maalHaulMet,
                                        onCheckedChange = { maalHaulMet = it },
                                        testTag = "zakat_maal_haul_switch",
                                    )
                                }

                                ZakatType.EMAS_PERAK -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !isSilverMode,
                                            onClick = { isSilverMode = false },
                                            label = { Text("Emas (Nisab 85g)") },
                                        )
                                        FilterChip(
                                            selected = isSilverMode,
                                            onClick = { isSilverMode = true },
                                            label = { Text("Perak (Nisab 595g)") },
                                        )
                                    }
                                    if (!isSilverMode) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(GoldPurity.entries) { purity ->
                                                FilterChip(
                                                    selected = goldPurity == purity,
                                                    onClick = { goldPurity = purity },
                                                    label = { Text(purity.label) },
                                                )
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = metalGramsText,
                                        onValueChange = { metalGramsText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                                        label = {
                                            Text(
                                                if (isSilverMode) "Berat Perak yang Dimiliki (gram)"
                                                else "Berat Emas yang Dimiliki (gram)"
                                            )
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("zakat_gold_grams_input"),
                                    )
                                    ZakatCurrencyField(
                                        label = if (isSilverMode) "Harga Perak per Gram (Rp)" else "Harga Emas 24K per Gram (Rp)",
                                        value = if (isSilverMode) silverPriceText else goldPriceText,
                                        onValueChange = { cleaned ->
                                            val digits = cleaned.filter { c -> c.isDigit() }
                                            if (isSilverMode) silverPriceText = digits else goldPriceText = digits
                                        },
                                        testTag = "zakat_emas_price_input",
                                    )
                                    HaulToggleRow(
                                        checked = metalHaulMet,
                                        onCheckedChange = { metalHaulMet = it },
                                        testTag = "zakat_metal_haul_switch",
                                    )
                                }

                                ZakatType.PERDAGANGAN -> {
                                    ZakatCurrencyField(
                                        label = "Nilai Stok Barang / Modal Lancar (Rp)",
                                        value = tradeInventoryText,
                                        onValueChange = { tradeInventoryText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_trade_inventory_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Keuntungan Bersih Usaha (Rp)",
                                        value = tradeProfitText,
                                        onValueChange = { tradeProfitText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_trade_profit_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Piutang Usaha Lancar (Rp)",
                                        value = tradeReceivableText,
                                        onValueChange = { tradeReceivableText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_trade_receivable_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Utang Dagang Jatuh Tempo (Rp)",
                                        value = tradeDebtText,
                                        onValueChange = { tradeDebtText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_trade_debt_input",
                                    )
                                    ZakatCurrencyField(
                                        label = "Harga Emas 24K per Gram (Rp)",
                                        value = goldPriceText,
                                        onValueChange = { goldPriceText = it.filter { c -> c.isDigit() } },
                                        testTag = "zakat_trade_gold_price_input",
                                    )
                                    HaulToggleRow(
                                        checked = tradeHaulMet,
                                        onCheckedChange = { tradeHaulMet = it },
                                        testTag = "zakat_trade_haul_switch",
                                    )
                                }
                            }
                        }
                    }
                }

                // Calculation Result Card with Itemized Breakdown & Save
                item {
                    val isObligatory = resultSummary.status == ZakatStatus.OBLIGATORY
                    val isWaitingHaul = resultSummary.status == ZakatStatus.WAITING_HAUL
                    val accentColor = when (resultSummary.status) {
                        ZakatStatus.OBLIGATORY -> EmeraldPrimary
                        ZakatStatus.WAITING_HAUL -> GoldAccent
                        ZakatStatus.NOT_YET -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = when (resultSummary.status) {
                            ZakatStatus.OBLIGATORY -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                            ZakatStatus.WAITING_HAUL -> GoldAccent.copy(alpha = 0.14f)
                            ZakatStatus.NOT_YET -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(1.5.dp, accentColor.copy(alpha = if (isObligatory || isWaitingHaul) 0.9f else 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isObligatory) Icons.Default.CheckCircle else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = accentColor,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Hasil Perhitungan Zakat ${selectedType.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accentColor.copy(alpha = 0.18f),
                                ) {
                                    Text(
                                        text = when (resultSummary.status) {
                                            ZakatStatus.OBLIGATORY -> "Wajib Zakat"
                                            ZakatStatus.WAITING_HAUL -> "Tunggu Haul"
                                            ZakatStatus.NOT_YET -> "Belum Nisab"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Text(
                                text = resultSummary.headline,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isObligatory) EmeraldMidnight else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )

                            if (selectedType != ZakatType.FITRAH) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LinearProgressIndicator(
                                        progress = { resultSummary.progressRatio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = accentColor,
                                        trackColor = MaterialTheme.colorScheme.surface,
                                    )
                                    Text(
                                        text = "Pencapaian Nisab: ${(resultSummary.progressRatio * 100f).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            // Itemized Breakdown Surface
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Rincian Perhitungan",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary,
                                    )
                                    resultSummary.breakdownRows.forEachIndexed { idx, (label, value) ->
                                        val isLast = idx == resultSummary.breakdownRows.lastIndex
                                        if (isLast) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = label,
                                                style = if (isLast) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isLast) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = value,
                                                style = if (isLast) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isLast) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isLast) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = resultSummary.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (onSaveRecord != null) {
                                    Button(
                                        onClick = {
                                            val todayLabel = LocalDate.now()
                                                .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID")))
                                            onSaveRecord(
                                                ZakatSavedRecord(
                                                    id = UUID.randomUUID().toString(),
                                                    typeLabel = selectedType.label,
                                                    headline = resultSummary.headline,
                                                    amountRp = resultSummary.amountRp,
                                                    detail = resultSummary.detail,
                                                    dateLabel = todayLabel,
                                                )
                                            )
                                            onShowMessage("Hasil perhitungan zakat disimpan")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("save_zakat_result_button"),
                                    ) {
                                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Simpan Hasil")
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val breakdownText = resultSummary.breakdownRows.joinToString("\n") { "• ${it.first}: ${it.second}" }
                                        val text = "Hasil Perhitungan Zakat ${selectedType.label} (Adzani):\n${resultSummary.headline}\n\nRincian:\n$breakdownText"
                                        clipboard.setText(AnnotatedString(text))
                                        onShowMessage("Rincian zakat disalin ke papan klip")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_zakat_result_button"),
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Salin Rincian")
                                }
                            }
                        }
                    }
                }

                // Saved Zakat History Section
                if (savedRecords.isNotEmpty()) {
                    item {
                        val totalRecorded = savedRecords.sumOf { it.amountRp }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.History, contentDescription = null, tint = GoldAccent)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Riwayat Hasil Perhitungan",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = "Total tercatat: ${formatRupiah(totalRecorded)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Text(
                                            text = "${savedRecords.size} catatan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                savedRecords.forEach { rec ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Zakat ${rec.typeLabel} • ${rec.dateLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = rec.headline,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldPrimary,
                                                )
                                                Text(
                                                    text = rec.detail,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    clipboard.setText(
                                                        AnnotatedString("Zakat ${rec.typeLabel} (${rec.dateLabel}): ${rec.headline}\n${rec.detail}")
                                                    )
                                                    onShowMessage("Catatan zakat disalin")
                                                },
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = "Salin catatan zakat",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            if (onDeleteRecord != null) {
                                                IconButton(
                                                    onClick = { onDeleteRecord(rec.id) },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Hapus catatan zakat",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Niat Zakat Card
                item {
                    val isFitrah = selectedType == ZakatType.FITRAH
                    val niatArabic = if (isFitrah) {
                        "نَوَيْتُ أَنْ أُخْرِجَ زَكَاةَ الْفِطْرِ عَنْ نَفْسِيْ فَرْضًا لِلّٰهِ تَعَالَى"
                    } else {
                        "نَوَيْتُ أَنْ أُخْرِجَ زَكَاةَ مَالِيْ فَرْضًا لِلّٰهِ تَعَالَى"
                    }
                    val niatLatin = if (isFitrah) {
                        "Nawaitu an ukhrija zakātal-fiṭri 'an nafsī farḍan lillāhi ta'ālā."
                    } else {
                        "Nawaitu an ukhrija zakāta mālī farḍan lillāhi ta'ālā."
                    }
                    val niatMeaning = if (isFitrah) {
                        "Aku niat mengeluarkan zakat fitrah untuk diriku sendiri fardhu karena Allah Ta'ala."
                    } else {
                        "Aku niat mengeluarkan zakat hartaku fardhu karena Allah Ta'ala."
                    }

                    val niatTrackId = if (isFitrah) "zakat_niat_fitrah" else "zakat_niat_maal"
                    val isAudioActive = audioState.currentTrackId == niatTrackId
                    val isAudioPlaying = isAudioActive && audioState.isPlaying

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isAudioActive) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isAudioActive) 1.5.dp else 1.dp,
                            color = if (isAudioActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        ),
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
                                    text = if (isFitrah) "Bacaan Niat Zakat Fitrah" else "Bacaan Niat Zakat Maal / Penghasilan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                IbadahAudioIconButton(
                                    isActive = isAudioActive,
                                    isPlaying = isAudioPlaying,
                                    isPreparing = isAudioActive && audioState.isPreparing,
                                    contentDescription = "Putar audio niat zakat",
                                    onClick = {
                                        audioManager.toggleSingle(
                                            context,
                                            IbadahAudioTrack(
                                                id = niatTrackId,
                                                title = if (isFitrah) "Niat Zakat Fitrah" else "Niat Zakat Maal",
                                                rawResId = if (isFitrah) R.raw.zakat_niat_fitrah else R.raw.zakat_niat_maal,
                                                ttsArabicText = niatArabic,
                                                ttsIndonesianText = niatMeaning,
                                            ),
                                            onUnavailable = { onShowMessage("Audio niat tidak dapat diputar saat ini") },
                                        )
                                    },
                                    testTag = "play_zakat_niat_button",
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString("$niatArabic\n$niatLatin\n\"$niatMeaning\""))
                                        onShowMessage("Bacaan niat zakat disalin")
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy),
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = niatArabic,
                                fontFamily = AmiriArabic,
                                fontSize = 23.sp,
                                lineHeight = 36.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = niatLatin,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "\"$niatMeaning\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Bacaan Niat Zakat",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}

private enum class ZakatStatus {
    OBLIGATORY,
    WAITING_HAUL,
    NOT_YET,
}

private data class ZakatCalculationResult(
    val status: ZakatStatus,
    val amountRp: Long,
    val progressRatio: Float,
    val headline: String,
    val detail: String,
    val nisabLabel: String,
    val breakdownRows: List<Pair<String, String>>,
)

@Composable
private fun HaulToggleRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Kepemilikan Sudah 1 Haul (1 Tahun Hijriah)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Syarat wajib zakat harta, emas/perak & perdagangan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
private fun ZakatCurrencyField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        prefix = { Text("Rp ") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

private fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(amount)}"
}
