package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementItem
import com.example.data.DepositProof
import com.example.data.DepositRecord
import com.example.data.EwalletAccount
import com.example.data.SavingsBalance
import com.example.data.SubmittedCode
import com.example.data.UserProfile
import com.example.data.WithdrawalRecord
import com.example.data.depositStatusLabel
import com.example.data.formatRupiah
import com.example.data.formatTimestamp
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.NeonCard
import com.example.ui.components.StatTile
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
import com.example.ui.theme.VaultSurfaceElevated
import com.example.util.ImageProofCompressor

@Composable
fun AdminDashboardScreen(
    adminProfile: UserProfile,
    users: List<UserProfile>,
    deposits: List<DepositRecord>,
    savingsBalances: List<SavingsBalance>,
    withdrawals: List<WithdrawalRecord>,
    announcements: List<AnnouncementItem>,
    onNavigateModule: (String) -> Unit,
    onSwitchToPlayerPreview: () -> Unit
) {
    val activePlayers = users.count { it.accountStatus == "active" }
    val confirmedDeposits = deposits.filter { it.status == "confirmed" }
    val pendingDeposits = deposits.filter { it.status == "pending" }
    val totalSavingsCollected = savingsBalances.sumOf { it.totalSavings }
    val totalWithdrawn = withdrawals.sumOf { it.amount }
    val latestAnnouncement = announcements.firstOrNull { it.status == "published" } ?: announcements.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeonCard(glowAccent = NeonPurple, secondaryGlow = ElectricCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(label = "KONSOL ADMIN PENGELOLA", color = NeonPurple)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = adminProfile.fullName.ifBlank { adminProfile.email },
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = adminProfile.email,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                    OutlinedButton(
                        onClick = onSwitchToPlayerPreview,
                        border = BorderStroke(1.dp, ElectricCyan),
                        modifier = Modifier.testTag("admin_switch_player_button")
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Player", color = ElectricCyan)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    title = "Total Player",
                    value = "${users.size}",
                    subtitle = "$activePlayers anggota aktif",
                    icon = Icons.Default.Groups,
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "Menunggu Konfirmasi",
                    value = "${pendingDeposits.size}",
                    subtitle = "Perlu verifikasi Admin",
                    icon = Icons.Default.HourglassTop,
                    accent = if (pendingDeposits.isNotEmpty()) CyberGold else CyberGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    title = "Total Dana Terkumpul",
                    value = formatRupiah(totalSavingsCollected),
                    subtitle = "${confirmedDeposits.size} setoran masuk sah",
                    icon = Icons.Default.Savings,
                    accent = CyberGreen,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "Total Pencairan",
                    value = formatRupiah(totalWithdrawn),
                    subtitle = "${withdrawals.size} pencairan selesai",
                    icon = Icons.Default.AccountBalanceWallet,
                    accent = NeonPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text("Menu Konsol Admin (10 Modul)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        val modules = listOf(
            Triple("admin_players", "Data Player", Icons.Default.Groups),
            Triple("admin_deposits", "Konfirmasi Dana", Icons.Default.FactCheck),
            Triple("admin_codes", "Data Angka", Icons.Default.Dialpad),
            Triple("admin_random", "Mesin Random", Icons.Default.AdminPanelSettings),
            Triple("admin_savings", "Tabungan", Icons.Default.Savings),
            Triple("admin_arisan", "Manajemen Arisan", Icons.Default.EventNote),
            Triple("admin_announcements", "Pengumuman", Icons.Default.Campaign),
            Triple("admin_withdrawals", "Pencairan", Icons.Default.Payments),
            Triple("admin_audit", "Audit Log", Icons.Default.HistoryEdu)
        )

        items(modules.chunked(2)) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { (route, label, icon) ->
                    AdminModuleButton(
                        title = label,
                        icon = icon,
                        badge = if (route == "admin_deposits" && pendingDeposits.isNotEmpty()) "${pendingDeposits.size}" else null,
                        modifier = Modifier.weight(1f).testTag("admin_tile_$route"),
                        onClick = { onNavigateModule(route) }
                    )
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item {
            Text("Pengumuman Terbaru", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            if (latestAnnouncement == null) {
                EmptyVaultState(
                    icon = Icons.Default.Campaign,
                    title = "Belum Ada Pengumuman",
                    subtitle = "Buat dan publikasikan pengumuman penerima arisan melalui menu Pengumuman."
                )
            } else {
                NeonCard(
                    glowAccent = ElectricCyan,
                    onClick = { onNavigateModule("admin_announcements") }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(latestAnnouncement.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        StatusBadge(
                            label = if (latestAnnouncement.status == "published") "Publik" else "Draft",
                            color = if (latestAnnouncement.status == "published") CyberGreen else CyberGold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${latestAnnouncement.recipientName} (${latestAnnouncement.memberCode}) • ${formatRupiah(latestAnnouncement.payoutAmount)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminModuleButton(
    title: String,
    icon: ImageVector,
    badge: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    NeonCard(
        modifier = modifier,
        glowAccent = ElectricCyan,
        secondaryGlow = NeonPurple,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(ElectricCyan.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = ElectricCyan, modifier = Modifier.size(18.dp))
            }
            if (badge != null) {
                StatusBadge(label = badge, color = CyberGold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
    }
}

@Composable
fun AdminPlayersScreen(
    adminProfile: UserProfile,
    users: List<UserProfile>,
    ewallets: List<EwalletAccount>,
    savingsBalances: List<SavingsBalance>,
    deposits: List<DepositRecord>,
    submittedCodes: List<SubmittedCode>,
    onToggleStatus: (UserProfile) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedUser by remember { mutableStateOf<UserProfile?>(null) }

    val walletMap = remember(ewallets) { ewallets.associateBy { it.userId } }
    val balanceMap = remember(savingsBalances) { savingsBalances.associateBy { it.userId } }

    val filtered = remember(users, walletMap, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) users
        else users.filter { u ->
            val w = walletMap[u.userId]
            u.fullName.lowercase().contains(q) ||
                u.username.lowercase().contains(q) ||
                u.memberCode.lowercase().contains(q) ||
                u.phone.contains(q) ||
                (w?.ewalletNumber?.contains(q) == true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cari nama, username, kode anggota, HP, e-wallet") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("admin_players_search_input")
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyVaultState(
                        icon = Icons.Default.Groups,
                        title = "Tidak Ada Player Ditemukan",
                        subtitle = "Coba kata kunci lain atau tunggu anggota mendaftar."
                    )
                }
            } else {
                items(filtered, key = { it.userId }) { player ->
                    val wallet = walletMap[player.userId]
                    val bal = balanceMap[player.userId]
                    NeonCard(
                        glowAccent = if (player.accountStatus == "active") ElectricCyan else CyberRed,
                        onClick = { selectedUser = player }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(player.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = "${player.memberCode} • @${player.username}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan
                                )
                            }
                            StatusBadge(
                                label = if (player.accountStatus == "active") "Aktif" else "Nonaktif",
                                color = if (player.accountStatus == "active") CyberGreen else CyberRed
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("HP: ${player.phone}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Text(
                            text = "E-Wallet: ${wallet?.ewalletType ?: "-"} • ${wallet?.ewalletNumber ?: "-"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "Tabungan: ${formatRupiah(bal?.totalSavings ?: 0L)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGreen
                        )
                    }
                }
            }
        }
    }

    selectedUser?.let { player ->
        val wallet = walletMap[player.userId]
        val bal = balanceMap[player.userId]
        val playerDeposits = deposits.filter { it.userId == player.userId }
        val playerCodes = submittedCodes.filter { it.userId == player.userId }

        AlertDialog(
            onDismissRequest = { selectedUser = null },
            title = { Text("${player.fullName} (${player.memberCode})") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Username: @${player.username}", color = ElectricCyan)
                    Text("Email: ${player.email}")
                    Text("No. HP: ${player.phone}")
                    Text("E-Wallet: ${wallet?.ewalletType ?: "-"} (${wallet?.ewalletNumber ?: "-"})")
                    Text("Total Tabungan: ${formatRupiah(bal?.totalSavings ?: 0L)}", color = CyberGreen)
                    Text("Riwayat Setoran: ${playerDeposits.size} transaksi")
                    playerDeposits.take(5).forEach { dep ->
                        Text(
                            "• ${formatRupiah(dep.amount)} [${depositStatusLabel(dep.status)}] - Ref ${dep.referenceNumber}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text("Riwayat Kode RANDOM 6: ${playerCodes.size} kode")
                    playerCodes.take(5).forEach { c ->
                        Text("• ${c.codeDisplay} (${formatTimestamp(c.submittedAt)})", style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            confirmButton = {
                if (player.userId != adminProfile.userId) {
                    Button(
                        onClick = {
                            onToggleStatus(player)
                            selectedUser = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (player.accountStatus == "active") CyberRed else CyberGreen
                        )
                    ) {
                        Icon(
                            if (player.accountStatus == "active") Icons.Default.Block else Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (player.accountStatus == "active") "Tangguhkan" else "Aktifkan")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedUser = null }) { Text("Tutup") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDepositsScreen(
    deposits: List<DepositRecord>,
    loadedProof: DepositProof?,
    isBusy: Boolean,
    onLoadProof: (String) -> Unit,
    onClearProof: () -> Unit,
    onVerifyDeposit: (deposit: DepositRecord, approve: Boolean, note: String, onDone: () -> Unit) -> Unit
) {
    var statusFilter by rememberSaveable { mutableStateOf("pending") }
    var verifyingDeposit by remember { mutableStateOf<DepositRecord?>(null) }
    var adminNote by remember { mutableStateOf("") }
    var confirmedSourceChecked by remember { mutableStateOf(false) }

    val filtered = remember(deposits, statusFilter) {
        if (statusFilter == "all") deposits else deposits.filter { it.status == statusFilter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "pending" to "Menunggu",
                "confirmed" to "Dikonfirmasi",
                "rejected" to "Ditolak",
                "all" to "Semua"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = statusFilter == key,
                    onClick = { statusFilter = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                        selectedLabelColor = ElectricCyan,
                        containerColor = VaultSurfaceElevated,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyVaultState(
                        icon = Icons.Default.FactCheck,
                        title = "Tidak Ada Setoran pada Filter Ini",
                        subtitle = "Setoran masuk dari Player akan tampil di sini untuk diverifikasi."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { dep ->
                    NeonCard(glowAccent = statusColorForDeposit(dep.status)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${dep.playerName} (${dep.memberCode})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = formatRupiah(dep.amount),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ElectricCyan
                                )
                            }
                            StatusBadge(label = depositStatusLabel(dep.status), color = statusColorForDeposit(dep.status))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Ref: ${dep.referenceNumber} • Tgl: ${dep.paymentDate}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text("Tujuan: ${dep.paymentTarget}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        if (!dep.adminNote.isNullOrBlank()) {
                            Text("Catatan: ${dep.adminNote}", style = MaterialTheme.typography.bodyMedium, color = ElectricCyan)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                verifyingDeposit = dep
                                adminNote = dep.adminNote ?: ""
                                confirmedSourceChecked = false
                                onLoadProof(dep.id)
                            },
                            border = BorderStroke(1.dp, ElectricCyan),
                            modifier = Modifier.fillMaxWidth().testTag("admin_verify_deposit_${dep.id}")
                        ) {
                            Icon(Icons.Default.FactCheck, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (dep.status == "pending") "Periksa Bukti & Verifikasi" else "Lihat Bukti Transfer",
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }
        }
    }

    verifyingDeposit?.let { dep ->
        val proofBitmap = remember(loadedProof) {
            loadedProof?.imageBase64?.let { ImageProofCompressor.decodeBase64ToImageBitmap(it) }
        }
        AlertDialog(
            onDismissRequest = {
                verifyingDeposit = null
                onClearProof()
            },
            title = { Text("Verifikasi Setoran ${dep.memberCode}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Player: ${dep.playerName}")
                    Text("Nominal: ${formatRupiah(dep.amount)}", color = ElectricCyan, fontWeight = FontWeight.Bold)
                    Text("Ref Transaksi: ${dep.referenceNumber}")
                    Text("Tanggal Bayar: ${dep.paymentDate}")

                    if (loadedProof == null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Memuat bukti transfer...")
                        }
                    } else if (proofBitmap != null) {
                        Image(
                            bitmap = proofBitmap,
                            contentDescription = "Bukti transfer",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }

                    if (dep.status == "pending") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = confirmedSourceChecked,
                                onCheckedChange = { confirmedSourceChecked = it },
                                modifier = Modifier.testTag("admin_source_verify_checkbox")
                            )
                            Text(
                                text = "Saya telah memverifikasi mutasi pada sumber pembayaran asli (bukan hanya screenshot).",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        OutlinedTextField(
                            value = adminNote,
                            onValueChange = { adminNote = it },
                            label = { Text("Catatan Verifikasi Admin") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_verify_note_input")
                        )
                    }
                }
            },
            confirmButton = {
                if (dep.status == "pending") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onVerifyDeposit(dep, false, adminNote) {
                                    verifyingDeposit = null
                                    onClearProof()
                                }
                            },
                            enabled = !isBusy,
                            border = BorderStroke(1.dp, CyberRed)
                        ) {
                            Text("Tolak", color = CyberRed)
                        }
                        Button(
                            onClick = {
                                onVerifyDeposit(dep, true, adminNote) {
                                    verifyingDeposit = null
                                    onClearProof()
                                }
                            },
                            enabled = !isBusy && confirmedSourceChecked,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = OnElectricCyan),
                            modifier = Modifier.testTag("admin_confirm_deposit_button")
                        ) {
                            Text("Konfirmasi")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    verifyingDeposit = null
                    onClearProof()
                }) { Text("Tutup") }
            }
        )
    }
}
