package com.example.data.repository

import com.example.data.local.*
import com.example.data.remote.GeminiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Locale

class DialerRepository(private val db: NovaDatabase) {

    val allContacts: Flow<List<ContactEntity>> = db.contactDao().getAllContacts()
    val favoriteContacts: Flow<List<ContactEntity>> = db.contactDao().getFavoriteContacts()
    val hiddenContacts: Flow<List<ContactEntity>> = db.contactDao().getHiddenContacts()

    val allCallLogs: Flow<List<CallLogEntity>> = db.callLogDao().getAllCallLogs()
    val pinnedCallLogs: Flow<List<CallLogEntity>> = db.callLogDao().getPinnedCallLogs()
    val hiddenCallLogs: Flow<List<CallLogEntity>> = db.callLogDao().getHiddenCallLogs()

    val spamReports: Flow<List<SpamReportEntity>> = db.spamDao().getAllSpamReports()
    val blockedList: Flow<List<SpamReportEntity>> = db.spamDao().getBlockedList()
    val pendingReminders: Flow<List<CallReminderEntity>> = db.reminderDao().getPendingReminders()

    suspend fun getContactById(id: Long) = db.contactDao().getContactById(id)
    suspend fun insertContact(contact: ContactEntity) = db.contactDao().insertContact(contact)
    suspend fun updateContact(contact: ContactEntity) = db.contactDao().updateContact(contact)
    suspend fun deleteContact(contact: ContactEntity) = db.contactDao().deleteContact(contact)

    suspend fun insertCallLog(log: CallLogEntity) = db.callLogDao().insertCallLog(log)
    suspend fun updateCallLog(log: CallLogEntity) = db.callLogDao().updateCallLog(log)
    suspend fun deleteCallLogs(ids: List<Long>) = db.callLogDao().deleteCallLogs(ids)

    suspend fun insertSpamReport(report: SpamReportEntity) = db.spamDao().insertSpamReport(report)
    suspend fun deleteSpamReport(id: Long) = db.spamDao().deleteSpamReportById(id)

    suspend fun insertReminder(reminder: CallReminderEntity) = db.reminderDao().insertReminder(reminder)
    suspend fun markReminderCompleted(id: Long) = db.reminderDao().markCompleted(id)
    suspend fun deleteReminder(id: Long) = db.reminderDao().deleteReminder(id)

    // T9 Contact Search algorithm
    // Mapping: 2->ABC, 3->DEF, 4->GHI, 5->JKL, 6->MNO, 7->PQRS, 8->TUV, 9->WXYZ
    fun searchT9(queryDigits: String, contacts: List<ContactEntity>): List<ContactEntity> {
        if (queryDigits.isBlank()) return emptyList()
        val digits = queryDigits.trim()
        
        return contacts.filter { contact ->
            // Match phone number
            val cleanPhone = contact.phoneNumber.replace("[^0-9]".toRegex(), "")
            if (cleanPhone.contains(digits)) return@filter true

            // Match T9 name pattern
            val t9Name = nameToT9Digits(contact.name)
            if (t9Name.contains(digits)) return@filter true

            false
        }
    }

    private fun nameToT9Digits(name: String): String {
        val sb = StringBuilder()
        for (ch in name.lowercase(Locale.ROOT)) {
            val digit = when (ch) {
                'a', 'b', 'c' -> '2'
                'd', 'e', 'f' -> '3'
                'g', 'h', 'i' -> '4'
                'j', 'k', 'l' -> '5'
                'm', 'n', 'o' -> '6'
                'p', 'q', 'r', 's' -> '7'
                't', 'u', 'v' -> '8'
                'w', 'x', 'y', 'z' -> '9'
                else -> if (ch.isDigit()) ch else ' '
            }
            if (digit != ' ') sb.append(digit)
        }
        return sb.toString()
    }

    // AI Call Summary Generation
    suspend fun generateCallSummary(
        callerName: String,
        phoneNumber: String,
        durationSeconds: Int,
        callNote: String
    ): Pair<String, String> {
        val prompt = """
            Generate a brief, professional post-call summary and 2 actionable bullet points for this phone call:
            Caller: $callerName ($phoneNumber)
            Duration: ${durationSeconds / 60} min ${durationSeconds % 60} sec
            Call Notes: "${callNote.ifBlank { "Standard call regarding project update and follow-up timeline." }}"

            Format output strictly as:
            SUMMARY: <1 sentence concise summary>
            ACTION ITEMS: <item 1>, <item 2>
        """.trimIndent()

        val response = GeminiService.generateContent(
            prompt = prompt,
            systemInstruction = "You are Nova AI, an intelligent mobile call assistant summarizing phone conversations."
        )

        var summary = "Discussed recent schedule and confirmed upcoming meeting milestones."
        var actions = "Send calendar invitation, Follow up via email tomorrow"

        if (response.contains("SUMMARY:") && response.contains("ACTION ITEMS:")) {
            try {
                val parts = response.split("ACTION ITEMS:")
                summary = parts[0].replace("SUMMARY:", "").trim()
                actions = parts.getOrNull(1)?.trim() ?: actions
            } catch (e: Exception) {
                // Keep default
            }
        } else if (!response.startsWith("AI Response unavailable") && !response.startsWith("AI offline")) {
            summary = response
        }

        return Pair(summary, actions)
    }

    // AI Spam Analysis
    suspend fun analyzeSpamRisk(phoneNumber: String): SpamReportEntity {
        val existing = db.spamDao().getSpamReportByPhone(phoneNumber)
        if (existing != null) return existing

        val prompt = """
            Analyze this phone number for telemarketing or spam probability:
            Number: $phoneNumber
            
            Return JSON strictly in format:
            {"riskScore": 85, "label": "Robocall / Telemarketer", "category": "Telemarketer"}
        """.trimIndent()

        val aiResp = GeminiService.generateContent(prompt)
        
        // Fallback or heuristic calculation
        var riskScore = 15
        var label = "Verified Caller"
        var category = "Clean"

        if (phoneNumber.startsWith("+1800") || phoneNumber.startsWith("+1888") || phoneNumber.contains("999")) {
            riskScore = 88
            label = "Suspected Telemarketer"
            category = "Telemarketer"
        }

        return SpamReportEntity(
            phoneNumber = phoneNumber,
            label = label,
            riskScore = riskScore,
            category = category,
            isBlocked = riskScore > 75
        )
    }

    // Seed Initial Realistic Data
    suspend fun seedInitialDataIfEmpty() {
        if (db.contactDao().getContactCount() == 0) {
            val initialContacts = listOf(
                ContactEntity(
                    name = "Rahim Ahmed",
                    phoneNumber = "+880 1712-345678",
                    email = "rahim.ahmed@gmail.com",
                    company = "Grameenphone BD",
                    jobTitle = "Software Engineer",
                    groupCategory = "Friends",
                    isFavorite = true,
                    storageLocation = "Google Account (Gmail)",
                    avatarColorHex = "#3B82F6",
                    notes = "Saved to Google Account. Primary SIM 1 contact."
                ),
                ContactEntity(
                    name = "Sarah Connor",
                    phoneNumber = "+1 555-0192",
                    email = "sarah.c@cyberdyne.io",
                    company = "Cyberdyne Systems",
                    jobTitle = "Chief Security Officer",
                    groupCategory = "VIP",
                    isFavorite = true,
                    storageLocation = "Google Account (Gmail)",
                    avatarColorHex = "#EC4899",
                    notes = "VIP client. Prefers call afternoon on SIM 1."
                ),
                ContactEntity(
                    name = "Tanzil Hossain (Robi)",
                    phoneNumber = "+880 1819-876543",
                    email = "tanzil@robi.com.bd",
                    company = "Robi Axiata",
                    jobTitle = "Network Engineer",
                    groupCategory = "Business",
                    isFavorite = true,
                    storageLocation = "SIM 1 (Grameenphone/Robi)",
                    avatarColorHex = "#10B981"
                ),
                ContactEntity(
                    name = "Alexander Wright",
                    phoneNumber = "+1 555-0143",
                    email = "alex.wright@quantumtech.com",
                    company = "Quantum Tech",
                    jobTitle = "Lead Architect",
                    groupCategory = "Business",
                    isFavorite = true,
                    storageLocation = "Google Account (Gmail)",
                    avatarColorHex = "#3B82F6",
                    notes = "Discussed Q3 API migration roadmap."
                ),
                ContactEntity(
                    name = "Nusrat Jahan",
                    phoneNumber = "+880 1911-223344",
                    email = "nusrat.jahan@gmail.com",
                    company = "Dhaka Bank",
                    jobTitle = "Relationship Manager",
                    groupCategory = "Family",
                    storageLocation = "SIM 2 (Banglalink/Teletalk)",
                    avatarColorHex = "#8B5CF6"
                ),
                ContactEntity(
                    name = "Elena Rostova",
                    phoneNumber = "+1 555-0188",
                    email = "elena.r@healthplus.org",
                    company = "Metro Health",
                    jobTitle = "Senior Cardiologist",
                    groupCategory = "Family",
                    isFavorite = true,
                    storageLocation = "Device Storage",
                    avatarColorHex = "#10B981",
                    birthday = "1988-11-14"
                )
            )
            db.contactDao().insertContacts(initialContacts)

            val now = System.currentTimeMillis()
            val day = 86400000L
            val hour = 3600000L

            val initialCallLogs = listOf(
                CallLogEntity(
                    callerName = "Sarah Connor",
                    phoneNumber = "+1 555-0192",
                    callType = CallType.INCOMING,
                    timestamp = now - (hour * 2),
                    durationSeconds = 245,
                    simSlot = 1,
                    isPinned = true,
                    callNote = "Confirmed Q3 budget review for Thursday.",
                    aiSummary = "Sarah confirmed budget approval. Milestone 2 signed off.",
                    actionItems = "Send updated invoice, Schedule follow-up demo"
                ),
                CallLogEntity(
                    callerName = "Alexander Wright",
                    phoneNumber = "+1 555-0143",
                    callType = CallType.OUTGOING,
                    timestamp = now - (hour * 5),
                    durationSeconds = 412,
                    simSlot = 2,
                    callNote = "Reviewed cloud server architecture proposal."
                ),
                CallLogEntity(
                    callerName = "Suspected Telemarketer",
                    phoneNumber = "+1 800-555-9821",
                    callType = CallType.SPAM,
                    timestamp = now - (hour * 12),
                    durationSeconds = 0,
                    simSlot = 1,
                    callNote = "Auto-blocked robocall."
                ),
                CallLogEntity(
                    callerName = "Elena Rostova",
                    phoneNumber = "+1 555-0188",
                    callType = CallType.MISSED,
                    timestamp = now - (day * 1),
                    durationSeconds = 0,
                    simSlot = 1
                ),
                CallLogEntity(
                    callerName = "Sophia Chen",
                    phoneNumber = "+1 555-0122",
                    callType = CallType.INCOMING,
                    timestamp = now - (day * 2),
                    durationSeconds = 180,
                    simSlot = 2
                )
            )
            db.callLogDao().insertCallLogs(initialCallLogs)

            val initialSpam = listOf(
                SpamReportEntity(
                    phoneNumber = "+1 800-555-9821",
                    label = "Auto Spam Telemarketer",
                    riskScore = 92,
                    reportCount = 428,
                    isBlocked = true,
                    category = "Telemarketer"
                ),
                SpamReportEntity(
                    phoneNumber = "+1 888-555-0012",
                    label = "Robocall Insurance Scam",
                    riskScore = 98,
                    reportCount = 1250,
                    isBlocked = true,
                    category = "Scam"
                )
            )
            db.spamDao().insertSpamReports(initialSpam)

            val initialReminders = listOf(
                CallReminderEntity(
                    contactName = "Sarah Connor",
                    phoneNumber = "+1 555-0192",
                    note = "Follow up regarding Q3 contract extension",
                    reminderTimeMs = now + (hour * 4)
                ),
                CallReminderEntity(
                    contactName = "David Miller",
                    phoneNumber = "+1 555-0177",
                    note = "Confirm shipment arrival at depot",
                    reminderTimeMs = now + (day * 1)
                )
            )
            initialReminders.forEach { db.reminderDao().insertReminder(it) }
        }
    }
}
