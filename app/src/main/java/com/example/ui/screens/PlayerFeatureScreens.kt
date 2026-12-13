package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementItem
import com.example.data.ArisanScheduleItem
import com.example.data.DepositRecord
import com.example.data.SavingsBalance
import com.example.data.SubmittedCode
import com.example.data.UserProfile
import com.example.data.depositStatusLabel
import com.example.data.formatRupiah
import com.example.data.formatTimestamp
import com.example.data.todayDateString
import com.example.ui.components.DigitalDigitBoxes
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NeonCard
import com.example.ui.components.NumericKeypad
import com.example.ui.components.StatusBadge
import com.example.ui.components.statusColorForDeposit
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OnElectricCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultSurfaceHigh
import com.example.util.ImageProofCompressor
import kotlin.random.Random
import kotlinx.coroutines.launch

@Composable
fun PlayerDepositScreen(
    profile: UserProfile,
    deposits: List<DepositRecord>,
    isBusy: Boolean,
    onSubmitDeposit: (amount: Long, paymentTarget: String, referenceNumber: String, paymentDate: String, proofBase64: String?, onSuccess: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var amountText by rememberSaveable { mutableStateOf("") }
    var paymentTarget by rememberSaveable { mutableStateOf("DANA Admin Komunitas (0812-XXXX-XXXX)") }
    var referenceNumber by rememberSaveable { mutableStateOf("") }
    var paymentDate by rememberSaveable { mutableStateOf(todayDateString()) }
    var proofBase64 by remember { mutableStateOf<String?>(null) }
    var isCompressing by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val proofBitmap = remember(proofBase64) {
        proofBase64?.let { ImageProofCompressor.decodeBase64ToImageBitmap(it) }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                isCompressing = true
                localError = null
                scope.launch {
                    val res = ImageProofCompressor.compressUriToBase64(context, uri)
                    isCompressing = false
                    res.onSuccess { encoded ->
                        proofBase64 = encoded
                    }.onFailure { err ->
                        localError = err.localizedMessage ?: "Gagal memproses foto bukti transfer"
                    }
                }
            }
        }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeonCard(glowAccent = ElectricCyan, secondaryGlow = NeonPurple) {
                StatusBadge(label = "SETORAN TABUNGAN ANGGOTA", color = ElectricCyan)
                Spacer(Modifier.height(8.dp))
                Text("Kirim Setoran Dana", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Setoran dicatat sebagai tabungan anggota, bukan taruhan. Anda baru dapat membuka akses RANDOM 6 setelah setoran diverifikasi oleh Admin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        item {
            NeonCard(glowAccent = NeonPurple) {
                Text("Tujuan Pembayaran Komunitas", style = MaterialTheme.typography.titleMedium, color = NeonPurple)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "DANA / GoPay / Transfer Pengelola RANDOM 6\nPastikan mencantumkan kode anggota ${profile.memberCode} pada berita transfer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }

        item {
            NeonCard {
                Text("Formulir Bukti Setoran", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Nominal Setoran (Rp)") },
                    leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = paymentTarget,
                    onValueChange = { paymentTarget = it },
                    label = { Text("Tujuan Pembayaran") },
                    leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_target_input")
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = referenceNumber,
                    onValueChange = { referenceNumber = it },
                    label = { Text("Nomor Referensi Transaksi") },
                    leadingIcon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_ref_input")
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = paymentDate,
                    onValueChange = { paymentDate = it },
                    label = { Text("Tanggal Pembayaran") },
                    leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_date_input")
                )
                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(1.dp, ElectricCyan),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("deposit_pick_proof_button")
                ) {
                    if (isCompressing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ElectricCyan, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Memproses Gambar...", color = ElectricCyan)
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = ElectricCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (proofBase64 != null) "Ganti Bukti Transfer" else "Upload Bukti Transfer (Galeri)",
                            color = ElectricCyan
                        )
                    }
                }

                if (proofBitmap != null) {
                    Spacer(Modifier.height(10.dp))
                    Image(
                        bitmap = proofBitmap,
                        contentDescription = "Pratinjau bukti transfer",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                if (!localError.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(localError ?: "", color = CyberRed, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        val amount = amountText.toLongOrNull() ?: 0L
                        when {
                            amount < 1000L -> localError = "Nominal setoran minimal Rp 1.000"
                            paymentTarget.trim().length < 3 -> localError = "Tujuan pembayaran wajib diisi"
                            referenceNumber.trim().length < 3 -> localError = "Nomor referensi transaksi wajib diisi"
                            paymentDate.trim().length < 4 -> localError = "Tanggal pembayaran wajib diisi"
                            proofBase64.isNullOrBlank() -> localError = "Silakan upload foto bukti transfer"
                            else -> {
                                localError = null
                                onSubmitDeposit(amount, paymentTarget, referenceNumber, paymentDate, proofBase64) {
                                    amountText = ""
                                    referenceNumber = ""
                                    proofBase64 = null
                                }
                            }
                        }
                    },
                    enabled = !isBusy && !isCompressing,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("deposit_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnElectricCyan)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = OnElectricCyan, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Kirim Setoran untuk Verifikasi", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Daftar Status Setoran Anda", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        if (deposits.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.Payments,
                    title = "Belum Ada Setoran",
                    subtitle = "Kirim setoran pertama Anda di atas untuk diverifikasi Admin."
                )
            }
        } else {
            items(deposits, key = { it.id }) { dep ->
                NeonCard(glowAccent = statusColorForDeposit(dep.status)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatRupiah(dep.amount),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = TextPrimary
                        )
                        StatusBadge(label = depositStatusLabel(dep.status), color = statusColorForDeposit(dep.status))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Ref: ${dep.referenceNumber} • ${dep.paymentDate}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text("Tujuan: ${dep.paymentTarget}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    if (!dep.adminNote.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Catatan Admin: ${dep.adminNote}", style = MaterialTheme.typography.bodyMedium, color = ElectricCyan)
                    }
                    if (dep.status == "confirmed") {
                        Spacer(Modifier.height(6.dp))
                        StatusBadge(
                            label = if (dep.codeUsed) "Kuota RANDOM 6 sudah dipakai" else "Siap kirim 1 kode RANDOM 6",
                            color = if (dep.codeUsed) TextMuted else CyberGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerRandom6Screen(
    profile: UserProfile,
    savings: SavingsBalance?,
    deposits: List<DepositRecord>,
    submittedCodes: List<SubmittedCode>,
    isBusy: Boolean,
    onSubmitSixDigitCode: (confirmedDeposit: DepositRecord, digits: List<Int>, onSuccess: (String) -> Unit) -> Unit,
    onNavigateSetoran: () -> Unit
) {
    val availableConfirmedDeposit = remember(deposits) {
        deposits.firstOrNull { it.status == "confirmed" && !it.codeUsed }
    }

    val digitsState = remember { mutableStateListOf<Int?>(null, null, null, null, null, null) }
    var activeIndex by rememberSaveable { mutableIntStateOf(0) }
    var localError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeonCard(glowAccent = NeonPurple, secondaryGlow = ElectricCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(label = "PENGIRIMAN KODE 6 DIGIT", color = NeonPurple)
                    StatusBadge(
                        label = "Kuota: ${savings?.availableCodeSlots ?: 0}",
                        color = if (availableConfirmedDeposit != null) CyberGreen else CyberGold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("RANDOM 6", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Pilih enam digit angka (0–9) sebagai identitas partisipasi hiburan Anda. Bukan taruhan dan bukan penentu hadiah uang.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        if (availableConfirmedDeposit == null) {
            item {
                NeonCard(glowAccent = CyberGold, secondaryGlow = CyberRed) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = CyberGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Akses Pengiriman Kode Terkunci", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Anda membutuhkan minimal 1 setoran tabungan yang berstatus Berhasil Dikonfirmasi oleh Admin untuk mengirim kombinasi 6 digit.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onNavigateSetoran,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("random6_goto_deposit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnElectricCyan)
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Kirim / Cek Status Setoran", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            item {
                NeonCard(glowAccent = ElectricCyan, secondaryGlow = NeonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Setoran Aktif Terverifikasi", style = MaterialTheme.typography.labelSmall, color = CyberGreen)
                            Text(
                                text = "${formatRupiah(availableConfirmedDeposit.amount)} (Ref: ${availableConfirmedDeposit.referenceNumber})",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                for (i in 0 until 6) digitsState[i] = Random.nextInt(10)
                                activeIndex = 5
                                localError = null
                            },
                            border = BorderStroke(1.dp, NeonPurple),
                            modifier = Modifier.testTag("random6_autofill_button")
                        ) {
                            Icon(Icons.Default.Casino, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Acak", color = NeonPurple)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    DigitalDigitBoxes(
                        digits = digitsState.toList(),
                        activeIndex = activeIndex,
                        accentColor = ElectricCyan,
                        secondaryAccent = NeonPurple,
                        onBoxClick = { idx -> activeIndex = idx }
                    )
                    Spacer(Modifier.height(14.dp))
                    NumericKeypad(
                        onDigit = { digit ->
                            digitsState[activeIndex] = digit
                            if (activeIndex < 5) activeIndex += 1
                            localError = null
                        },
                        onBackspace = {
                            if (digitsState[activeIndex] != null) {
                                digitsState[activeIndex] = null
                            } else if (activeIndex > 0) {
                                activeIndex -= 1
                                digitsState[activeIndex] = null
                            }
                        },
                        onClear = {
                            for (i in 0 until 6) digitsState[i] = null
                            activeIndex = 0
                        },
                        enabled = !isBusy
                    )

                    if (!localError.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(localError ?: "", color = CyberRed, style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val resolved = digitsState.mapNotNull { it }
                            if (resolved.size != 6) {
                                localError = "Lengkapi semua 6 kotak digit angka (0–9)"
                            } else {
                                localError = null
                                onSubmitSixDigitCode(availableConfirmedDeposit, resolved) {
                                    for (i in 0 until 6) digitsState[i] = null
                                    activeIndex = 0
                                }
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("random6_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnElectricCyan)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = OnElectricCyan, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("KIRIM KODE 6 DIGIT", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("Riwayat Kode Terkirim Anda (${submittedCodes.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        if (submittedCodes.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.Dialpad,
                    title = "Belum Ada Kombinasi Dikirim",
                    subtitle = "Kode 6 digit yang Anda kirim beserta tanggal dan jam pengiriman akan tersimpan di sini."
                )
            }
        } else {
            items(submittedCodes, key = { it.id }) { item ->
                NeonCard(glowAccent = NeonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("KODE #${item.codeDisplay}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                        Text(formatTimestamp(item.submittedAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(10.dp))
                    DigitalDigitBoxes(
                        digits = item.digits.map { it.toInt() },
                        accentColor = NeonPurple,
                        secondaryAccent = ElectricCyan
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerAnnouncementsScreen(
    announcements: List<AnnouncementItem>,
    schedule: List<ArisanScheduleItem>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeonCard(glowAccent = ElectricCyan, secondaryGlow = NeonPurple) {
                StatusBadge(label = "PAPAN PENGUMUMAN RESMI", color = ElectricCyan)
                Spacer(Modifier.height(8.dp))
                Text("Pengumuman Giliran Arisan", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Penerima ditentukan berdasarkan aturan jadwal arisan yang transparan dan disepakati anggota.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        if (announcements.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.Campaign,
                    title = "Belum Ada Pengumuman Publik",
                    subtitle = "Pengumuman pencairan arisan resmi dari Admin akan tampil di halaman ini."
                )
            }
        } else {
            items(announcements, key = { it.id }) { ann ->
                val badgeColor = when (ann.payoutStatus) {
                    "Sudah Cair" -> CyberGreen
                    "Diproses" -> CyberGold
                    else -> ElectricCyan
                }
                NeonCard(
                    glowAccent = if (ann.hasCorrection) CyberGold else NeonPurple,
                    secondaryGlow = ElectricCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(label = ann.payoutStatus, color = badgeColor)
                            if (ann.hasCorrection) {
                                StatusBadge(label = "DIKOREKSI (${ann.correctionCount}x)", color = CyberGold)
                            }
                        }
                        Text(ann.announcementDate, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(ann.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(VaultSurfaceHigh)
                            .padding(14.dp)
                    ) {
                        Column {
                            Text("PENERIMA GILIRAN ARISAN", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = ann.recipientName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Kode Anggota: ${ann.memberCode}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonPurple
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = formatRupiah(ann.payoutAmount),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = CyberGreen
                            )
                        }
                    }

                    if (ann.notes.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(ann.notes, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }

                    if (ann.hasCorrection && ann.revisions.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Riwayat Koreksi Transparan:",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberGold
                        )
                        ann.revisions.forEach { rev ->
                            Text(
                                text = "• $rev",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        if (schedule.isNotEmpty()) {
            item {
                Text("Transparansi Urutan Giliran Arisan", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            items(schedule, key = { it.id }) { item ->
                NeonCard(glowAccent = if (item.hasReceived) CyberGreen else ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = null,
                                tint = if (item.hasReceived) CyberGreen else ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "#${item.turnOrder} • ${item.playerName} (${item.memberCode})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Periode ${item.periodNumber} • ${item.scheduledDate} • ${formatRupiah(item.payoutAmount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        StatusBadge(
                            label = if (item.hasReceived) "Sudah Terima" else "Menunggu",
                            color = if (item.hasReceived) CyberGreen else CyberGold
                        )
                    }
                }
            }
        }
    }
}
