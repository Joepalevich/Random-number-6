package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnnouncementItem
import com.example.data.AppConstants
import com.example.data.AppNotification
import com.example.data.ArisanScheduleItem
import com.example.data.AuditLogEntry
import com.example.data.DepositProof
import com.example.data.DepositRecord
import com.example.data.EwalletAccount
import com.example.data.MemberSummary
import com.example.data.Random6Repository
import com.example.data.RandomHistoryEntry
import com.example.data.SavingsBalance
import com.example.data.SubmittedCode
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WithdrawalRecord
import com.example.data.unwrapFirestoreRootError
import java.security.SecureRandom
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private fun <T> Flow<T>.toUiStateFlow(
    scope: kotlinx.coroutines.CoroutineScope,
    fallbackMessage: String
): StateFlow<UiState<T>> =
    this.map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreRootError(error)
            emit(UiState.Error(root.localizedMessage ?: fallbackMessage))
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

class PlayerViewModel(
    private val repository: Random6Repository,
    val currentUserId: String
) : ViewModel() {

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeMyUserProfile(currentUserId)
            .toUiStateFlow(viewModelScope, "Gagal memuat profil akun")

    val ewalletAccount: StateFlow<UiState<EwalletAccount?>> =
        repository.observeMyEwallet(currentUserId)
            .toUiStateFlow(viewModelScope, "Gagal memuat informasi e-wallet")

    val savingsBalance: StateFlow<UiState<SavingsBalance?>> =
        repository.observeMySavingsBalance(currentUserId)
            .toUiStateFlow(viewModelScope, "Gagal memuat saldo tabungan")

    val deposits: StateFlow<UiState<List<DepositRecord>>> =
        repository.observeMyDeposits(currentUserId)
            .toUiStateFlow(viewModelScope, "Gagal memuat daftar setoran")

    val submittedCodes: StateFlow<UiState<List<SubmittedCode>>> =
        repository.observeMySubmittedCodes(currentUserId)
            .toUiStateFlow(viewModelScope, "Gagal memuat riwayat kode")

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        repository.observeMyNotifications(currentUserId)
            .toUiStateFlow(viewModelScope, "Gagal memuat notifikasi")

    val announcements: StateFlow<UiState<List<AnnouncementItem>>> =
        repository.observePublishedAnnouncements()
            .toUiStateFlow(viewModelScope, "Gagal memuat pengumuman")

    val arisanSchedule: StateFlow<UiState<List<ArisanScheduleItem>>> =
        repository.observeArisanSchedule()
            .toUiStateFlow(viewModelScope, "Gagal memuat jadwal arisan")

    val randomHistory: StateFlow<UiState<List<RandomHistoryEntry>>> =
        repository.observeRandomHistory()
            .toUiStateFlow(viewModelScope, "Gagal memuat riwayat mesin random")

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun completeOnboarding(
        fullName: String,
        phone: String,
        username: String,
        ewalletType: String,
        ewalletNumber: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.completePlayerOnboarding(
                fullName = fullName,
                phone = phone,
                username = username,
                ewalletType = ewalletType,
                ewalletNumber = ewalletNumber
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Profil dan akun e-wallet berhasil disimpan"
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal menyimpan profil"
            }
        }
    }

    fun updateProfile(
        fullName: String,
        phone: String,
        username: String,
        ewalletType: String,
        ewalletNumber: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updatePlayerProfile(
                fullName = fullName,
                phone = phone,
                username = username,
                ewalletType = ewalletType,
                ewalletNumber = ewalletNumber
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Profil dan e-wallet berhasil diperbarui"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal memperbarui profil"
            }
        }
    }

    fun submitDeposit(
        profile: UserProfile,
        amount: Long,
        paymentTarget: String,
        referenceNumber: String,
        paymentDate: String,
        proofBase64: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitDeposit(
                profile = profile,
                amount = amount,
                paymentTarget = paymentTarget,
                referenceNumber = referenceNumber,
                paymentDate = paymentDate,
                proofBase64 = proofBase64
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Setoran dikirim dan menunggu konfirmasi Admin"
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal mengirim setoran"
            }
        }
    }

    fun submitSixDigitCode(
        profile: UserProfile,
        confirmedDeposit: DepositRecord,
        digits: List<Int>,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitSixDigitCode(profile, confirmedDeposit, digits)
            _isBusy.value = false
            res.onSuccess { code ->
                _actionMessage.value = "Kode $code berhasil disimpan!"
                onSuccess(code)
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal mengirim kode 6 digit"
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }
}

class AdminViewModel(
    private val repository: Random6Repository,
    val currentUserId: String
) : ViewModel() {

    private val secureRandom = SecureRandom()

    val allUsers: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsers().toUiStateFlow(viewModelScope, "Gagal memuat data Player")

    val allMembers: StateFlow<UiState<List<MemberSummary>>> =
        repository.observeMembers().toUiStateFlow(viewModelScope, "Gagal memuat direktori anggota")

    val allEwallets: StateFlow<UiState<List<EwalletAccount>>> =
        repository.observeAllEwallets().toUiStateFlow(viewModelScope, "Gagal memuat akun e-wallet")

    val allDeposits: StateFlow<UiState<List<DepositRecord>>> =
        repository.observeAllDeposits().toUiStateFlow(viewModelScope, "Gagal memuat data setoran")

    val allSubmittedCodes: StateFlow<UiState<List<SubmittedCode>>> =
        repository.observeAllSubmittedCodes().toUiStateFlow(viewModelScope, "Gagal memuat data angka Player")

    val allSavingsBalances: StateFlow<UiState<List<SavingsBalance>>> =
        repository.observeAllSavingsBalances().toUiStateFlow(viewModelScope, "Gagal memuat saldo tabungan")

    val arisanSchedule: StateFlow<UiState<List<ArisanScheduleItem>>> =
        repository.observeArisanSchedule().toUiStateFlow(viewModelScope, "Gagal memuat jadwal arisan")

    val allAnnouncements: StateFlow<UiState<List<AnnouncementItem>>> =
        repository.observeAllAnnouncements().toUiStateFlow(viewModelScope, "Gagal memuat pengumuman")

    val allWithdrawals: StateFlow<UiState<List<WithdrawalRecord>>> =
        repository.observeAllWithdrawals().toUiStateFlow(viewModelScope, "Gagal memuat data pencairan")

    val randomHistory: StateFlow<UiState<List<RandomHistoryEntry>>> =
        repository.observeRandomHistory().toUiStateFlow(viewModelScope, "Gagal memuat riwayat random")

    val auditLogs: StateFlow<UiState<List<AuditLogEntry>>> =
        repository.observeAuditLogs().toUiStateFlow(viewModelScope, "Gagal memuat audit log")

    private val _rollingDigits = MutableStateFlow(listOf(0, 0, 0, 0, 0, 0))
    val rollingDigits: StateFlow<List<Int>> = _rollingDigits.asStateFlow()

    private val _isRolling = MutableStateFlow(false)
    val isRolling: StateFlow<Boolean> = _isRolling.asStateFlow()

    private val _loadedProof = MutableStateFlow<DepositProof?>(null)
    val loadedProof: StateFlow<DepositProof?> = _loadedProof.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun clearLoadedProof() {
        _loadedProof.value = null
    }

    fun loadDepositProof(depositId: String) {
        viewModelScope.launch {
            _loadedProof.value = null
            val res = repository.fetchDepositProof(depositId)
            res.onSuccess { proof ->
                _loadedProof.value = proof
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal memuat bukti transfer"
            }
        }
    }

    fun verifyDeposit(
        adminProfile: UserProfile,
        deposit: DepositRecord,
        approve: Boolean,
        adminNote: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.verifyDeposit(adminProfile, deposit, approve, adminNote)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = if (approve) {
                    "Setoran ${deposit.memberCode} dikonfirmasi & saldo diperbarui"
                } else {
                    "Setoran ${deposit.memberCode} ditolak"
                }
                onDone()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal memverifikasi setoran"
            }
        }
    }

    fun toggleMemberStatus(adminProfile: UserProfile, target: UserProfile) {
        val nextStatus = if (target.accountStatus == "active") "suspended" else "active"
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.toggleMemberAccountStatus(adminProfile, target, nextStatus)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Status akun ${target.fullName} diubah menjadi $nextStatus"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal mengubah status akun"
            }
        }
    }

    fun startRandomMachine(adminProfile: UserProfile, note: String) {
        if (_isRolling.value) return
        viewModelScope.launch {
            _isRolling.value = true
            // Transparent rolling animation before settling on SecureRandom final draw
            repeat(14) { step ->
                _rollingDigits.value = List(6) { secureRandom.nextInt(10) }
                delay(55L + (step * 8L))
            }
            val finalDigits = List(6) { secureRandom.nextInt(10) }
            _rollingDigits.value = finalDigits
            _isRolling.value = false

            val res = repository.recordRandomDraw(adminProfile, finalDigits, note)
            res.onSuccess {
                _actionMessage.value = "Hasil Mesin Random ${finalDigits.joinToString("")} tersimpan"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal menyimpan riwayat pengacakan"
            }
        }
    }

    fun saveArisanSchedule(
        adminProfile: UserProfile,
        existingId: String?,
        member: MemberSummary,
        periodNumber: Long,
        turnOrder: Long,
        scheduledDate: String,
        payoutAmount: Long,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveArisanSchedule(
                adminProfile = adminProfile,
                existingId = existingId,
                member = member,
                periodNumber = periodNumber,
                turnOrder = turnOrder,
                scheduledDate = scheduledDate,
                payoutAmount = payoutAmount
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Jadwal arisan berhasil disimpan & tercatat di audit log"
                onDone()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal menyimpan jadwal arisan"
            }
        }
    }

    fun deleteArisanSchedule(adminProfile: UserProfile, item: ArisanScheduleItem) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteArisanSchedule(adminProfile, item)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Jadwal arisan dihapus"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal menghapus jadwal"
            }
        }
    }

    fun disburseArisan(
        adminProfile: UserProfile,
        schedule: ArisanScheduleItem,
        ewalletSummary: String,
        note: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.disburseArisan(adminProfile, schedule, ewalletSummary, note)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Pencairan arisan untuk ${schedule.playerName} berhasil dicatat"
                onDone()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal mencatat pencairan"
            }
        }
    }

    fun saveAnnouncement(
        adminProfile: UserProfile,
        existing: AnnouncementItem?,
        title: String,
        recipient: MemberSummary,
        payoutAmount: Long,
        announcementDate: String,
        payoutStatus: String,
        notes: String,
        publishNow: Boolean,
        correctionReason: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveAnnouncement(
                adminProfile = adminProfile,
                existing = existing,
                title = title,
                recipient = recipient,
                payoutAmount = payoutAmount,
                announcementDate = announcementDate,
                payoutStatus = payoutStatus,
                notes = notes,
                publishNow = publishNow,
                correctionReason = correctionReason
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = if (publishNow) {
                    "Pengumuman dipublikasikan ke seluruh Player"
                } else {
                    "Draft pengumuman berhasil disimpan"
                }
                onDone()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal menyimpan pengumuman"
            }
        }
    }

    fun isPrimaryAdminEmail(email: String?): Boolean =
        email.equals(AppConstants.PRIMARY_ADMIN_EMAIL, ignoreCase = true)
}
