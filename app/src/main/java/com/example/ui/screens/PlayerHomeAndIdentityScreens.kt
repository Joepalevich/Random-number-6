package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementItem
import com.example.data.AppConstants
import com.example.data.AppNotification
import com.example.data.DepositRecord
import com.example.data.EwalletAccount
import com.example.data.SavingsBalance
import com.example.data.SubmittedCode
import com.example.data.UserProfile
import com.example.data.depositStatusLabel
import com.example.data.formatRupiah
import com.example.data.formatTimestamp
import com.example.ui.components.DigitalDigitBoxes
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
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.VaultSurfaceElevated

@Composable
fun PlayerHomeScreen(
    profile: UserProfile,
    ewallet: EwalletAccount?,
    savings: SavingsBalance?,
    deposits: List<DepositRecord>,
    submittedCodes: List<SubmittedCode>,
    announcements: List<AnnouncementItem>,
    notifications: List<AppNotification>,
    isAdmin: Boolean,
    onNavigateSetoran: () -> Unit,
    onNavigateRandom6: () -> Unit,
    onNavigatePengumuman: () -> Unit,
    onNavigateIdentitas: () -> Unit,
    onNavigateRiwayat: () -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSwitchToAdmin: () -> Unit
) {
    val latestDeposit = deposits.firstOrNull()
    val unreadNotifications = notifications.filter { !it.readStatus }
    val latestAnnouncement = announcements.firstOrNull()
    val availableSlots = savings?.availableCodeSlots ?: 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeonCard(glowAccent = ElectricCyan, secondaryGlow = NeonPurple) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(
                            label = if (profile.accountStatus == "active") "ANGGOTA AKTIF" else "DITANGGUHKAN",
                            color = if (profile.accountStatus == "active") CyberGreen else CyberRed
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = profile.fullName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Kode Anggota: ${profile.memberCode} • @${profile.username}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                    if (isAdmin) {
                        OutlinedButton(
                            onClick = onSwitchToAdmin,
                            border = BorderStroke(1.dp, NeonPurple),
                            modifier = Modifier.testTag("switch_to_admin_button")
                        ) {
                            Icon(
                                Icons.Default.AdminPanelSettings,
                                contentDescription = "Mode Admin",
                                tint = NeonPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Admin", color = NeonPurple)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ElectricCyan.copy(alpha = 0.14f),
                                    NeonPurple.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Total Tabungan Terverifikasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatRupiah(savings?.totalSavings ?: 0L),
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = ElectricCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${savings?.confirmedDepositCount ?: 0} setoran dikonfirmasi • Kuota RANDOM 6: $availableSlots",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    title = "Status Setoran",
                    value = latestDeposit?.let { depositStatusLabel(it.status) } ?: "Belum Ada",
                    subtitle = latestDeposit?.let { formatRupiah(it.amount) } ?: "Mulai setor tabungan",
                    icon = Icons.Default.Payments,
                    accent = latestDeposit?.let { statusColorForDeposit(it.status) } ?: ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "Kuota RANDOM 6",
                    value = "${availableSlots}x",
                    subtitle = "${submittedCodes.size} kode terkirim",
                    icon = Icons.Default.Dialpad,
                    accent = if (availableSlots > 0) CyberGreen else NeonPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Menu Utama Player",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickMenuTile(
                    title = "Setoran Dana",
                    subtitle = "Kirim & upload bukti",
                    icon = Icons.Default.Savings,
                    accent = ElectricCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_menu_setoran"),
                    onClick = onNavigateSetoran
                )
                QuickMenuTile(
                    title = "RANDOM 6",
                    subtitle = if (availableSlots > 0) "Siap kirim 6 digit" else "Butuh konfirmasi",
                    icon = Icons.Default.Dialpad,
                    accent = NeonPurple,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_menu_random6"),
                    onClick = onNavigateRandom6
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickMenuTile(
                    title = "Identitas",
                    subtitle = ewallet?.let { "${it.ewalletType} • ${it.ewalletNumber}" } ?: "Info anggota",
                    icon = Icons.Default.Badge,
                    accent = CyberGreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_menu_identitas"),
                    onClick = onNavigateIdentitas
                )
                QuickMenuTile(
                    title = "Riwayat",
                    subtitle = "${deposits.size + submittedCodes.size} aktivitas",
                    icon = Icons.Default.History,
                    accent = CyberGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_menu_riwayat"),
                    onClick = onNavigateRiwayat
                )
            }
        }

        if (unreadNotifications.isNotEmpty()) {
            item {
                Text(
                    text = "Notifikasi Baru (${unreadNotifications.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan
                )
            }
            items(unreadNotifications.take(3), key = { it.id }) { notif ->
                NeonCard(
                    glowAccent = CyberGold,
                    onClick = { onMarkNotificationRead(notif.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = CyberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = notif.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        TextButton(onClick = { onMarkNotificationRead(notif.id) }) {
                            Text("Tandai Dibaca", color = ElectricCyan)
                        }
                    }
                    Text(
                        text = notif.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pengumuman Arisan Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                TextButton(
                    onClick = onNavigatePengumuman,
                    modifier = Modifier.testTag("home_view_announcements_button")
                ) {
                    Text("Lihat Semua", color = ElectricCyan)
                }
            }
            if (latestAnnouncement == null) {
                EmptyVaultState(
                    icon = Icons.Default.Campaign,
                    title = "Belum Ada Pengumuman",
                    subtitle = "Pengumuman penerima arisan yang dipublikasikan Admin akan muncul di sini."
                )
            } else {
                NeonCard(
                    glowAccent = NeonPurple,
                    secondaryGlow = ElectricCyan,
                    onClick = onNavigatePengumuman
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = latestAnnouncement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(
                            label = latestAnnouncement.payoutStatus,
                            color = if (latestAnnouncement.payoutStatus == "Sudah Cair") CyberGreen else ElectricCyan
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Penerima: ${latestAnnouncement.recipientName} (${latestAnnouncement.memberCode})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ElectricCyan
                    )
                    Text(
                        text = "Nominal: ${formatRupiah(latestAnnouncement.payoutAmount)} • ${latestAnnouncement.announcementDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickMenuTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    NeonCard(
        modifier = modifier,
        glowAccent = accent,
        secondaryGlow = accent.copy(alpha = 0.4f),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun PlayerIdentityScreen(
    profile: UserProfile,
    ewallet: EwalletAccount?,
    savings: SavingsBalance?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeonCard(glowAccent = ElectricCyan, secondaryGlow = NeonPurple) {
                StatusBadge(label = "KARTU IDENTITAS DIGITAL", color = ElectricCyan)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = profile.memberCode,
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = NeonPurple
                )
                Spacer(Modifier.height(12.dp))
                IdentityRow("Username", "@${profile.username}")
                IdentityRow("Email Google", profile.email)
                IdentityRow("Nomor HP", profile.phone)
                IdentityRow("Status Akun", if (profile.accountStatus == "active") "Aktif" else "Ditangguhkan")
                IdentityRow("Peran", if (profile.role == "admin") "Admin & Anggota" else "Player (Anggota)")
            }
        }

        item {
            NeonCard(glowAccent = NeonPurple) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = NeonPurple)
                    Spacer(Modifier.width(8.dp))
                    Text("Akun E-Wallet Terdaftar", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(10.dp))
                IdentityRow("Jenis E-Wallet", ewallet?.ewalletType ?: "-")
                IdentityRow("Nomor E-Wallet", ewallet?.ewalletNumber ?: "-")
                IdentityRow("Atas Nama", ewallet?.accountHolderName ?: profile.fullName)
            }
        }

        item {
            NeonCard(glowAccent = CyberGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = CyberGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Ringkasan Tabungan & Aturan", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(10.dp))
                IdentityRow("Total Tabungan", formatRupiah(savings?.totalSavings ?: 0L))
                IdentityRow("Setoran Terkonfirmasi", "${savings?.confirmedDepositCount ?: 0} kali")
                IdentityRow("Sisa Kuota RANDOM 6", "${savings?.availableCodeSlots ?: 0} kali")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Catatan: Setoran adalah tabungan anggota komunitas arisan dan bukan taruhan. Kode 6 digit bersifat identitas partisipasi hiburan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun IdentityRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary
        )
    }
}

@Composable
fun PlayerHistoryScreen(
    deposits: List<DepositRecord>,
    submittedCodes: List<SubmittedCode>,
    notifications: List<AppNotification>,
    onMarkNotificationRead: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Setoran (${deposits.size})", "Kode (${submittedCodes.size})", "Notifikasi (${notifications.size})")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = VaultSurface,
            contentColor = ElectricCyan
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("history_tab_$index")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (deposits.isEmpty()) {
                        item {
                            EmptyVaultState(
                                icon = Icons.Default.Payments,
                                title = "Belum Ada Riwayat Setoran",
                                subtitle = "Semua setoran tabungan yang Anda kirim akan tampil di sini."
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
                                    StatusBadge(
                                        label = depositStatusLabel(dep.status),
                                        color = statusColorForDeposit(dep.status)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("Tujuan: ${dep.paymentTarget}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("Ref: ${dep.referenceNumber} • Tgl: ${dep.paymentDate}", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                                if (!dep.adminNote.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Catatan Admin: ${dep.adminNote}", style = MaterialTheme.typography.bodyMedium, color = ElectricCyan)
                                }
                                Text(
                                    text = "Dikirim: ${formatTimestamp(dep.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                1 -> {
                    if (submittedCodes.isEmpty()) {
                        item {
                            EmptyVaultState(
                                icon = Icons.Default.Dialpad,
                                title = "Belum Ada Kode Terkirim",
                                subtitle = "Kirim kombinasi 6 digit di menu RANDOM 6 setelah setoran Anda dikonfirmasi."
                            )
                        }
                    } else {
                        items(submittedCodes, key = { it.id }) { code ->
                            NeonCard(glowAccent = NeonPurple, secondaryGlow = ElectricCyan) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kode Partisipasi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = formatTimestamp(code.submittedAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                DigitalDigitBoxes(
                                    digits = code.digits.map { it.toInt() },
                                    accentColor = NeonPurple,
                                    secondaryAccent = ElectricCyan
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (notifications.isEmpty()) {
                        item {
                            EmptyVaultState(
                                icon = Icons.Default.Notifications,
                                title = "Belum Ada Notifikasi",
                                subtitle = "Notifikasi verifikasi setoran dan pengumuman akan muncul di sini."
                            )
                        }
                    } else {
                        items(notifications, key = { it.id }) { notif ->
                            NeonCard(
                                glowAccent = if (notif.readStatus) TextMuted else CyberGold,
                                onClick = { if (!notif.readStatus) onMarkNotificationRead(notif.id) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(notif.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    StatusBadge(
                                        label = if (notif.readStatus) "Dibaca" else "Baru",
                                        color = if (notif.readStatus) TextMuted else CyberGold
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(notif.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Spacer(Modifier.height(4.dp))
                                Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerProfileScreen(
    profile: UserProfile,
    ewallet: EwalletAccount?,
    isAdmin: Boolean,
    isBusy: Boolean,
    onUpdateProfile: (fullName: String, phone: String, username: String, ewalletType: String, ewalletNumber: String) -> Unit,
    onSwitchToAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    var fullName by rememberSaveable(profile.userId, profile.fullName) { mutableStateOf(profile.fullName) }
    var phone by rememberSaveable(profile.userId, profile.phone) { mutableStateOf(profile.phone) }
    var username by rememberSaveable(profile.userId, profile.username) { mutableStateOf(profile.username) }
    var ewalletType by rememberSaveable(profile.userId, ewallet?.ewalletType) {
        mutableStateOf(ewallet?.ewalletType ?: AppConstants.EWALLET_TYPES.first())
    }
    var ewalletNumber by rememberSaveable(profile.userId, ewallet?.ewalletNumber) {
        mutableStateOf(ewallet?.ewalletNumber ?: "")
    }
    var localError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeonCard(glowAccent = ElectricCyan) {
                Text("Profil & Pengaturan Akun", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("Kode Anggota: ${profile.memberCode} • ${profile.email}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nama Lengkap") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_fullname_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' } },
                    label = { Text("Nomor HP") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_phone_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.lowercase().filter { ch -> ch.isLetterOrDigit() || ch == '_' } },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_username_input")
                )
            }
        }

        item {
            NeonCard(glowAccent = NeonPurple) {
                Text("Ubah Akun E-Wallet", style = MaterialTheme.typography.titleMedium, color = NeonPurple)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppConstants.EWALLET_TYPES.forEach { type ->
                        FilterChip(
                            selected = ewalletType == type,
                            onClick = { ewalletType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan,
                                containerColor = VaultSurfaceElevated,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = ewalletNumber,
                    onValueChange = { ewalletNumber = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Nomor E-Wallet ($ewalletType)") },
                    leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_ewallet_input")
                )

                if (!localError.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(localError ?: "", color = CyberRed, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        when {
                            fullName.trim().length < 2 -> localError = "Nama lengkap minimal 2 karakter"
                            phone.trim().length < 6 -> localError = "Nomor HP minimal 6 digit"
                            username.trim().length < 3 -> localError = "Username minimal 3 karakter"
                            ewalletNumber.trim().length < 6 -> localError = "Nomor e-wallet minimal 6 digit"
                            else -> {
                                localError = null
                                onUpdateProfile(fullName, phone, username, ewalletType, ewalletNumber)
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_save_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnElectricCyan)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = OnElectricCyan, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Perubahan Profil", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Button(
                    onClick = onSwitchToAdmin,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("profile_admin_mode_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = TextPrimary)
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Buka Konsol Admin RANDOM 6", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, CyberRed),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CyberRed)
                Spacer(Modifier.width(8.dp))
                Text("Keluar (Logout)", color = CyberRed, fontWeight = FontWeight.Bold)
            }
        }
    }
}
