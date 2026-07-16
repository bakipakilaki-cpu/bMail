package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MailAccount
import com.example.data.MailMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedMessageId by viewModel.selectedMessageId.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("INBOX") } // ALL, INBOX, SENT, STARRED, SPAM, FTP_LOGS

    // Dynamic color resolution based on theme selection
    val primaryColor = if (isDarkTheme) Color(0xFF81C784) else Color(0xFF2E7D32)
    val backgroundColor = if (isDarkTheme) Color(0xFF121212) else Color(0xFFF5F5F7)
    val surfaceColor = if (isDarkTheme) Color(0xFF1E1E1E) else Color.White
    val cardReadColor = if (isDarkTheme) Color(0xFF1E1E1E) else Color.White
    val cardUnreadColor = if (isDarkTheme) Color(0xFF2C2C2C) else Color(0xFFECEFF1)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1C1C1E)
    val secondaryTextColor = if (isDarkTheme) Color.LightGray else Color(0xFF546E7A)
    val dividerColor = if (isDarkTheme) Color.DarkGray else Color(0xFFCFD8DC)
    val navBarContainerColor = if (isDarkTheme) Color(0xFF1E1E1E) else Color.White
    val textFieldContainerColor = if (isDarkTheme) Color(0xFF1E1E1E) else Color.White
    val borderStrokeColor = if (isDarkTheme) Color.DarkGray else Color(0xFFCFD8DC)

    // Filter messages based on search query & active category
    val filteredMessages = remember(messages, searchQuery, selectedCategory) {
        messages.filter { msg ->
            // Category filter
            val matchesCategory = when (selectedCategory) {
                "ALL" -> true
                "SENT" -> msg.isSent
                "STARRED" -> msg.isStarred && !msg.isSent && !msg.isSpam
                "SPAM" -> msg.isSpam
                "FTP_LOGS" -> msg.accountEmail.contains("ftp") || msg.subject.lowercase().contains("ftp") || msg.accountEmail.contains("konsoleh")
                else -> !msg.isSent && !msg.isSpam // Regular Inbox
            }

            // Search filter
            val matchesSearch = if (searchQuery.isEmpty()) true else {
                msg.subject.contains(searchQuery, ignoreCase = true) ||
                        msg.senderName.contains(searchQuery, ignoreCase = true) ||
                        msg.body.contains(searchQuery, ignoreCase = true)
            }

            matchesCategory && matchesSearch
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = navBarContainerColor,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen == "INBOX" || currentScreen == "DETAILS",
                    onClick = { viewModel.currentScreen.value = "INBOX" },
                    icon = { Icon(Icons.Default.Email, contentDescription = "Mail") },
                    label = { Text("Mail", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == "COMPOSE",
                    onClick = { viewModel.currentScreen.value = "COMPOSE" },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Compose") },
                    label = { Text("Compose", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == "ACCOUNTS",
                    onClick = { viewModel.currentScreen.value = "ACCOUNTS" },
                    icon = { Icon(Icons.Default.ManageAccounts, contentDescription = "Accounts") },
                    label = { Text("Accounts", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == "SETTINGS",
                    onClick = { viewModel.currentScreen.value = "SETTINGS" },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = primaryColor,
                        selectedTextColor = primaryColor,
                        indicatorColor = primaryColor.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(backgroundColor)
        ) {
            when (currentScreen) {
                "INBOX" -> MailboxScreen(
                    filteredMessages = filteredMessages,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedCategory = selectedCategory,
                    onCategoryChange = { selectedCategory = it },
                    onSelectMessage = { msg ->
                        viewModel.selectedMessageId.value = msg.id
                        viewModel.markAsRead(msg.id, true)
                        viewModel.currentScreen.value = "DETAILS"
                    },
                    onToggleStarred = { msg ->
                        viewModel.toggleStarred(msg.id, !msg.isStarred)
                    },
                    onComposeClick = {
                        viewModel.currentScreen.value = "COMPOSE"
                    },
                    primaryColor = primaryColor,
                    backgroundColor = backgroundColor,
                    surfaceColor = surfaceColor,
                    textColor = textColor,
                    secondaryTextColor = secondaryTextColor,
                    textFieldContainerColor = textFieldContainerColor,
                    cardReadColor = cardReadColor,
                    cardUnreadColor = cardUnreadColor,
                    borderStrokeColor = borderStrokeColor
                )

                "DETAILS" -> {
                    val activeMsg = messages.firstOrNull { it.id == selectedMessageId }
                    if (activeMsg != null) {
                        EmailDetailScreen(
                            message = activeMsg,
                            onBack = { viewModel.currentScreen.value = "INBOX" },
                            onDelete = {
                                viewModel.deleteMessage(activeMsg.id)
                                viewModel.currentScreen.value = "INBOX"
                            },
                            onToggleStarred = {
                                viewModel.toggleStarred(activeMsg.id, !activeMsg.isStarred)
                            },
                            onReplyDraft = { replyPrompt ->
                                viewModel.draftWithAi(replyPrompt, "From: ${activeMsg.senderName}\nSubject: ${activeMsg.subject}\nBody: ${activeMsg.body}")
                                viewModel.currentScreen.value = "COMPOSE"
                            },
                            primaryColor = primaryColor,
                            backgroundColor = backgroundColor,
                            surfaceColor = surfaceColor,
                            textColor = textColor,
                            secondaryTextColor = secondaryTextColor,
                            borderStrokeColor = borderStrokeColor
                        )
                    } else {
                        viewModel.currentScreen.value = "INBOX"
                    }
                }

                "COMPOSE" -> ComposeEmailScreen(
                    accounts = accounts,
                    viewModel = viewModel,
                    onSentSuccess = {
                        viewModel.currentScreen.value = "INBOX"
                    },
                    primaryColor = primaryColor,
                    backgroundColor = backgroundColor,
                    surfaceColor = surfaceColor,
                    textColor = textColor,
                    secondaryTextColor = secondaryTextColor,
                    borderStrokeColor = borderStrokeColor
                )

                "ACCOUNTS" -> AccountsManagementScreen(
                    accounts = accounts,
                    onAddAccount = { account -> viewModel.addAccount(account) },
                    onDeleteAccount = { account -> viewModel.deleteAccount(account) },
                    primaryColor = primaryColor,
                    backgroundColor = backgroundColor,
                    surfaceColor = surfaceColor,
                    textColor = textColor,
                    secondaryTextColor = secondaryTextColor,
                    borderStrokeColor = borderStrokeColor
                )

                "SETTINGS" -> SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = { viewModel.isDarkTheme.value = it },
                    primaryColor = primaryColor,
                    backgroundColor = backgroundColor,
                    surfaceColor = surfaceColor,
                    textColor = textColor,
                    secondaryTextColor = secondaryTextColor,
                    borderStrokeColor = borderStrokeColor
                )
            }
        }
    }
}

@Composable
fun MailboxScreen(
    filteredMessages: List<MailMessage>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    onSelectMessage: (MailMessage) -> Unit,
    onToggleStarred: (MailMessage) -> Unit,
    onComposeClick: () -> Unit,
    primaryColor: Color,
    backgroundColor: Color,
    surfaceColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    textFieldContainerColor: Color,
    cardReadColor: Color,
    cardUnreadColor: Color,
    borderStrokeColor: Color
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // App logo & Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BMail",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = primaryColor,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.padding(end = 12.dp)
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search emails...", fontSize = 13.sp, color = secondaryTextColor) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = secondaryTextColor) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("search_emails_input"),
                shape = RoundedCornerShape(26.dp),
                textStyle = TextStyle(fontSize = 14.sp, color = textColor),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = borderStrokeColor,
                    focusedContainerColor = textFieldContainerColor,
                    unfocusedContainerColor = textFieldContainerColor
                ),
                singleLine = true
            )
        }

        // Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categories = listOf(
                "ALL" to "All",
                "INBOX" to "Inbox",
                "SENT" to "Sent",
                "STARRED" to "Starred",
                "SPAM" to "Spam",
                "FTP_LOGS" to "FTP Logs"
            )

            categories.forEach { (catId, label) ->
                val isSelected = selectedCategory == catId
                AssistChip(
                    onClick = { onCategoryChange(catId) },
                    label = { Text(label, color = if (isSelected) Color.White else secondaryTextColor) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (isSelected) primaryColor else surfaceColor
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) primaryColor else borderStrokeColor
                    ),
                    modifier = Modifier.testTag("cat_chip_$catId")
                )
            }
        }

        // Email list
        if (filteredMessages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = "Empty",
                        tint = secondaryTextColor,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No emails found", color = secondaryTextColor, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredMessages) { msg ->
                    EmailCard(
                        msg = msg,
                        onClick = { onSelectMessage(msg) },
                        onToggleStarred = { onToggleStarred(msg) },
                        primaryColor = primaryColor,
                        surfaceColor = surfaceColor,
                        textColor = textColor,
                        secondaryTextColor = secondaryTextColor,
                        cardReadColor = cardReadColor,
                        cardUnreadColor = cardUnreadColor,
                        borderStrokeColor = borderStrokeColor
                    )
                }
            }
        }
    }
}

@Composable
fun EmailCard(
    msg: MailMessage,
    onClick: () -> Unit,
    onToggleStarred: () -> Unit,
    primaryColor: Color,
    surfaceColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    cardReadColor: Color,
    cardUnreadColor: Color,
    borderStrokeColor: Color
) {
    val GoogleColor = Color(0xFFDB4437)
    val OutlookColor = Color(0xFF0078D4)
    val YahooColor = Color(0xFF6001D2)
    val ZohoColor = Color(0xFFE22D30)
    val FtpColor = Color(0xFFFF8C00)

    val providerColor = when {
        msg.accountEmail.contains("gmail") -> GoogleColor
        msg.accountEmail.contains("outlook") -> OutlookColor
        msg.accountEmail.contains("yahoo") -> YahooColor
        msg.accountEmail.contains("zoho") -> ZohoColor
        msg.accountEmail.contains("ftp") -> FtpColor
        msg.accountEmail.contains("konsoleh") -> FtpColor
        else -> primaryColor
    }

    val isDark = cardReadColor == Color(0xFF1E1E1E)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (msg.isRead) cardReadColor else cardUnreadColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, borderStrokeColor, RoundedCornerShape(12.dp))
            .testTag("email_item_${msg.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(providerColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = msg.senderName.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg.senderName,
                        color = textColor,
                        fontSize = 14.sp,
                        fontWeight = if (msg.isRead) FontWeight.Normal else FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatTime(msg.timestamp),
                        color = secondaryTextColor,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = msg.subject,
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = if (msg.isRead) FontWeight.Normal else FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = msg.body,
                    color = secondaryTextColor,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (msg.attachmentsJson != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isDark) Color.Black.copy(alpha = 0.3f) else Color.LightGray.copy(alpha = 0.3f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = "Attachment",
                            tint = if (isDark) Color(0xFFFFD700) else Color(0xFFE65100),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Attachment included",
                            color = if (isDark) Color(0xFFFFD700) else Color(0xFFE65100),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = onToggleStarred) {
                Icon(
                    imageVector = if (msg.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Star",
                    tint = if (msg.isStarred) Color(0xFFFFD700) else secondaryTextColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun EmailDetailScreen(
    message: MailMessage,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onToggleStarred: () -> Unit,
    onReplyDraft: (String) -> Unit,
    primaryColor: Color,
    backgroundColor: Color,
    surfaceColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    borderStrokeColor: Color
) {
    var replyPrompt by remember { mutableStateOf("") }
    val isDark = backgroundColor == Color(0xFF121212)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back")) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textColor)
            }

            Row {
                IconButton(onClick = onToggleStarred) {
                    Icon(
                        imageVector = if (message.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Star",
                        tint = if (message.isStarred) Color(0xFFFFD700) else textColor
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("detail_delete")) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Header info
        Text(
            text = message.subject,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(primaryColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = message.senderName.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = message.senderName, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "<${message.senderEmail}>", color = secondaryTextColor, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(text = formatTime(message.timestamp), color = secondaryTextColor, fontSize = 11.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = borderStrokeColor)
        Spacer(modifier = Modifier.height(16.dp))

        // Email Body
        Text(
            text = message.body,
            color = textColor,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            modifier = Modifier.fillMaxWidth()
        )

        // Attachments
        if (message.attachmentsJson != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderStrokeColor, RoundedCornerShape(8.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Attachment", tint = primaryColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Secure Attachments Sync",
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "File: ${message.attachmentsJson.replace("[", "").replace("]", "").replace("\"", "")}",
                        color = primaryColor,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Download Attachment", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = borderStrokeColor)
        Spacer(modifier = Modifier.height(16.dp))

        // AI reply assistant card
        Card(
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderStrokeColor, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI", tint = primaryColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Gemini AI Reply Draft",
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Let Gemini craft a high-quality reply for you. Type guidance or select a quick option:",
                    color = secondaryTextColor,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = replyPrompt,
                    onValueChange = { replyPrompt = it },
                    placeholder = {
                        Text(
                            "e.g. Accept request, polite thank you, request more info",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = secondaryTextColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = textColor),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = borderStrokeColor
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onReplyDraft("Accept request politely") },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF3E3E3E) else Color(0xFFE0E0E0)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text("Accept", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = textColor)
                    }
                    Button(
                        onClick = { onReplyDraft("Decline request warmly") },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF3E3E3E) else Color(0xFFE0E0E0)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text("Decline", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = textColor)
                    }
                    Button(
                        onClick = {
                            if (replyPrompt.trim().isNotEmpty()) {
                                onReplyDraft(replyPrompt)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1.2f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text("Draft custom", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ComposeEmailScreen(
    accounts: List<MailAccount>,
    viewModel: MainViewModel,
    onSentSuccess: () -> Unit,
    primaryColor: Color,
    backgroundColor: Color,
    surfaceColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    borderStrokeColor: Color
) {
    var selectedSender by remember { mutableStateOf(accounts.firstOrNull()?.email ?: "") }
    var recipient by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }

    val aiDraftedFlow = viewModel.aiDraftingText.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiDrafting.collectAsStateWithLifecycle()
    var body by remember { mutableStateOf("") }

    LaunchedEffect(aiDraftedFlow.value) {
        if (aiDraftedFlow.value.isNotEmpty() && aiDraftedFlow.value != "Drafting with Gemini...") {
            body = aiDraftedFlow.value
        }
    }

    var aiComposePrompt by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "COMPOSE NEW EMAIL",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Sender Selection
        Text("From:", color = secondaryTextColor, fontSize = 12.sp)
        var expanded by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp)) {
            Button(
                onClick = { expanded = true },
                colors = ButtonDefaults.buttonColors(containerColor = surfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderStrokeColor, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedSender.ifEmpty { "Select account" }, color = textColor)
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = textColor)
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(surfaceColor)
            ) {
                accounts.forEach { acc ->
                    DropdownMenuItem(
                        text = { Text("${acc.displayName} (${acc.email})", color = textColor) },
                        onClick = {
                            selectedSender = acc.email
                            expanded = false
                        }
                    )
                }
            }
        }

        // Recipient
        Text("To:", color = secondaryTextColor, fontSize = 12.sp)
        OutlinedTextField(
            value = recipient,
            onValueChange = { recipient = it },
            placeholder = { Text("recipient@example.com", color = secondaryTextColor) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp)
                .testTag("compose_to_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedBorderColor = primaryColor,
                unfocusedBorderColor = borderStrokeColor
            )
        )

        // Subject
        Text("Subject:", color = secondaryTextColor, fontSize = 12.sp)
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            placeholder = { Text("Enter subject", color = secondaryTextColor) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp)
                .testTag("compose_subject_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedBorderColor = primaryColor,
                unfocusedBorderColor = borderStrokeColor
            )
        )

        // AI Assist Compose panel
        Card(
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderStrokeColor, RoundedCornerShape(12.dp))
                .padding(bottom = 12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Assist", tint = primaryColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "BMail Gemini Copywriter",
                        color = textColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = aiComposePrompt,
                    onValueChange = { aiComposePrompt = it },
                    placeholder = {
                        Text(
                            "e.g. Write a status update, thank client, polite follow-up...",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = secondaryTextColor
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = textColor),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = borderStrokeColor
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        if (aiComposePrompt.trim().isNotEmpty()) {
                            viewModel.draftWithAi(aiComposePrompt)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.End),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Draft with AI", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                }
            }
        }

        // Body
        Text("Email Body:", color = secondaryTextColor, fontSize = 12.sp)
        OutlinedTextField(
            value = if (isAiLoading) aiDraftedFlow.value else body,
            onValueChange = { body = it },
            placeholder = { Text("Write your email message body here...", color = secondaryTextColor) },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(top = 4.dp, bottom = 16.dp)
                .testTag("compose_body_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedBorderColor = primaryColor,
                unfocusedBorderColor = borderStrokeColor
            )
        )

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    body = ""
                    viewModel.aiDraftingText.value = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                modifier = Modifier.weight(1f)
            ) {
                Text("Clear", color = Color.White)
            }

            Button(
                onClick = {
                    if (selectedSender.isNotEmpty() && recipient.isNotEmpty() && subject.isNotEmpty()) {
                        viewModel.composeEmail(selectedSender, recipient, subject, body)
                        onSentSuccess()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                modifier = Modifier
                    .weight(1.5f)
                    .testTag("compose_send_button")
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send Mail", color = Color.White)
            }
        }
    }
}

@Composable
fun AccountsManagementScreen(
    accounts: List<MailAccount>,
    onAddAccount: (MailAccount) -> Unit,
    onDeleteAccount: (MailAccount) -> Unit,
    primaryColor: Color,
    backgroundColor: Color,
    surfaceColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    borderStrokeColor: Color
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LINKED ACCOUNTS",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("add_account_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Account", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (accounts.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No linked accounts. Add one to start syncing emails.", color = secondaryTextColor, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(accounts) { acc ->
                    val color = when (acc.provider) {
                        "Gmail" -> Color(0xFFDB4437)
                        "Outlook" -> Color(0xFF0078D4)
                        "Yahoo" -> Color(0xFF6001D2)
                        "Zoho" -> Color(0xFFE22D30)
                        "FTP" -> Color(0xFFFF8C00)
                        else -> primaryColor
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = surfaceColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderStrokeColor, RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(acc.displayName, color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(acc.email, color = secondaryTextColor, fontSize = 12.sp)
                                    Text(
                                        "Provider: ${acc.provider} | Status: ${acc.syncLogs ?: "Synced"}",
                                        color = secondaryTextColor,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            IconButton(onClick = { onDeleteAccount(acc) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddAccountDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { email, name, provider, host, port, user ->
                val newAcc = MailAccount(
                    email = email,
                    displayName = name,
                    provider = provider,
                    serverAddress = host,
                    serverPort = port,
                    username = user,
                    syncLogs = "Connected successfully. Sync active."
                )
                onAddAccount(newAcc)
                showAddDialog = false
            },
            primaryColor = primaryColor,
            surfaceColor = surfaceColor,
            textColor = textColor,
            secondaryTextColor = secondaryTextColor,
            borderStrokeColor = borderStrokeColor
        )
    }
}

@Composable
fun AddAccountDialog(
    onDismiss: () -> Unit,
    onAdd: (email: String, name: String, provider: String, host: String?, port: String?, user: String?) -> Unit,
    primaryColor: Color,
    surfaceColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    borderStrokeColor: Color
) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("Gmail") } // Gmail, Outlook, Yahoo, Zoho, FTP
    var host by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("") }
    var ftpUsername by remember { mutableStateOf("") }

    val providers = listOf("Gmail", "Outlook", "Yahoo", "Zoho", "FTP")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Link New Mailbox",
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Provider Selection
                Text("Provider:", color = secondaryTextColor, fontSize = 12.sp)
                var expanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { expanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = surfaceColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderStrokeColor, RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(provider, color = textColor)
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Expand", tint = textColor)
                        }
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(surfaceColor)
                    ) {
                        providers.forEach { prov ->
                            DropdownMenuItem(
                                text = { Text(prov, color = textColor) },
                                onClick = {
                                    provider = prov
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Fields
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_account_email"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = borderStrokeColor
                    )
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_account_name"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = borderStrokeColor
                    )
                )

                if (provider == "FTP") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            host = "ftp.konsoleh.co.za"
                            port = "21"
                            ftpUsername = "info@konsoleh.co.za"
                            email = "backup@konsoleh.co.za"
                            name = "Konsoleh Backup"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Autofill", tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Auto-fill Konsoleh Config", color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("FTP Gate Server:", color = primaryColor, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        label = { Text("FTP Host (e.g. ftp.server.com)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = borderStrokeColor
                        )
                    )

                    OutlinedTextField(
                        value = port,
                        onValueChange = { port = it },
                        label = { Text("FTP Port (e.g. 21)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = borderStrokeColor
                        )
                    )

                    OutlinedTextField(
                        value = ftpUsername,
                        onValueChange = { ftpUsername = it },
                        label = { Text("FTP Username") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = borderStrokeColor
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (email.isNotEmpty() && name.isNotEmpty()) {
                        onAdd(
                            email,
                            name,
                            provider,
                            if (provider == "FTP") host else null,
                            if (provider == "FTP") port else null,
                            if (provider == "FTP") ftpUsername else null
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Text("Link", color = Color.White)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
            ) {
                Text("Cancel", color = Color.White)
            }
        },
        containerColor = surfaceColor
    )
}

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    primaryColor: Color,
    backgroundColor: Color,
    surfaceColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    borderStrokeColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "SETTINGS",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderStrokeColor, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Application Theme",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose your preferred layout style. Enjoy high contrast dynamic typography.",
                    fontSize = 12.sp,
                    color = secondaryTextColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Dark theme button
                    Button(
                        onClick = { onThemeToggle(true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDarkTheme) primaryColor else surfaceColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, if (isDarkTheme) Color.Transparent else borderStrokeColor, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = "Dark Theme",
                                tint = if (isDarkTheme) Color.White else textColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Elegant Dark",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkTheme) Color.White else textColor
                            )
                        }
                    }

                    // Light theme button
                    Button(
                        onClick = { onThemeToggle(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isDarkTheme) primaryColor else surfaceColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, if (!isDarkTheme) Color.Transparent else borderStrokeColor, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.LightMode,
                                contentDescription = "Light Theme",
                                tint = if (!isDarkTheme) Color.White else textColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Elegant Light",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isDarkTheme) Color.White else textColor
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderStrokeColor, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "System Information",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Client Version", fontSize = 13.sp, color = textColor)
                    Text("v1.4.2-pro", fontSize = 13.sp, color = secondaryTextColor, fontFamily = FontFamily.Monospace)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Auto-fill Integration", fontSize = 13.sp, color = textColor)
                    Text("Konsoleh Active", fontSize = 13.sp, color = primaryColor, fontFamily = FontFamily.Monospace)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("AI Drafting Copilot", fontSize = 13.sp, color = textColor)
                    Text("Gemini 1.5 Pro", fontSize = 13.sp, color = primaryColor, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
