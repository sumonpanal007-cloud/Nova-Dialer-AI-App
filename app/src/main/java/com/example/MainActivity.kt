package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.local.ContactEntity
import com.example.ui.ActiveCallState
import com.example.ui.DialerViewModel
import com.example.ui.components.*
import com.example.ui.navigation.Screen
import com.example.ui.screens.*
import com.example.ui.theme.NovaDialerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: DialerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val noticeMessage by viewModel.noticeMessage.collectAsState()
            val activeCallState by viewModel.activeCallState.collectAsState()

            var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

            // ViewModel States
            val dialDigits by viewModel.dialDigits.collectAsState()
            val selectedSimSlot by viewModel.selectedSimSlot.collectAsState()
            val countryCode by viewModel.countryCode.collectAsState()
            val t9Results by viewModel.t9SearchResults.collectAsState()

            val favoriteContacts by viewModel.favoriteContacts.collectAsState()
            val allContacts by viewModel.allContacts.collectAsState()
            val hiddenContacts by viewModel.hiddenContacts.collectAsState()

            val allCallLogs by viewModel.allCallLogs.collectAsState()
            val pinnedCallLogs by viewModel.pinnedCallLogs.collectAsState()

            val blockedList by viewModel.blockedList.collectAsState()
            val pendingReminders by viewModel.pendingReminders.collectAsState()
            val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsState()

            // Modals and Dialog States
            var contactToDetail by remember { mutableStateOf<ContactEntity?>(null) }
            var contactToEdit by remember { mutableStateOf<ContactEntity?>(null) }
            var showAddEditModal by remember { mutableStateOf(false) }
            var showVoiceDialModal by remember { mutableStateOf(false) }
            var contactToShareQr by remember { mutableStateOf<ContactEntity?>(null) }

            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(noticeMessage) {
                noticeMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearNotice()
                }
            }

            NovaDialerTheme(themeMode = themeMode) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (activeCallState is ActiveCallState.Idle) {
                            NovaBottomBar(
                                currentRoute = currentScreen.route,
                                onNavigate = { screen -> currentScreen = screen }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Main Navigation Screen Switching
                        when (currentScreen) {
                            Screen.Home -> HomeScreen(
                                favoriteContacts = favoriteContacts,
                                recentCallLogs = allCallLogs,
                                pendingReminders = pendingReminders,
                                onInitiateCall = { phone -> viewModel.initiateCall(phone) },
                                onSimulateIncomingCall = { viewModel.simulateIncomingCall() },
                                onVoiceDialClick = { showVoiceDialModal = true },
                                onNavigateToVault = { currentScreen = Screen.Vault },
                                onNavigateToSettings = { currentScreen = Screen.Settings },
                                onNavigateToAnalytics = { currentScreen = Screen.Analytics },
                                onCompleteReminder = { id -> viewModel.markReminderCompleted(id) }
                            )

                            Screen.DialPad -> DialPadScreen(
                                digits = dialDigits,
                                selectedSimSlot = selectedSimSlot,
                                countryCode = countryCode,
                                searchResults = t9Results,
                                onDigitClick = { digit -> viewModel.appendDigit(digit) },
                                onDeleteClick = { viewModel.deleteDigit() },
                                onClearDigits = { viewModel.clearDigits() },
                                onCallClick = { sim -> viewModel.initiateCall(dialDigits, sim) },
                                onSimSlotChange = { sim -> viewModel.setSelectedSimSlot(sim) },
                                onCountryCodeChange = { code -> viewModel.setCountryCode(code) },
                                onVoiceDialClick = { showVoiceDialModal = true },
                                onAddContactClick = {
                                    contactToEdit = null
                                    showAddEditModal = true
                                },
                                onContactSelect = { contact -> viewModel.initiateCall(contact.phoneNumber) }
                            )

                            Screen.Contacts -> ContactsScreen(
                                contacts = allContacts,
                                onAddContactClick = {
                                    contactToEdit = null
                                    showAddEditModal = true
                                },
                                onContactClick = { contact -> contactToDetail = contact },
                                onCallContact = { contact -> viewModel.initiateCall(contact.phoneNumber) },
                                onSmsContact = { contact -> viewModel.showNotice("Opening SMS for ${contact.name}") },
                                onFavoriteToggle = { contact -> viewModel.toggleFavorite(contact) },
                                onQrShareClick = { contact -> contactToShareQr = contact },
                                onMergeDuplicatesClick = { viewModel.showNotice("No duplicate contacts found!") }
                            )

                            Screen.History -> CallHistoryScreen(
                                callLogs = allCallLogs,
                                pinnedCallLogs = pinnedCallLogs,
                                onInitiateCall = { phone -> viewModel.initiateCall(phone) },
                                onPinToggle = { log -> viewModel.togglePinCallLog(log) },
                                onDeleteLog = { log -> viewModel.deleteCallLog(log) }
                            )

                            Screen.Spam -> SpamProtectionScreen(
                                blockedList = blockedList,
                                onReportSpam = { phone, label, cat -> viewModel.reportSpam(phone, label, cat) },
                                onUnblockSpam = { report -> viewModel.unblockSpam(report) }
                            )

                            Screen.Analytics -> AnalyticsScreen(
                                callLogs = allCallLogs
                            )

                            Screen.Vault -> PrivacyVaultScreen(
                                isUnlocked = isVaultUnlocked,
                                hiddenContacts = hiddenContacts,
                                onVerifyPin = { pin -> viewModel.verifyVaultPin(pin) },
                                onLockVault = { viewModel.lockVault() },
                                onRestoreContact = { contact -> viewModel.toggleHideContact(contact) },
                                onUpdatePin = { newPin -> viewModel.updateVaultPin(newPin) }
                            )

                            Screen.Settings -> SettingsScreen(
                                currentThemeMode = themeMode,
                                onThemeChange = { mode -> viewModel.setThemeMode(mode) },
                                onShowNotice = { msg -> viewModel.showNotice(msg) }
                            )
                        }

                        // Active Call Overlays
                        when (val state = activeCallState) {
                            is ActiveCallState.Incoming -> IncomingCallOverlay(
                                callerName = state.name,
                                phoneNumber = state.phone,
                                spamRiskScore = state.spamRisk,
                                onAnswer = { viewModel.answerIncomingCall() },
                                onReject = { sms -> viewModel.rejectIncomingCall(sms) }
                            )

                            is ActiveCallState.Ongoing -> OngoingCallScreen(
                                callerName = state.name,
                                phoneNumber = state.phone,
                                simSlot = state.simSlot,
                                startTimeMs = state.startTimeMs,
                                isMuted = state.isMuted,
                                isSpeaker = state.isSpeaker,
                                isOnHold = state.isOnHold,
                                isRecording = state.isRecording,
                                callNote = state.callNote,
                                onToggleMute = { viewModel.toggleMute() },
                                onToggleSpeaker = { viewModel.toggleSpeaker() },
                                onToggleHold = { viewModel.toggleHold() },
                                onToggleRecord = { viewModel.toggleRecord() },
                                onNoteChange = { note -> viewModel.updateOngoingCallNote(note) },
                                onEndCall = { viewModel.endOngoingCall() }
                            )

                            is ActiveCallState.PostCallSummary -> PostCallSummaryDialog(
                                callerName = state.name,
                                phoneNumber = state.phone,
                                durationSeconds = state.durationSeconds,
                                summaryText = state.summaryText,
                                actionItemsText = state.actionItems,
                                onDismiss = { viewModel.dismissPostCallSummary() },
                                onCreateReminder = {
                                    viewModel.createReminder(
                                        name = state.name,
                                        phone = state.phone,
                                        note = "Follow up regarding recent call summary",
                                        timeMs = System.currentTimeMillis() + 3600000L
                                    )
                                    viewModel.dismissPostCallSummary()
                                }
                            )

                            is ActiveCallState.Idle -> { /* Idle */ }
                        }

                        // Contact Detail Dialog
                        contactToDetail?.let { contact ->
                            ContactDetailDialog(
                                contact = contact,
                                onDismiss = { contactToDetail = null },
                                onCallClick = {
                                    viewModel.initiateCall(contact.phoneNumber)
                                    contactToDetail = null
                                },
                                onSmsClick = {
                                    viewModel.showNotice("Opening SMS for ${contact.name}")
                                    contactToDetail = null
                                },
                                onFavoriteToggle = { viewModel.toggleFavorite(contact) },
                                onHideToVaultToggle = {
                                    viewModel.toggleHideContact(contact)
                                    contactToDetail = null
                                },
                                onShareQr = {
                                    contactToShareQr = contact
                                    contactToDetail = null
                                },
                                onEditClick = {
                                    contactToEdit = contact
                                    showAddEditModal = true
                                    contactToDetail = null
                                },
                                onDeleteClick = { viewModel.deleteContact(contact) }
                            )
                        }

                        // Add / Edit Contact Sheet
                        if (showAddEditModal) {
                            AddEditContactModal(
                                contactToEdit = contactToEdit,
                                initialPhoneNumber = dialDigits,
                                onDismiss = { showAddEditModal = false },
                                onSave = { contact -> viewModel.saveContact(contact) }
                            )
                        }

                        // Voice Dial Dialog
                        if (showVoiceDialModal) {
                            VoiceDialDialog(
                                onDismiss = { showVoiceDialModal = false },
                                onVoiceMatch = { phone -> viewModel.initiateCall(phone) }
                            )
                        }

                        // QR Share Dialog
                        contactToShareQr?.let { contact ->
                            QrContactShareDialog(
                                contact = contact,
                                onDismiss = { contactToShareQr = null }
                            )
                        }
                    }
                }
            }
        }
    }
}
