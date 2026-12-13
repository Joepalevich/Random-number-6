package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppConstants {
    const val PRIMARY_ADMIN_EMAIL = "jokkoo917@gmail.com"
    val EWALLET_TYPES = listOf("DANA", "GoPay", "OVO", "ShopeePay", "Lainnya")
    val PAYOUT_STATUSES = listOf("Dijadwalkan", "Diproses", "Sudah Cair")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val phone: String = "",
    val username: String = "",
    val memberCode: String = "",
    val role: String = "player",
    val accountStatus: String = "active",
    val profileCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MemberSummary(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberCode: String = "",
    val displayName: String = "",
    val username: String = "",
    val accountStatus: String = "active",
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EwalletAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ewalletType: String = "DANA",
    val ewalletNumber: String = "",
    val accountHolderName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DepositRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberCode: String = "",
    val playerName: String = "",
    val amount: Long = 0L,
    val paymentTarget: String = "",
    val referenceNumber: String = "",
    val paymentDate: String = "",
    val status: String = "pending",
    val hasProof: Boolean = false,
    val codeUsed: Boolean = false,
    val adminNote: String? = null,
    val verifiedBy: String? = null,
    val verifiedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DepositProof(
    @DocumentId val id: String = "",
    val depositId: String = "",
    val userId: String = "",
    val imageBase64: String = "",
    val mimeType: String = "image/jpeg",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubmittedCode(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberCode: String = "",
    val playerName: String = "",
    val depositId: String = "",
    val digits: List<Long> = emptyList(),
    val codeDisplay: String = "",
    @ServerTimestamp val submittedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RandomHistoryEntry(
    @DocumentId val id: String = "",
    val digits: List<Long> = emptyList(),
    val codeDisplay: String = "",
    val generatedByUid: String = "",
    val generatedByName: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavingsBalance(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberCode: String = "",
    val totalSavings: Long = 0L,
    val confirmedDepositCount: Long = 0L,
    val availableCodeSlots: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ArisanScheduleItem(
    @DocumentId val id: String = "",
    val periodNumber: Long = 1L,
    val userId: String = "",
    val memberCode: String = "",
    val playerName: String = "",
    val turnOrder: Long = 1L,
    val scheduledDate: String = "",
    val payoutAmount: Long = 0L,
    val hasReceived: Boolean = false,
    val status: String = "scheduled",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val recipientUserId: String = "",
    val recipientName: String = "",
    val memberCode: String = "",
    val payoutAmount: Long = 0L,
    val announcementDate: String = "",
    val payoutStatus: String = "Dijadwalkan",
    val notes: String = "",
    val status: String = "draft",
    val hasCorrection: Boolean = false,
    val correctionCount: Long = 0L,
    val revisions: List<String> = emptyList(),
    val createdBy: String = "",
    val publishedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRecord(
    @DocumentId val id: String = "",
    val scheduleId: String = "",
    val recipientUserId: String = "",
    val memberCode: String = "",
    val recipientName: String = "",
    val amount: Long = 0L,
    val ewalletSummary: String = "",
    val disbursedBy: String = "",
    val disbursedByName: String = "",
    val status: String = "completed",
    val note: String = "",
    @ServerTimestamp val disbursedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "system",
    val readStatus: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorRole: String = "admin",
    val action: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(amount)}"
}

fun formatTimestamp(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Baru saja"
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return sdf.format(date)
}

fun todayDateString(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    return sdf.format(Date())
}

fun nowTimeString(): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("id-ID"))
    return sdf.format(Date())
}

fun depositStatusLabel(status: String): String = when (status) {
    "pending" -> "Menunggu konfirmasi"
    "confirmed" -> "Berhasil dikonfirmasi"
    "rejected" -> "Ditolak"
    else -> status
}
