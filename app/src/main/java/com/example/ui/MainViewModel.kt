package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        MailDatabase::class.java, "bmail-database"
    ).fallbackToDestructiveMigration().build()

    private val repository = MailRepository(db.mailDao())

    val accounts = repository.allAccounts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val messages = repository.allMessages.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current screen routing state
    var currentScreen = MutableStateFlow("INBOX") // INBOX, COMPOSE, DETAILS, ACCOUNTS, SETTINGS
    var selectedMessageId = MutableStateFlow<Int?>(null)

    // Theme state (Elegant Dark vs Light)
    val isDarkTheme = MutableStateFlow(true)

    // Gemini AI helper states
    val aiDraftingText = MutableStateFlow("")
    val isAiDrafting = MutableStateFlow(false)

    init {
        // Populate initial demo accounts and emails if database is empty
        viewModelScope.launch {
            accounts.first { true } // Wait for flow collection
            delayAndInitializeIfEmpty()
        }
    }

    private suspend fun delayAndInitializeIfEmpty() {
        // Fetch accounts directly from database
        val currentAccounts = db.mailDao().getAllAccounts().first()
        if (currentAccounts.isEmpty()) {
            val outlookAccount = MailAccount(
                email = "steve.smith@outlook.com",
                displayName = "Steve Smith",
                provider = "Outlook",
                isConnected = true,
                syncLogs = "Connected to Outlook servers. Inbox sync completed."
            )
            val gmailAccount = MailAccount(
                email = "alex.coder@gmail.com",
                displayName = "Alex Builder",
                provider = "Gmail",
                isConnected = true,
                syncLogs = "Secure Gmail OAuth sync active."
            )
            val ftpAccount = MailAccount(
                email = "backup@konsoleh.co.za",
                displayName = "Konsoleh Backup",
                provider = "FTP",
                serverAddress = "ftp.konsoleh.co.za",
                serverPort = "21",
                username = "backup@konsoleh.co.za",
                isConnected = true,
                syncLogs = "Connected to Konsoleh FTP mail backup server. [1 File Transferred]"
            )
            val zohoAccount = MailAccount(
                email = "info@zoho.bmail.pro",
                displayName = "Zoho Workspace",
                provider = "Zoho",
                isConnected = true,
                syncLogs = "Zoho secure mail flow initialized."
            )

            repository.insertAccount(outlookAccount)
            repository.insertAccount(gmailAccount)
            repository.insertAccount(ftpAccount)
            repository.insertAccount(zohoAccount)

            // Seed demo messages
            val seedMessages = listOf(
                MailMessage(
                    accountEmail = "steve.smith@outlook.com",
                    senderName = "Outlook Mail Team",
                    senderEmail = "no-reply@outlook.com",
                    recipientEmail = "steve.smith@outlook.com",
                    subject = "Welcome to your synchronized BMail Inbox!",
                    body = "Hello Steve!\n\nWelcome to your BMail inbox. Your Microsoft Outlook account is fully connected and ready.\n\nNow you can explore modern Material 3 styling, offline support, search indexing, and deep Gemini AI generation helper blocks right inside your email folders.\n\nHappy organizing!\n- BMail Team",
                    isRead = false,
                    isStarred = true,
                    attachmentsJson = "[\"welcome_guide.pdf\"]"
                ),
                MailMessage(
                    accountEmail = "steve.smith@outlook.com",
                    senderName = "Microsoft Account Security",
                    senderEmail = "security@microsoft.com",
                    recipientEmail = "steve.smith@outlook.com",
                    subject = "Security Alert: Microsoft Account Linked to BMail Client",
                    body = "Security Alert:\n\nYour Outlook account steve.smith@outlook.com has been linked to the BMail Client. Secure synchronization is active. If this was not you, please secure your credentials.",
                    isRead = true,
                    isStarred = false
                ),
                MailMessage(
                    accountEmail = "alex.coder@gmail.com",
                    senderName = "Gmail Welcome",
                    senderEmail = "mail-noreply@google.com",
                    recipientEmail = "alex.coder@gmail.com",
                    subject = "Get started with your Google Sync on BMail",
                    body = "Hey Alex!\n\nYour Gmail inbox is now fully synchronized with BMail. Enjoy responsive local database caching, secure offline viewing, and smart AI composing drafts!\n\nCheers,\nBMail Team",
                    isRead = false
                ),
                MailMessage(
                    accountEmail = "backup@konsoleh.co.za",
                    senderName = "Konsoleh FTP Daemon",
                    senderEmail = "daemon@konsoleh.co.za",
                    recipientEmail = "backup@konsoleh.co.za",
                    subject = "Hetzner Konsoleh Backup Log: mail_backup_2026.zip",
                    body = "FTP Daemon Log:\n\nConnecting to host ftp.konsoleh.co.za:21...\nLOG: USER backup@konsoleh.co.za\nLOG: PASS ********\nLOG: SYST - UNIX Type: L8\nLOG: RETR mail_backup_2026.zip\nLOG: Status: Transfer complete. 48.2 MB transferred in 4 seconds.\nFile verified: MD5 SHA-256 matches.",
                    isRead = true,
                    attachmentsJson = "[\"mail_backup_2026.zip\"]"
                ),
                MailMessage(
                    accountEmail = "info@zoho.bmail.pro",
                    senderName = "Zoho Mail Administrator",
                    senderEmail = "admin@zoho.com",
                    recipientEmail = "info@zoho.bmail.pro",
                    subject = "Welcome to Zoho Mail Custom Domains",
                    body = "Dear Administrator,\n\nYour Zoho custom domain integration info@zoho.bmail.pro is active. Thank you for choosing Zoho for your business workspace communications.",
                    isRead = true
                ),
                // Seed some Spam messages
                MailMessage(
                    accountEmail = "alex.coder@gmail.com",
                    senderName = "Lottery Winners Inc.",
                    senderEmail = "claims@superjackpot-mail.com",
                    recipientEmail = "alex.coder@gmail.com",
                    subject = "URGENT: You won $1,000,000 Cash!",
                    body = "Congratulations! Your email address was selected as the grand prize winner of our promotional lottery draw. Click the attached link to secure your payout now. This is not a drill!",
                    isRead = false,
                    isSpam = true
                ),
                MailMessage(
                    accountEmail = "steve.smith@outlook.com",
                    senderName = "Crypto Elite Group",
                    senderEmail = "promotions@crypto-easy-wealth.io",
                    recipientEmail = "steve.smith@outlook.com",
                    subject = "Turn $100 into $10,000 overnight!",
                    body = "Hey there! Tired of standard low yields? Our automated cryptographic trading bots are generating record profits. Link your wallet now to get started immediately. Limited spots remaining!",
                    isRead = true,
                    isSpam = true
                )
            )

            repository.insertMessages(seedMessages)
        }
    }

    fun addAccount(account: MailAccount) {
        viewModelScope.launch {
            repository.insertAccount(account)
            // Generate some welcoming initial emails for new accounts!
            val welcomeMail = MailMessage(
                accountEmail = account.email,
                senderName = "${account.provider} Support",
                senderEmail = "support@${account.provider.lowercase()}.com",
                recipientEmail = account.email,
                subject = "Successfully synchronized ${account.provider} Account",
                body = "Hi ${account.displayName}!\n\nYour ${account.provider} account (${account.email}) has been connected successfully in BMail.\n\nEnjoy responsive local database caching, secure offline viewing, and smart AI composing drafts!\n\nCheers,\nBMail Team"
            )
            repository.insertMessage(welcomeMail)
        }
    }

    fun deleteAccount(account: MailAccount) {
        viewModelScope.launch {
            repository.deleteAccount(account)
        }
    }

    fun composeEmail(sender: String, recipient: String, subject: String, body: String, attachments: String? = null) {
        viewModelScope.launch {
            val sentMsg = MailMessage(
                accountEmail = sender,
                senderName = "Me",
                senderEmail = sender,
                recipientEmail = recipient,
                subject = subject,
                body = body,
                isRead = true,
                isSent = true,
                attachmentsJson = attachments
            )
            repository.insertMessage(sentMsg)
        }
    }

    fun toggleStarred(id: Int, isStarred: Boolean) {
        viewModelScope.launch {
            repository.updateStarredStatus(id, isStarred)
        }
    }

    fun markAsRead(id: Int, isRead: Boolean) {
        viewModelScope.launch {
            repository.updateReadStatus(id, isRead)
        }
    }

    fun deleteMessage(id: Int) {
        viewModelScope.launch {
            repository.deleteMessageById(id)
        }
    }

    // AI Helper methods
    fun draftWithAi(prompt: String, contextText: String = "") {
        viewModelScope.launch {
            isAiDrafting.value = true
            aiDraftingText.value = "Drafting with Gemini..."
            val systemInstruction = "You are BMail AI helper. Craft a professional, friendly, or relevant email body matching the user prompt. Do not add generic placeholders like '[Your Name]' if avoidable, end with warm closing. Return only the email body text."
            val fullPrompt = if (contextText.isNotEmpty()) {
                "User request: $prompt\n\nContext email we are replying to:\n$contextText"
            } else {
                "User request: $prompt"
            }
            val result = GeminiService.generateContent(fullPrompt, systemInstruction)
            aiDraftingText.value = result
            isAiDrafting.value = false
        }
    }
}
