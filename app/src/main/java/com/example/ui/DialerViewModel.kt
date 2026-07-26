package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.DialerRepository
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ActiveCallState {
    object Idle : ActiveCallState()
    data class Incoming(val name: String, val phone: String, val spamRisk: Int = 0) : ActiveCallState()
    data class Ongoing(
        val name: String,
        val phone: String,
        val simSlot: Int,
        val startTimeMs: Long,
        val isMuted: Boolean = false,
        val isSpeaker: Boolean = false,
        val isOnHold: Boolean = false,
        val isRecording: Boolean = false,
        val callNote: String = ""
    ) : ActiveCallState()
    data class PostCallSummary(
        val name: String,
        val phone: String,
        val durationSeconds: Int,
        val summaryText: String,
        val actionItems: String
    ) : ActiveCallState()
}

class DialerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DialerRepository = DialerRepository(NovaDatabase.getDatabase(application))

    // T9 Dialpad State
    private val _dialDigits = MutableStateFlow("")
    val dialDigits: StateFlow<String> = _dialDigits.asStateFlow()

    private val _selectedSimSlot = MutableStateFlow(1) // 1 or 2
    val selectedSimSlot: StateFlow<Int> = _selectedSimSlot.asStateFlow()

    private val _countryCode = MutableStateFlow("+1")
    val countryCode: StateFlow<String> = _countryCode.asStateFlow()

    // Privacy & Lock State
    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _vaultPin = MutableStateFlow("1234")
    val vaultPin: StateFlow<String> = _vaultPin.asStateFlow()

    // Theme Mode
    private val _themeMode = MutableStateFlow(AppThemeMode.SLEEK_INTERFACE)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    // Active Call Simulation State
    private val _activeCallState = MutableStateFlow<ActiveCallState>(ActiveCallState.Idle)
    val activeCallState: StateFlow<ActiveCallState> = _activeCallState.asStateFlow()

    // Database Flows
    val allContacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteContacts: StateFlow<List<ContactEntity>> = repository.favoriteContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenContacts: StateFlow<List<ContactEntity>> = repository.hiddenContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCallLogs: StateFlow<List<CallLogEntity>> = repository.allCallLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pinnedCallLogs: StateFlow<List<CallLogEntity>> = repository.pinnedCallLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spamReports: StateFlow<List<SpamReportEntity>> = repository.spamReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedList: StateFlow<List<SpamReportEntity>> = repository.blockedList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingReminders: StateFlow<List<CallReminderEntity>> = repository.pendingReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // T9 Matched Contacts
    val t9SearchResults: StateFlow<List<ContactEntity>> = combine(_dialDigits, allContacts) { digits, contacts ->
        if (digits.isBlank()) emptyList()
        else repository.searchT9(digits, contacts)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Toast / Message Notice
    private val _noticeMessage = MutableStateFlow<String?>(null)
    val noticeMessage: StateFlow<String?> = _noticeMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun clearNotice() {
        _noticeMessage.value = null
    }

    fun showNotice(msg: String) {
        _noticeMessage.value = msg
    }

    // Dialpad Functions
    fun appendDigit(digit: String) {
        _dialDigits.value += digit
    }

    fun deleteDigit() {
        if (_dialDigits.value.isNotEmpty()) {
            _dialDigits.value = _dialDigits.value.dropLast(1)
        }
    }

    fun clearDigits() {
        _dialDigits.value = ""
    }

    fun setDigits(digits: String) {
        _dialDigits.value = digits
    }

    fun setSelectedSimSlot(sim: Int) {
        _selectedSimSlot.value = sim
    }

    fun setCountryCode(code: String) {
        _countryCode.value = code
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
    }

    // Call Actions
    fun initiateCall(number: String, simSlot: Int = _selectedSimSlot.value) {
        viewModelScope.launch {
            val contact = allContacts.value.firstOrNull { it.phoneNumber == number }
            val callerName = contact?.name ?: if (number.isBlank()) "Unknown" else number

            // Record outgoing call log
            val logId = repository.insertCallLog(
                CallLogEntity(
                    contactId = contact?.id,
                    callerName = callerName,
                    phoneNumber = number,
                    callType = CallType.OUTGOING,
                    simSlot = simSlot
                )
            )

            // Transition to Ongoing Call Screen
            _activeCallState.value = ActiveCallState.Ongoing(
                name = callerName,
                phone = number,
                simSlot = simSlot,
                startTimeMs = System.currentTimeMillis()
            )
            _dialDigits.value = ""
        }
    }

    fun simulateIncomingCall(number: String = "+1 800-555-9821", name: String = "Incoming Call") {
        viewModelScope.launch {
            val spamInfo = repository.analyzeSpamRisk(number)
            _activeCallState.value = ActiveCallState.Incoming(
                name = if (name == "Incoming Call") (spamInfo.label.ifBlank { "Unknown" }) else name,
                phone = number,
                spamRisk = spamInfo.riskScore
            )
        }
    }

    fun answerIncomingCall() {
        val current = _activeCallState.value
        if (current is ActiveCallState.Incoming) {
            _activeCallState.value = ActiveCallState.Ongoing(
                name = current.name,
                phone = current.phone,
                simSlot = 1,
                startTimeMs = System.currentTimeMillis()
            )
        }
    }

    fun rejectIncomingCall(replySms: String? = null) {
        val current = _activeCallState.value
        if (current is ActiveCallState.Incoming) {
            viewModelScope.launch {
                repository.insertCallLog(
                    CallLogEntity(
                        callerName = current.name,
                        phoneNumber = current.phone,
                        callType = CallType.REJECTED,
                        callNote = replySms ?: "Call rejected"
                    )
                )
            }
            _activeCallState.value = ActiveCallState.Idle
            if (replySms != null) {
                showNotice("Quick Reply sent: \"$replySms\"")
            }
        }
    }

    fun endOngoingCall() {
        val current = _activeCallState.value
        if (current is ActiveCallState.Ongoing) {
            val durationSec = ((System.currentTimeMillis() - current.startTimeMs) / 1000).toInt()
            viewModelScope.launch {
                val (summary, actions) = repository.generateCallSummary(
                    callerName = current.name,
                    phoneNumber = current.phone,
                    durationSeconds = durationSec,
                    callNote = current.callNote
                )

                // Save call log
                repository.insertCallLog(
                    CallLogEntity(
                        callerName = current.name,
                        phoneNumber = current.phone,
                        callType = CallType.INCOMING,
                        durationSeconds = durationSec,
                        simSlot = current.simSlot,
                        callNote = current.callNote,
                        aiSummary = summary,
                        actionItems = actions
                    )
                )

                _activeCallState.value = ActiveCallState.PostCallSummary(
                    name = current.name,
                    phone = current.phone,
                    durationSeconds = durationSec,
                    summaryText = summary,
                    actionItems = actions
                )
            }
        }
    }

    fun dismissPostCallSummary() {
        _activeCallState.value = ActiveCallState.Idle
    }

    fun toggleMute() {
        val current = _activeCallState.value
        if (current is ActiveCallState.Ongoing) {
            _activeCallState.value = current.copy(isMuted = !current.isMuted)
        }
    }

    fun toggleSpeaker() {
        val current = _activeCallState.value
        if (current is ActiveCallState.Ongoing) {
            _activeCallState.value = current.copy(isSpeaker = !current.isSpeaker)
        }
    }

    fun toggleHold() {
        val current = _activeCallState.value
        if (current is ActiveCallState.Ongoing) {
            _activeCallState.value = current.copy(isOnHold = !current.isOnHold)
        }
    }

    fun toggleRecord() {
        val current = _activeCallState.value
        if (current is ActiveCallState.Ongoing) {
            _activeCallState.value = current.copy(isRecording = !current.isRecording)
            val status = if (!current.isRecording) "Recording Started" else "Recording Saved"
            showNotice(status)
        }
    }

    fun updateOngoingCallNote(note: String) {
        val current = _activeCallState.value
        if (current is ActiveCallState.Ongoing) {
            _activeCallState.value = current.copy(callNote = note)
        }
    }

    // Contact Operations
    fun saveContact(contact: ContactEntity) {
        viewModelScope.launch {
            repository.insertContact(contact)
            showNotice("Saved contact: ${contact.name}")
        }
    }

    fun deleteContact(contact: ContactEntity) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            showNotice("Deleted contact: ${contact.name}")
        }
    }

    fun toggleFavorite(contact: ContactEntity) {
        viewModelScope.launch {
            repository.updateContact(contact.copy(isFavorite = !contact.isFavorite))
        }
    }

    fun toggleHideContact(contact: ContactEntity) {
        viewModelScope.launch {
            repository.updateContact(contact.copy(isHidden = !contact.isHidden))
            val stateText = if (!contact.isHidden) "Moved to Private Vault" else "Restored to Contacts"
            showNotice("$stateText: ${contact.name}")
        }
    }

    // Call Log Operations
    fun togglePinCallLog(log: CallLogEntity) {
        viewModelScope.launch {
            repository.updateCallLog(log.copy(isPinned = !log.isPinned))
        }
    }

    fun deleteCallLog(log: CallLogEntity) {
        viewModelScope.launch {
            repository.deleteCallLogs(listOf(log.id))
            showNotice("Call log deleted")
        }
    }

    // Spam Operations
    fun reportSpam(phone: String, label: String, category: String) {
        viewModelScope.launch {
            repository.insertSpamReport(
                SpamReportEntity(
                    phoneNumber = phone,
                    label = label,
                    riskScore = 95,
                    category = category,
                    isBlocked = true
                )
            )
            showNotice("Reported and blocked $phone ($category)")
        }
    }

    fun unblockSpam(report: SpamReportEntity) {
        viewModelScope.launch {
            repository.deleteSpamReport(report.id)
            showNotice("Unblocked ${report.phoneNumber}")
        }
    }

    // Reminder Operations
    fun createReminder(name: String, phone: String, note: String, timeMs: Long) {
        viewModelScope.launch {
            repository.insertReminder(
                CallReminderEntity(
                    contactName = name,
                    phoneNumber = phone,
                    note = note,
                    reminderTimeMs = timeMs
                )
            )
            showNotice("Call reminder scheduled for $name")
        }
    }

    fun markReminderCompleted(id: Long) {
        viewModelScope.launch {
            repository.markReminderCompleted(id)
        }
    }

    // Privacy Vault Lock
    fun verifyVaultPin(enteredPin: String): Boolean {
        if (enteredPin == _vaultPin.value) {
            _isVaultUnlocked.value = true
            return true
        }
        return false
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    fun updateVaultPin(newPin: String) {
        _vaultPin.value = newPin
        showNotice("Vault PIN updated")
    }
}
