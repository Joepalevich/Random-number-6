package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlin.math.absoluteValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class Random6Repository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    private fun currentVerifiedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(AppConstants.PRIMARY_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    private inline fun <T> Flow<T>.handleStreamErrors(
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- PLAYER SCOPED REALTIME FLOWS ---

    fun observeMyUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    fun observeMyEwallet(userId: String): Flow<EwalletAccount?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "ewalletAccounts/$userId"
        emitAll(
            db.collection("ewalletAccounts").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(EwalletAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    fun observeMySavingsBalance(userId: String): Flow<SavingsBalance?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "savingsBalances/$userId"
        emitAll(
            db.collection("savingsBalances").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(SavingsBalance::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleStreamErrors(OperationType.GET, path, uid)
        )
    }

    fun observeMyDeposits(userId: String): Flow<List<DepositRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "deposits"
        emitAll(
            db.collection("deposits")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DepositRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeMySubmittedCodes(userId: String): Flow<List<SubmittedCode>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "submittedCodes"
        emitAll(
            db.collection("submittedCodes")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SubmittedCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.submittedAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeMyNotifications(userId: String): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "notifications"
        emitAll(
            db.collection("notifications")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observePublishedAnnouncements(): Flow<List<AnnouncementItem>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .whereEqualTo("status", "published")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AnnouncementItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.publishedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeArisanSchedule(): Flow<List<ArisanScheduleItem>> = flow {
        val uid = requireUserId()
        val path = "arisanSchedule"
        emitAll(
            db.collection("arisanSchedule")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ArisanScheduleItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<ArisanScheduleItem> { it.periodNumber }.thenBy { it.turnOrder })
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeMembers(): Flow<List<MemberSummary>> = flow {
        val uid = requireUserId()
        val path = "members"
        emitAll(
            db.collection("members")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MemberSummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.memberCode }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeRandomHistory(): Flow<List<RandomHistoryEntry>> = flow {
        val uid = requireUserId()
        val path = "randomHistory"
        emitAll(
            db.collection("randomHistory")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RandomHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    // --- ADMIN REALTIME FLOWS ---

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.fullName.lowercase() }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllEwallets(): Flow<List<EwalletAccount>> = flow {
        val uid = requireUserId()
        val path = "ewalletAccounts"
        emitAll(
            db.collection("ewalletAccounts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(EwalletAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllDeposits(): Flow<List<DepositRecord>> = flow {
        val uid = requireUserId()
        val path = "deposits"
        emitAll(
            db.collection("deposits")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DepositRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllSubmittedCodes(): Flow<List<SubmittedCode>> = flow {
        val uid = requireUserId()
        val path = "submittedCodes"
        emitAll(
            db.collection("submittedCodes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SubmittedCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.submittedAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllSavingsBalances(): Flow<List<SavingsBalance>> = flow {
        val uid = requireUserId()
        val path = "savingsBalances"
        emitAll(
            db.collection("savingsBalances")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavingsBalance::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalSavings }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllAnnouncements(): Flow<List<AnnouncementItem>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AnnouncementItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRecord>> = flow {
        val uid = requireUserId()
        val path = "withdrawals"
        emitAll(
            db.collection("withdrawals")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WithdrawalRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.disbursedAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAuditLogs(): Flow<List<AuditLogEntry>> = flow {
        val uid = requireUserId()
        val path = "auditLogs"
        emitAll(
            db.collection("auditLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(OperationType.LIST, path, uid)
        )
    }

    // --- PLAYER MUTATIONS ---

    suspend fun completePlayerOnboarding(
        fullName: String,
        phone: String,
        username: String,
        ewalletType: String,
        ewalletNumber: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val user = auth.currentUser ?: error("Harus login Google terlebih dahulu.")
            val uid = user.uid
            val email = user.email ?: "user@random6.app"
            val trimmedName = fullName.trim()
            val trimmedPhone = phone.trim()
            val trimmedUsername = username.trim().lowercase()
            val trimmedWalletNumber = ewalletNumber.trim()

            require(trimmedName.length in 2..100) { "Nama lengkap minimal 2 karakter" }
            require(trimmedPhone.length in 6..24) { "Nomor HP minimal 6 digit" }
            require(trimmedUsername.length in 3..32) { "Username minimal 3 karakter" }
            require(ewalletType in AppConstants.EWALLET_TYPES) { "Jenis e-wallet tidak valid" }
            require(trimmedWalletNumber.length in 6..30) { "Nomor e-wallet minimal 6 digit" }

            val numericSuffix = ((uid.hashCode().absoluteValue % 9000) + 1000).toString()
            val memberCode = "R6-$numericSuffix"
            val role = if (currentVerifiedAdmin()) "admin" else "player"

            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            val memberRef = db.collection("members").document(uid)
            val walletRef = db.collection("ewalletAccounts").document(uid)
            val balanceRef = db.collection("savingsBalances").document(uid)
            path = userRef.path

            val now = FieldValue.serverTimestamp()

            batch.set(
                userRef,
                mapOf(
                    "userId" to uid,
                    "email" to email,
                    "fullName" to trimmedName,
                    "phone" to trimmedPhone,
                    "username" to trimmedUsername,
                    "memberCode" to memberCode,
                    "role" to role,
                    "accountStatus" to "active",
                    "profileCompleted" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
            batch.set(
                memberRef,
                mapOf(
                    "userId" to uid,
                    "memberCode" to memberCode,
                    "displayName" to trimmedName,
                    "username" to trimmedUsername,
                    "accountStatus" to "active",
                    "joinedAt" to now,
                    "updatedAt" to now
                )
            )
            batch.set(
                walletRef,
                mapOf(
                    "userId" to uid,
                    "ewalletType" to ewalletType,
                    "ewalletNumber" to trimmedWalletNumber,
                    "accountHolderName" to trimmedName,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
            batch.set(
                balanceRef,
                mapOf(
                    "userId" to uid,
                    "memberCode" to memberCode,
                    "totalSavings" to 0L,
                    "confirmedDepositCount" to 0L,
                    "availableCodeSlots" to 0L,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerProfile(
        fullName: String,
        phone: String,
        username: String,
        ewalletType: String,
        ewalletNumber: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val trimmedName = fullName.trim()
            val trimmedPhone = phone.trim()
            val trimmedUsername = username.trim().lowercase()
            val trimmedWalletNumber = ewalletNumber.trim()

            require(trimmedName.length in 2..100) { "Nama lengkap minimal 2 karakter" }
            require(trimmedPhone.length in 6..24) { "Nomor HP minimal 6 digit" }
            require(trimmedUsername.length in 3..32) { "Username minimal 3 karakter" }
            require(ewalletType in AppConstants.EWALLET_TYPES) { "Jenis e-wallet tidak valid" }
            require(trimmedWalletNumber.length in 6..30) { "Nomor e-wallet minimal 6 digit" }

            val batch = db.batch()
            val now = FieldValue.serverTimestamp()
            val userRef = db.collection("users").document(uid)
            path = userRef.path

            batch.update(
                userRef,
                mapOf(
                    "fullName" to trimmedName,
                    "phone" to trimmedPhone,
                    "username" to trimmedUsername,
                    "profileCompleted" to true,
                    "updatedAt" to now
                )
            )
            batch.update(
                db.collection("members").document(uid),
                mapOf(
                    "displayName" to trimmedName,
                    "username" to trimmedUsername,
                    "updatedAt" to now
                )
            )
            batch.update(
                db.collection("ewalletAccounts").document(uid),
                mapOf(
                    "ewalletType" to ewalletType,
                    "ewalletNumber" to trimmedWalletNumber,
                    "accountHolderName" to trimmedName,
                    "updatedAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitDeposit(
        profile: UserProfile,
        amount: Long,
        paymentTarget: String,
        referenceNumber: String,
        paymentDate: String,
        proofBase64: String?
    ): Result<Unit> {
        var path = "deposits"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            val trimmedTarget = paymentTarget.trim()
            val trimmedRef = referenceNumber.trim()
            val trimmedDate = paymentDate.trim()

            require(amount in 1000L..1_000_000_000L) { "Nominal setoran minimal Rp 1.000" }
            require(trimmedTarget.length in 3..120) { "Tujuan pembayaran wajib diisi" }
            require(trimmedRef.length in 3..80) { "Nomor referensi wajib diisi" }
            require(trimmedDate.length in 4..40) { "Tanggal pembayaran wajib diisi" }
            require(!proofBase64.isNullOrBlank()) { "Silakan pilih foto bukti transfer terlebih dahulu" }

            val depositRef = db.collection("deposits").document()
            val depositId = depositRef.id
            path = depositRef.path
            val proofRef = db.collection("depositProofs").document(depositId)
            val now = FieldValue.serverTimestamp()

            val batch = db.batch()
            batch.set(
                depositRef,
                mapOf(
                    "userId" to uid,
                    "memberCode" to profile.memberCode,
                    "playerName" to profile.fullName,
                    "amount" to amount,
                    "paymentTarget" to trimmedTarget,
                    "referenceNumber" to trimmedRef,
                    "paymentDate" to trimmedDate,
                    "status" to "pending",
                    "hasProof" to true,
                    "codeUsed" to false,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
            batch.set(
                proofRef,
                mapOf(
                    "depositId" to depositId,
                    "userId" to uid,
                    "imageBase64" to proofBase64,
                    "mimeType" to "image/jpeg",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchDepositProof(depositId: String): Result<DepositProof?> {
        val path = "depositProofs/$depositId"
        return try {
            requireUserId()
            val snap = db.collection("depositProofs").document(depositId).get().await()
            val proof = if (snap.exists()) {
                snap.toObject(DepositProof::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(proof)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun submitSixDigitCode(
        profile: UserProfile,
        confirmedDeposit: DepositRecord,
        digits: List<Int>
    ): Result<String> {
        var path = "submittedCodes"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId && uid == confirmedDeposit.userId)
            require(confirmedDeposit.status == "confirmed" && !confirmedDeposit.codeUsed) {
                "Setoran belum dikonfirmasi atau kuota kode sudah digunakan."
            }
            require(digits.size == 6 && digits.all { it in 0..9 }) {
                "Pilih tepat 6 digit angka antara 0 sampai 9."
            }
            val codeDisplay = digits.joinToString("")
            val longDigits = digits.map { it.toLong() }

            val codeRef = db.collection("submittedCodes").document()
            path = codeRef.path
            val depositRef = db.collection("deposits").document(confirmedDeposit.id)
            val balanceRef = db.collection("savingsBalances").document(uid)
            val now = FieldValue.serverTimestamp()

            val batch = db.batch()
            batch.update(
                depositRef,
                mapOf(
                    "codeUsed" to true,
                    "updatedAt" to now
                )
            )
            batch.update(
                balanceRef,
                mapOf(
                    "availableCodeSlots" to FieldValue.increment(-1L),
                    "updatedAt" to now
                )
            )
            batch.set(
                codeRef,
                mapOf(
                    "userId" to uid,
                    "memberCode" to profile.memberCode,
                    "playerName" to profile.fullName,
                    "depositId" to confirmedDeposit.id,
                    "digits" to longDigits,
                    "codeDisplay" to codeDisplay,
                    "submittedAt" to now
                )
            )
            batch.commit().await()
            Result.success(codeDisplay)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId)
                .update(mapOf("readStatus" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN MUTATIONS ---

    suspend fun verifyDeposit(
        adminProfile: UserProfile,
        deposit: DepositRecord,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val path = "deposits/${deposit.id}"
        return try {
            val adminUid = requireUserId()
            val cleanedNote = adminNote.trim().take(300).ifBlank {
                if (approve) "Terverifikasi pada mutasi pembayaran" else "Pembayaran tidak ditemukan pada mutasi"
            }
            val newStatus = if (approve) "confirmed" else "rejected"
            val now = FieldValue.serverTimestamp()

            val batch = db.batch()
            batch.update(
                db.collection("deposits").document(deposit.id),
                mapOf(
                    "status" to newStatus,
                    "adminNote" to cleanedNote,
                    "verifiedBy" to adminUid,
                    "verifiedAt" to now,
                    "updatedAt" to now
                )
            )
            if (approve) {
                batch.update(
                    db.collection("savingsBalances").document(deposit.userId),
                    mapOf(
                        "totalSavings" to FieldValue.increment(deposit.amount),
                        "confirmedDepositCount" to FieldValue.increment(1L),
                        "availableCodeSlots" to FieldValue.increment(1L),
                        "updatedAt" to now
                    )
                )
            }
            val notifRef = db.collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to deposit.userId,
                    "title" to if (approve) "Setoran Dikonfirmasi" else "Setoran Ditolak",
                    "message" to if (approve) {
                        "Setoran ${formatRupiah(deposit.amount)} (Ref: ${deposit.referenceNumber}) berhasil diverifikasi. 1 kuota RANDOM 6 aktif!"
                    } else {
                        "Setoran ${formatRupiah(deposit.amount)} ditolak: $cleanedNote"
                    },
                    "category" to "deposit",
                    "readStatus" to false,
                    "createdAt" to now
                )
            )
            val logRef = db.collection("auditLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to adminUid,
                    "actorName" to adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL },
                    "actorRole" to "admin",
                    "action" to if (approve) "CONFIRM_DEPOSIT" else "REJECT_DEPOSIT",
                    "targetCollection" to "deposits",
                    "targetId" to deposit.id,
                    "summary" to "${if (approve) "Konfirmasi" else "Tolak"} setoran ${deposit.memberCode} (${formatRupiah(deposit.amount)}) - $cleanedNote",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMemberAccountStatus(
        adminProfile: UserProfile,
        targetUser: UserProfile,
        newStatus: String
    ): Result<Unit> {
        val path = "users/${targetUser.userId}"
        return try {
            val adminUid = requireUserId()
            require(newStatus in listOf("active", "suspended"))
            val now = FieldValue.serverTimestamp()
            val batch = db.batch()
            batch.update(
                db.collection("users").document(targetUser.userId),
                mapOf("accountStatus" to newStatus, "updatedAt" to now)
            )
            batch.update(
                db.collection("members").document(targetUser.userId),
                mapOf("accountStatus" to newStatus, "updatedAt" to now)
            )
            val logRef = db.collection("auditLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to adminUid,
                    "actorName" to adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL },
                    "actorRole" to "admin",
                    "action" to "UPDATE_ACCOUNT_STATUS",
                    "targetCollection" to "users",
                    "targetId" to targetUser.userId,
                    "summary" to "Ubah status ${targetUser.memberCode} (${targetUser.fullName}) menjadi $newStatus",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordRandomDraw(
        adminProfile: UserProfile,
        digits: List<Int>,
        note: String
    ): Result<Unit> {
        var path = "randomHistory"
        return try {
            val adminUid = requireUserId()
            require(digits.size == 6 && digits.all { it in 0..9 })
            val codeDisplay = digits.joinToString("")
            val cleanNote = note.trim().take(200).ifBlank { "Sesi hiburan acak resmi Admin" }
            val now = FieldValue.serverTimestamp()
            val randomRef = db.collection("randomHistory").document()
            path = randomRef.path

            val batch = db.batch()
            batch.set(
                randomRef,
                mapOf(
                    "digits" to digits.map { it.toLong() },
                    "codeDisplay" to codeDisplay,
                    "generatedByUid" to adminUid,
                    "generatedByName" to adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL },
                    "note" to cleanNote,
                    "createdAt" to now
                )
            )
            val logRef = db.collection("auditLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to adminUid,
                    "actorName" to adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL },
                    "actorRole" to "admin",
                    "action" to "RANDOM_MACHINE_DRAW",
                    "targetCollection" to "randomHistory",
                    "targetId" to randomRef.id,
                    "summary" to "Mesin Random menghasilkan $codeDisplay ($cleanNote)",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveArisanSchedule(
        adminProfile: UserProfile,
        existingId: String?,
        member: MemberSummary,
        periodNumber: Long,
        turnOrder: Long,
        scheduledDate: String,
        payoutAmount: Long
    ): Result<Unit> {
        var path = "arisanSchedule"
        return try {
            val adminUid = requireUserId()
            require(periodNumber >= 1L && turnOrder >= 1L) { "Periode dan urutan minimal 1" }
            require(scheduledDate.trim().length in 4..40) { "Tanggal jadwal wajib diisi" }
            require(payoutAmount >= 0L) { "Nominal tidak valid" }

            val now = FieldValue.serverTimestamp()
            val docRef = if (existingId.isNullOrBlank()) {
                db.collection("arisanSchedule").document()
            } else {
                db.collection("arisanSchedule").document(existingId)
            }
            path = docRef.path
            val adminName = adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL }

            val batch = db.batch()
            if (existingId.isNullOrBlank()) {
                batch.set(
                    docRef,
                    mapOf(
                        "periodNumber" to periodNumber,
                        "userId" to member.userId,
                        "memberCode" to member.memberCode,
                        "playerName" to member.displayName,
                        "turnOrder" to turnOrder,
                        "scheduledDate" to scheduledDate.trim(),
                        "payoutAmount" to payoutAmount,
                        "hasReceived" to false,
                        "status" to "scheduled",
                        "updatedBy" to adminName,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                )
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "periodNumber" to periodNumber,
                        "userId" to member.userId,
                        "memberCode" to member.memberCode,
                        "playerName" to member.displayName,
                        "turnOrder" to turnOrder,
                        "scheduledDate" to scheduledDate.trim(),
                        "payoutAmount" to payoutAmount,
                        "updatedBy" to adminName,
                        "updatedAt" to now
                    )
                )
            }
            val logRef = db.collection("auditLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to adminUid,
                    "actorName" to adminName,
                    "actorRole" to "admin",
                    "action" to if (existingId.isNullOrBlank()) "CREATE_ARISAN_SCHEDULE" else "UPDATE_ARISAN_SCHEDULE",
                    "targetCollection" to "arisanSchedule",
                    "targetId" to docRef.id,
                    "summary" to "Jadwal arisan Periode #$periodNumber Urutan $turnOrder: ${member.displayName} (${member.memberCode}) - ${formatRupiah(payoutAmount)}",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteArisanSchedule(adminProfile: UserProfile, item: ArisanScheduleItem): Result<Unit> {
        val path = "arisanSchedule/${item.id}"
        return try {
            val adminUid = requireUserId()
            val now = FieldValue.serverTimestamp()
            val batch = db.batch()
            batch.delete(db.collection("arisanSchedule").document(item.id))
            val logRef = db.collection("auditLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to adminUid,
                    "actorName" to adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL },
                    "actorRole" to "admin",
                    "action" to "DELETE_ARISAN_SCHEDULE",
                    "targetCollection" to "arisanSchedule",
                    "targetId" to item.id,
                    "summary" to "Hapus jadwal arisan Periode #${item.periodNumber} (${item.playerName})",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun disburseArisan(
        adminProfile: UserProfile,
        schedule: ArisanScheduleItem,
        ewalletSummary: String,
        note: String
    ): Result<Unit> {
        val path = "withdrawals"
        return try {
            val adminUid = requireUserId()
            require(schedule.payoutAmount >= 1000L) { "Nominal pencairan minimal Rp 1.000" }
            require(!schedule.hasReceived) { "Giliran ini sudah dicairkan sebelumnya" }

            val now = FieldValue.serverTimestamp()
            val adminName = adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL }
            val cleanNote = note.trim().take(300).ifBlank { "Pencairan arisan Periode #${schedule.periodNumber}" }
            val walletDesc = ewalletSummary.trim().take(120).ifBlank { "Transfer E-Wallet Terdaftar" }

            val withdrawalRef = db.collection("withdrawals").document()
            val batch = db.batch()
            batch.set(
                withdrawalRef,
                mapOf(
                    "scheduleId" to schedule.id,
                    "recipientUserId" to schedule.userId,
                    "memberCode" to schedule.memberCode,
                    "recipientName" to schedule.playerName,
                    "amount" to schedule.payoutAmount,
                    "ewalletSummary" to walletDesc,
                    "disbursedBy" to adminUid,
                    "disbursedByName" to adminName,
                    "status" to "completed",
                    "note" to cleanNote,
                    "disbursedAt" to now,
                    "createdAt" to now
                )
            )
            batch.update(
                db.collection("arisanSchedule").document(schedule.id),
                mapOf(
                    "hasReceived" to true,
                    "status" to "disbursed",
                    "updatedBy" to adminName,
                    "updatedAt" to now
                )
            )
            val notifRef = db.collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to schedule.userId,
                    "title" to "Pencairan Arisan Selesai",
                    "message" to "Dana arisan sebesar ${formatRupiah(schedule.payoutAmount)} telah dicairkan ke $walletDesc.",
                    "category" to "withdrawal",
                    "readStatus" to false,
                    "createdAt" to now
                )
            )
            val logRef = db.collection("auditLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to adminUid,
                    "actorName" to adminName,
                    "actorRole" to "admin",
                    "action" to "DISBURSE_ARISAN",
                    "targetCollection" to "withdrawals",
                    "targetId" to withdrawalRef.id,
                    "summary" to "Pencairan ${formatRupiah(schedule.payoutAmount)} kepada ${schedule.playerName} (${schedule.memberCode})",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAnnouncement(
        adminProfile: UserProfile,
        existing: AnnouncementItem?,
        title: String,
        recipient: MemberSummary,
        payoutAmount: Long,
        announcementDate: String,
        payoutStatus: String,
        notes: String,
        publishNow: Boolean,
        correctionReason: String
    ): Result<Unit> {
        var path = "announcements"
        return try {
            val adminUid = requireUserId()
            val adminName = adminProfile.fullName.ifBlank { AppConstants.PRIMARY_ADMIN_EMAIL }
            val cleanTitle = title.trim()
            val cleanDate = announcementDate.trim()
            val cleanNotes = notes.trim().take(500)
            require(cleanTitle.length in 2..120) { "Judul pengumuman minimal 2 karakter" }
            require(cleanDate.length in 4..40) { "Tanggal pengumuman wajib diisi" }
            require(payoutStatus in AppConstants.PAYOUT_STATUSES) { "Status pencairan tidak valid" }
            require(payoutAmount >= 0L) { "Nominal pencairan tidak valid" }

            val now = FieldValue.serverTimestamp()
            val docRef = if (existing == null) {
                db.collection("announcements").document()
            } else {
                db.collection("announcements").document(existing.id)
            }
            path = docRef.path

            val targetStatus = if (publishNow) "published" else "draft"
            val isCorrection = existing != null && (existing.status == "published" || existing.hasCorrection)
            val updatedRevisions = if (isCorrection && existing != null) {
                val reasonText = correctionReason.trim().ifBlank { "Pembaruan data pengumuman" }
                val entry = "[${nowTimeString()}] Koreksi oleh $adminName: Penerima ${existing.recipientName} (${existing.memberCode}) / ${formatRupiah(existing.payoutAmount)} -> ${recipient.displayName} (${recipient.memberCode}) / ${formatRupiah(payoutAmount)} [$payoutStatus] ($reasonText)"
                (existing.revisions + entry).takeLast(20)
            } else {
                existing?.revisions ?: emptyList()
            }
            val newCorrectionCount = if (isCorrection && existing != null) existing.correctionCount + 1L else (existing?.correctionCount ?: 0L)

            val batch = db.batch()
            if (existing == null) {
                val payload = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "recipientUserId" to recipient.userId,
                    "recipientName" to recipient.displayName,
                    "memberCode" to recipient.memberCode,
                    "payoutAmount" to payoutAmount,
                    "announcementDate" to cleanDate,
                    "payoutStatus" to payoutStatus,
                    "notes" to cleanNotes,
                    "status" to targetStatus,
                    "hasCorrection" to false,
                    "correctionCount" to 0L,
                    "revisions" to emptyList<String>(),
                    "createdBy" to adminUid,
                    "createdAt" to now,
                    "updatedAt" to now
                )
                if (publishNow) {
                    payload["publishedAt"] = now
                }
                batch.set(docRef, payload)
            } else {
                val payload = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "recipientUserId" to recipient.userId,
                    "recipientName" to recipient.displayName,
                    "memberCode" to recipient.memberCode,
                    "payoutAmount" to payoutAmount,
                    "announcementDate" to cleanDate,
                    "payoutStatus" to payoutStatus,
                    "notes" to cleanNotes,
                    "status" to targetStatus,
                    "hasCorrection" to isCorrection,
                    "correctionCount" to newCorrectionCount,
                    "revisions" to updatedRevisions,
                    "updatedAt" to now
                )
                if (publishNow && existing.publishedAt == null) {
                    payload["publishedAt"] = now
                }
                batch.update(docRef, payload)
            }

            if (publishNow) {
                val notifRef = db.collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "userId" to recipient.userId,
                        "title" to if (isCorrection) "Koreksi Pengumuman Arisan" else "Pengumuman Arisan Baru",
                        "message" to "$cleanTitle — Penerima: ${recipient.displayName} (${recipient.memberCode}), Nominal: ${formatRupiah(payoutAmount)} ($payoutStatus).",
                        "category" to "announcement",
                        "readStatus" to false,
                        "createdAt" to now
                    )
                )
            }

            val logRef = db.collection("auditLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "actorUid" to adminUid,
                    "actorName" to adminName,
                    "actorRole" to "admin",
                    "action" to when {
                        isCorrection -> "CORRECT_ANNOUNCEMENT"
                        publishNow -> "PUBLISH_ANNOUNCEMENT"
                        else -> "SAVE_ANNOUNCEMENT_DRAFT"
                    },
                    "targetCollection" to "announcements",
                    "targetId" to docRef.id,
                    "summary" to "${if (isCorrection) "Koreksi" else if (publishNow) "Publikasi" else "Draft"} pengumuman '$cleanTitle' untuk ${recipient.displayName} (${formatRupiah(payoutAmount)})",
                    "createdAt" to now
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
