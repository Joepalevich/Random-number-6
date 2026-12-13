package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementItem
import com.example.data.AppConstants
import com.example.data.ArisanScheduleItem
import com.example.data.AuditLogEntry
import com.example.data.EwalletAccount
import com.example.data.MemberSummary
import com.example.data.RandomHistoryEntry
import com.example.data.SavingsBalance
import com.example.data.SubmittedCode
import com.example.data.WithdrawalRecord
import com.example.data.formatRupiah
import com.example.data.formatTimestamp
import com.example.data.todayDateString
import com.example.ui.components.DigitalDigitBoxes
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NeonCard
import com.example.ui.components.StatTile
import com.example.ui.components.StatusBadge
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
import com.example.ui.theme.VaultSurfaceElevated

@Composable
fun AdminSubmittedCodesScreen(submittedCodes: List<SubmittedCode>) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(submittedCodes, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) submittedCodes
        else submittedCodes.filter {
            it.playerName.lowercase().contains(q) ||
                it.memberCode.lowercase().contains(q) ||
                it.codeDisplay.contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cari nama, kode anggota, atau kombinasi 6 digit") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyVaultState(
                        icon = Icons.Default.Dialpad,
                        title = "Belum Ada Data Angka",
                        subtitle = "Kombinasi 6 digit yang dikirim Player akan tercatat di sini."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    NeonCard(glowAccent = ElectricCyan, secondaryGlow = NeonPurple) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${item.playerName} (${item.memberCode})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(formatTimestamp(item.submittedAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.height(10.dp))
                        DigitalDigitBoxes(
                            digits = item.digits.map { it.toInt() },
                            accentColor = ElectricCyan,
                            secondaryAccent = NeonPurple
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRandomMachineScreen(
    rollingDigits: List<Int>,
    isRolling: Boolean,
    history: List<RandomHistoryEntry>,
    onStartRandom: (note: String) -> Unit
) {
    var note by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeonCard(glowAccent = NeonPurple, secondaryGlow = ElectricCyan) {
                StatusBadge(label = "HIBURAN • SECURE RANDOM 0–9", color = NeonPurple)
                Spacer(Modifier.height(8.dp))
                Text("MESIN RANDOM", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Menghasilkan enam angka acak (0–9, angka dapat berulang) menggunakan SecureRandom tanpa manipulasi. Hasil hanya untuk hiburan dan tidak otomatis menentukan penerima arisan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(14.dp))
                DigitalDigitBoxes(
                    digits = rollingDigits,
                    activeIndex = if (isRolling) 2 else -1,
                    accentColor = NeonPurple,
                    secondaryAccent = ElectricCyan,
                    isAnimating = isRolling
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan Sesi (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("random_machine_note_input")
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onStartRandom(note) },
                    enabled = !isRolling,
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("mulai_random_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = TextPrimary)
                ) {
                    Icon(if (isRolling) Icons.Default.Casino else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isRolling) "MENGACAK ANGKA..." else "MULAI RANDOM",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Text("Riwayat Pengacakan (${history.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        if (history.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.Casino,
                    title = "Belum Ada Riwayat Pengacakan",
                    subtitle = "Tekan MULAI RANDOM untuk menghasilkan dan mencatat 6 angka acak."
                )
            }
        } else {
            items(history, key = { it.id }) { entry ->
                NeonCard(glowAccent = ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(entry.generatedByName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(formatTimestamp(entry.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Text(entry.note, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    DigitalDigitBoxes(
                        digits = entry.digits.map { it.toInt() },
                        accentColor = ElectricCyan,
                        secondaryAccent = NeonPurple
                    )
                }
            }
        }
    }
}

@Composable
fun AdminSavingsScreen(
    balances: List<SavingsBalance>,
    members: List<MemberSummary>
) {
    val memberMap = remember(members) { members.associateBy { it.userId } }
    val totalSavings = balances.sumOf { it.totalSavings }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StatTile(
                title = "Total Saldo Tabungan Komunitas",
                value = formatRupiah(totalSavings),
                subtitle = "${balances.size} buku tabungan anggota",
                icon = Icons.Default.Savings,
                accent = CyberGreen
            )
        }

        items(balances, key = { it.userId }) { bal ->
            val member = memberMap[bal.userId]
            NeonCard(glowAccent = CyberGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(member?.displayName ?: bal.memberCode, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "${bal.memberCode} • ${bal.confirmedDepositCount} setoran sah • Kuota RANDOM 6: ${bal.availableCodeSlots}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = formatRupiah(bal.totalSavings),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = CyberGreen
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminArisanScreen(
    members: List<MemberSummary>,
    ewallets: List<EwalletAccount>,
    schedule: List<ArisanScheduleItem>,
    isBusy: Boolean,
    onSaveSchedule: (existingId: String?, member: MemberSummary, period: Long, turn: Long, date: String, amount: Long, onDone: () -> Unit) -> Unit,
    onDeleteSchedule: (ArisanScheduleItem) -> Unit,
    onDisburse: (schedule: ArisanScheduleItem, ewalletSummary: String, note: String, onDone: () -> Unit) -> Unit
) {
    var showFormDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ArisanScheduleItem?>(null) }
    var disbursingItem by remember { mutableStateOf<ArisanScheduleItem?>(null) }
    var disburseNote by remember { mutableStateOf("") }

    val walletMap = remember(ewallets) { ewallets.associateBy { it.userId } }
    val receivedCount = schedule.count { it.hasReceived }
    val waitingCount = schedule.count { !it.hasReceived }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Sudah Menerima", "$receivedCount", "Pencairan selesai", Icons.Default.Payments, CyberGreen, Modifier.weight(1f))
                StatTile("Belum Menerima", "$waitingCount", "Dalam antrean jadwal", Icons.Default.EventNote, CyberGold, Modifier.weight(1f))
            }
        }

        item {
            Button(
                onClick = {
                    editingItem = null
                    showFormDialog = true
                },
                enabled = members.isNotEmpty() && !isBusy,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_schedule_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnElectricCyan)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tambah / Atur Jadwal Giliran Arisan", fontWeight = FontWeight.Bold)
            }
        }

        if (schedule.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.EventNote,
                    title = "Jadwal Arisan Kosong",
                    subtitle = "Atur urutan giliran penerima arisan untuk menjaga transparansi komunitas."
                )
            }
        } else {
            items(schedule, key = { it.id }) { item ->
                NeonCard(glowAccent = if (item.hasReceived) CyberGreen else NeonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Periode #${item.periodNumber} • Urutan ${item.turnOrder}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            Text("${item.playerName} (${item.memberCode})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${item.scheduledDate} • ${formatRupiah(item.payoutAmount)}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        StatusBadge(
                            label = if (item.hasReceived) "Sudah Cair" else "Menunggu",
                            color = if (item.hasReceived) CyberGreen else CyberGold
                        )
                    }
                    if (!item.hasReceived) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = {
                                    editingItem = item
                                    showFormDialog = true
                                },
                                border = BorderStroke(1.dp, ElectricCyan)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ubah", color = ElectricCyan)
                            }
                            Button(
                                onClick = {
                                    disbursingItem = item
                                    disburseNote = "Pencairan arisan Periode #${item.periodNumber}"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = OnElectricCyan),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Catat Pencairan")
                            }
                            IconButton(onClick = { onDeleteSchedule(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus jadwal", tint = CyberRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog && members.isNotEmpty()) {
        var selectedMember by remember(editingItem) {
            mutableStateOf(members.firstOrNull { it.userId == editingItem?.userId } ?: members.first())
        }
        var periodText by remember(editingItem) { mutableStateOf((editingItem?.periodNumber ?: 1L).toString()) }
        var turnText by remember(editingItem) { mutableStateOf((editingItem?.turnOrder ?: (schedule.size + 1).toLong()).toString()) }
        var dateText by remember(editingItem) { mutableStateOf(editingItem?.scheduledDate ?: todayDateString()) }
        var amountText by remember(editingItem) { mutableStateOf((editingItem?.payoutAmount ?: 500000L).toString()) }

        AlertDialog(
            onDismissRequest = { showFormDialog = false },
            title = { Text(if (editingItem == null) "Tambah Jadwal Arisan" else "Ubah Jadwal Arisan") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pilih Anggota Penerima:", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        members.forEach { m ->
                            FilterChip(
                                selected = selectedMember.userId == m.userId,
                                onClick = { selectedMember = m },
                                label = { Text("${m.displayName} (${m.memberCode})") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = periodText,
                        onValueChange = { periodText = it.filter { c -> c.isDigit() } },
                        label = { Text("Periode Arisan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = turnText,
                        onValueChange = { turnText = it.filter { c -> c.isDigit() } },
                        label = { Text("Nomor Urutan Giliran") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("Tanggal Jadwal") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal Pencairan (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSchedule(
                            editingItem?.id,
                            selectedMember,
                            periodText.toLongOrNull() ?: 1L,
                            turnText.toLongOrNull() ?: 1L,
                            dateText,
                            amountText.toLongOrNull() ?: 0L
                        ) { showFormDialog = false }
                    },
                    enabled = !isBusy
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showFormDialog = false }) { Text("Batal") }
            }
        )
    }

    disbursingItem?.let { item ->
        val wallet = walletMap[item.userId]
        val walletSummary = wallet?.let { "${it.ewalletType} ${it.ewalletNumber} (${it.accountHolderName})" } ?: "E-Wallet Terdaftar"
        AlertDialog(
            onDismissRequest = { disbursingItem = null },
            title = { Text("Catat Pencairan Arisan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Penerima: ${item.playerName} (${item.memberCode})")
                    Text("Nominal: ${formatRupiah(item.payoutAmount)}", color = CyberGreen, fontWeight = FontWeight.Bold)
                    Text("Tujuan: $walletSummary")
                    OutlinedTextField(
                        value = disburseNote,
                        onValueChange = { disburseNote = it },
                        label = { Text("Catatan Pencairan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDisburse(item, walletSummary, disburseNote) { disbursingItem = null }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = OnElectricCyan)
                ) { Text("Selesaikan Pencairan") }
            },
            dismissButton = {
                TextButton(onClick = { disbursingItem = null }) { Text("Batal") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAnnouncementsScreen(
    members: List<MemberSummary>,
    announcements: List<AnnouncementItem>,
    isBusy: Boolean,
    onSaveAnnouncement: (
        existing: AnnouncementItem?,
        title: String,
        recipient: MemberSummary,
        payoutAmount: Long,
        date: String,
        payoutStatus: String,
        notes: String,
        publishNow: Boolean,
        correctionReason: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<AnnouncementItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = {
                    editingAnnouncement = null
                    showDialog = true
                },
                enabled = members.isNotEmpty() && !isBusy,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_new_announcement_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnElectricCyan)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Buat Pengumuman Arisan Baru", fontWeight = FontWeight.Bold)
            }
        }

        if (announcements.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.Campaign,
                    title = "Belum Ada Pengumuman",
                    subtitle = "Buat pengumuman sebagai Draft atau langsung Publikasikan ke semua Player."
                )
            }
        } else {
            items(announcements, key = { it.id }) { ann ->
                NeonCard(glowAccent = if (ann.status == "published") CyberGreen else CyberGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(
                                label = if (ann.status == "published") "Publik" else "Draft",
                                color = if (ann.status == "published") CyberGreen else CyberGold
                            )
                            if (ann.hasCorrection) {
                                StatusBadge(label = "Koreksi ${ann.correctionCount}x", color = CyberGold)
                            }
                        }
                        Text(ann.announcementDate, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(ann.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Penerima: ${ann.recipientName} (${ann.memberCode})", style = MaterialTheme.typography.bodyMedium, color = ElectricCyan)
                    Text("${formatRupiah(ann.payoutAmount)} • ${ann.payoutStatus}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            editingAnnouncement = ann
                            showDialog = true
                        },
                        border = BorderStroke(1.dp, ElectricCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (ann.status == "published") "Koreksi Pengumuman" else "Edit / Publikasikan", color = ElectricCyan)
                    }
                }
            }
        }
    }

    if (showDialog && members.isNotEmpty()) {
        val existing = editingAnnouncement
        var selectedRecipient by remember(existing) {
            mutableStateOf(members.firstOrNull { it.userId == existing?.recipientUserId } ?: members.first())
        }
        var title by remember(existing) { mutableStateOf(existing?.title ?: "Pengumuman Giliran Arisan") }
        var amountText by remember(existing) { mutableStateOf((existing?.payoutAmount ?: 500000L).toString()) }
        var dateText by remember(existing) { mutableStateOf(existing?.announcementDate ?: todayDateString()) }
        var payoutStatus by remember(existing) { mutableStateOf(existing?.payoutStatus ?: AppConstants.PAYOUT_STATUSES.first()) }
        var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
        var correctionReason by remember(existing) { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (existing == null) "Pengumuman Baru" else "Koreksi / Edit Pengumuman") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Pengumuman") }, modifier = Modifier.fillMaxWidth())
                    Text("Penerima Berdasarkan Jadwal:", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        members.forEach { m ->
                            FilterChip(
                                selected = selectedRecipient.userId == m.userId,
                                onClick = { selectedRecipient = m },
                                label = { Text("${m.displayName} (${m.memberCode})") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal Pencairan (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("Tanggal Pengumuman") }, modifier = Modifier.fillMaxWidth())
                    Text("Status Pencairan:", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppConstants.PAYOUT_STATUSES.forEach { st ->
                            FilterChip(
                                selected = payoutStatus == st,
                                onClick = { payoutStatus = st },
                                label = { Text(st) }
                            )
                        }
                    }
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Keterangan") }, modifier = Modifier.fillMaxWidth())
                    if (existing != null && existing.status == "published") {
                        OutlinedTextField(
                            value = correctionReason,
                            onValueChange = { correctionReason = it },
                            label = { Text("Alasan Koreksi (Tercatat Transparan)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSaveAnnouncement(
                                existing, title, selectedRecipient,
                                amountText.toLongOrNull() ?: 0L, dateText, payoutStatus,
                                notes, false, correctionReason
                            ) { showDialog = false }
                        },
                        enabled = !isBusy
                    ) { Text("Draft") }
                    Button(
                        onClick = {
                            onSaveAnnouncement(
                                existing, title, selectedRecipient,
                                amountText.toLongOrNull() ?: 0L, dateText, payoutStatus,
                                notes, true, correctionReason
                            ) { showDialog = false }
                        },
                        enabled = !isBusy
                    ) { Text("Publikasikan") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun AdminWithdrawalsScreen(withdrawals: List<WithdrawalRecord>) {
    val total = withdrawals.sumOf { it.amount }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StatTile(
                title = "Total Pencairan Arisan",
                value = formatRupiah(total),
                subtitle = "${withdrawals.size} pencairan tercatat",
                icon = Icons.Default.Payments,
                accent = NeonPurple
            )
        }
        if (withdrawals.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.Payments,
                    title = "Belum Ada Riwayat Pencairan",
                    subtitle = "Catat pencairan melalui menu Manajemen Arisan pada anggota yang menerima giliran."
                )
            }
        } else {
            items(withdrawals, key = { it.id }) { w ->
                NeonCard(glowAccent = CyberGreen) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${w.recipientName} (${w.memberCode})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        StatusBadge(label = "Selesai", color = CyberGreen)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(formatRupiah(w.amount), style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = ElectricCyan)
                    Text("Tujuan: ${w.ewalletSummary}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("Oleh ${w.disbursedByName} • ${formatTimestamp(w.disbursedAt)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    if (w.note.isNotBlank()) Text("Catatan: ${w.note}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun AdminAuditLogsScreen(logs: List<AuditLogEntry>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (logs.isEmpty()) {
            item {
                EmptyVaultState(
                    icon = Icons.Default.HistoryEdu,
                    title = "Audit Log Kosong",
                    subtitle = "Semua verifikasi dana, perubahan jadwal arisan, pengumuman, dan pencairan tercatat di sini."
                )
            }
        } else {
            items(logs, key = { it.id }) { log ->
                NeonCard(glowAccent = ElectricCyan) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(label = log.action, color = ElectricCyan)
                        Text(formatTimestamp(log.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(log.summary, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    Text("Aktor: ${log.actorName} • Koleksi: ${log.targetCollection}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
    }
}
