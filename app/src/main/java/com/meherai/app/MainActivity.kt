package com.meherai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import com.meherai.app.data.ChatMessage
import com.meherai.app.data.MeherDatabase
import kotlinx.coroutines.launch

private val Ink = Color(0xFF090B14)
private val Panel = Color(0xFF151A2A)
private val Gold = Color(0xFFE8C477)
private val Muted = Color(0xFFAAB1C4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = MeherDatabase.getInstance(applicationContext).chatMessageDao()
        setContent { MeherApp(dao) }
    }
}

@Composable
fun MeherApp(dao: com.meherai.app.data.ChatMessageDao) {
    var selected by remember { mutableStateOf("Home") }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink, surface = Panel, primary = Gold,
            onPrimary = Ink, onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val items = listOf(
                        "Home" to Icons.Default.Home,
                        "Chat" to Icons.Default.ChatBubbleOutline,
                        "Create" to Icons.Default.AutoAwesome,
                        "Planner" to Icons.Default.CalendarMonth,
                        "Settings" to Icons.Default.Settings
                    )
                    items.forEach { (name, icon) ->
                        NavigationBarItem(
                            selected = selected == name,
                            onClick = { selected = name },
                            icon = { Icon(icon, contentDescription = name) },
                            label = { Text(name) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold, selectedTextColor = Gold,
                                indicatorColor = Color(0xFF303044),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                "Home" -> HomeScreen(
                    modifier = Modifier.padding(padding),
                    openChat = { selected = "Chat" }
                )
                "Chat" -> ChatScreen(dao, Modifier.padding(padding))
                else -> PlaceholderScreen(selected, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, openChat: () -> Unit) {
    LazyColumn(

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meherai.app.data.ChatMessage
import com.meherai.app.data.ChatMessageDao
import com.meherai.app.data.MeherDatabase
import kotlinx.coroutines.launch

private val Ink = Color(0xFF090B14)
private val Panel = Color(0xFF151A2A)
private val Gold = Color(0xFFE8C477)
private val Muted = Color(0xFFAAB1C4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = MeherDatabase.getInstance(applicationContext).chatMessageDao()
        setContent { MeherApp(dao, applicationContext) }
    }
}

@Composable
fun MeherApp(dao: ChatMessageDao, context: Context) {
    var selected by remember { mutableStateOf("HOME") }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Gold,
        onPrimary = Ink, onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val tabs = listOf(
                        Triple("HOME", Icons.Default.Home, "Home"),
                        Triple("CHAT", Icons.Default.ChatBubbleOutline, "Chat"),
                        Triple("HISTORY", Icons.Default.History, "History"),
                        Triple("FUNCTION", Icons.Default.AutoAwesome, "Function"),
                        Triple("SETTING", Icons.Default.Settings, "Setting")
                    )
                    tabs.forEach { (key, icon, label) ->
                        NavigationBarItem(
                            selected = selected == key,
                            onClick = { selected = key },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold, selectedTextColor = Gold,
                                indicatorColor = Color(0xFF303044),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                "HOME" -> HomeScreen(Modifier.padding(padding), { selected = "CHAT" }, { selected = "FUNCTION" })
                "CHAT" -> ChatScreen(dao, Modifier.padding(padding))
                "HISTORY" -> HistoryScreen(dao, Modifier.padding(padding))
                "FUNCTION" -> FunctionScreen(Modifier.padding(padding))
                "SETTING" -> SettingsScreen(context, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier, openChat: () -> Unit, openFunctions: () -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF15182A), Ink, Ink)))
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 30.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        item {
            Text("MEHER AI", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(9.dp))
            Text("Hello, welcome back.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
            Text("Your personal AI space.", color = Muted, fontSize = 14.sp)
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(185.dp).background(
                    Brush.linearGradient(listOf(Color(0xFF34304A), Color(0xFF171D31), Color(0xFF242034))),
                    RoundedCornerShape(28.dp)
                ), contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(76.dp).background(Color(0x33E8C477), RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Gold, modifier = Modifier.size(35.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Meher", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ready when you are", color = Muted, fontSize = 13.sp)
                }
            }
        }
        item {
            SectionTitle("QUICK ACTIONS")
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                QuickAction("Start chat", Icons.Default.Chat, Modifier.weight(1f), openChat)
                QuickAction("Open functions", Icons.Default.AutoAwesome, Modifier.weight(1f), openFunctions)
            }
        }
        item {
            SectionTitle("YOUR SPACE")
            InfoCard("Daily Planner", "Tasks, reminders and daily notes")
            InfoCard("Memory", "Your saved preferences and important details")
        }
        item { Text("Local chat and history are active. AI provider connection is not enabled yet.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
}

@Composable
private fun QuickAction(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(56.dp), shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
        Icon(icon, null, tint = Gold); Spacer(Modifier.width(6.dp)); Text(title, fontSize = 11.sp)
    }
}

@Composable
private fun ChatScreen(dao: ChatMessageDao, modifier: Modifier = Modifier) {
    val messages by dao.observeAll().collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxSize().background(Ink).padding(16.dp)) {
        Text("Meher Chat", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Your messages are saved on this phone. AI connection is the next integration step.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        MessageList(messages, Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Write a message…", color = Muted) }, singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val value = draft.trim()
                    if (value.isNotEmpty()) { scope.launch { dao.insert(ChatMessage(text = value, sender = "user")) }; draft = "" }
                }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = Muted,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = {
                val value = draft.trim()
                if (value.isNotEmpty()) { scope.launch { dao.insert(ChatMessage(text = value, sender = "user")) }; draft = "" }
            }) { Icon(Icons.Default.Send, "Send", tint = Gold) }
        }
    }
}

@Composable
private fun MessageList(messages: List<ChatMessage>, modifier: Modifier = Modifier) {
    if (messages.isEmpty()) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text("Start your first conversation.", color = Muted) }
    } else {
        LazyColumn(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp),
            contentPadding = PaddingValues(vertical = 8.dp)) {
            items(messages, key = { it.id }) { message ->
                val isUser = message.sender == "user"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
                    Surface(color = if (isUser) Color(0xFF34304A) else Panel,
                        shape = RoundedCornerShape(18.dp), modifier = Modifier.widthIn(max = 300.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(message.text, color = Color.White)
                            Text(if (isUser) "You" else "Meher", color = Muted, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(dao: ChatMessageDao, modifier: Modifier = Modifier) {
    val messages by dao.observeAll().collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }
    val filtered = messages.filter { it.text.contains(query, ignoreCase = true) }
    Column(modifier.fillMaxSize().background(Ink).padding(16.dp)) {
        Text("Conversation History", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("${messages.size} saved messages on this device", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search messages…") }, singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, null) })
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(if (messages.isEmpty()) "Your conversations will appear here." else "No matching messages.", color = Muted)
            }
        } else MessageList(filtered, Modifier.weight(1f))
        Text("Note: this version stores individual messages, not separate named chat threads or voice transcripts yet.", color = Muted, fontSize = 11.sp)
    }
}

private val functionNames = listOf(
    "Daily Planner" to "Plan your day and priorities",
    "To-do List" to "Keep track of tasks",
    "Notes & Journal" to "Write and organize notes",
    "Reminders" to "Manage things to remember",
    "Stories & Storytelling" to "Create original stories",
    "Poetry & Shayari" to "Write poetry and shayari",
    "Quiz, Puzzle & Paheli" to "Practice with fun questions",
    "Mood Journal" to "Record daily reflections",
    "Sketch Studio" to "Creative sketch workspace",
    "Image Visualizer" to "Image tools and visual ideas",
    "Creative Studio" to "Your creative workspace",
    "Personal Dashboard" to "Your personal overview"
)

@Composable
private fun FunctionScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().background(Ink).padding(16.dp),
        contentPadding = PaddingValues(bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Function", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Your tools, together in one place.", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }
        items(functionNames) { (name, desc) ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Gold)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(desc, color = Muted, fontSize = 12.sp)
                    }
                    Text("Planned", color = Muted, fontSize = 10.sp)
                }
            }
        }
        item { Text("These module entries are the agreed navigation structure; their data and actions will be implemented in the next feature pass.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun SettingsScreen(context: Context, modifier: Modifier = Modifier) {
    val prefs = remember { context.getSharedPreferences("meher_settings", Context.MODE_PRIVATE) }
    var section by remember { mutableStateOf<String?>(null) }
    val sections = listOf(
        "Your Profile" to "Your name and personal context",
        "Your Assistant" to "Assistant name, personality and language",
        "Connections" to "Gemini and Groq provider setup",
        "Voice & Language" to "Voice preferences and speaking speed",
        "Chats & Memory" to "Conversation and memory controls",
        "App Settings" to "Look & Feel, phone features and preferences",
        "About" to "Privacy, app information and support"
    )
    if (section == null) {
        LazyColumn(modifier.fillMaxSize().background(Ink).padding(16.dp),
            contentPadding = PaddingValues(bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("Settings", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Make Meher feel and work the way you prefer.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
            }
            items(sections) { (name, desc) ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { section = name }) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(desc, color = Muted, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Gold)
                    }
                }
            }
        }
    } else {
        Column(modifier.fillMaxSize().background(Ink).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { section = null }) { Icon(Icons.Default.ArrowBack, "Back", tint = Gold) }
                Text(section!!, color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            when (section) {
                "Your Profile" -> ProfileSettings(prefs)
                "Your Assistant" -> AssistantSettings(prefs)
                "Connections" -> ConnectionsSettings()
                "Voice & Language" -> VoiceSettings(prefs)
                "Chats & Memory" -> InfoSettings("Chat history is stored locally in Room. The History tab currently lists saved messages. Editable smart memories and voice transcripts are not implemented yet.")
                "App Settings" -> InfoSettings("Look & Feel, themes, orb and character selection, motion controls, voice keyboard, broadcast rooms and phone-control permissions are scheduled for implementation. No system controls or overlays are active in this build.")
                "About" -> InfoSettings("Meher AI · Version 0.3.1 foundation. Local-first prototype. AI providers are not connected. Your current messages remain stored on this device.")
            }
        }
    }
}

@Composable
private fun ProfileSettings(prefs: android.content.SharedPreferences) {
    var name by remember { mutableStateOf(prefs.getString("profile_name", "") ?: "") }
    var bio by remember { mutableStateOf(prefs.getString("profile_bio", "") ?: "") }
    var status by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Your profile is stored locally on this device.", color = Muted, fontSize = 12.sp)
        OutlinedTextField(
            value = name, onValueChange = { name = it; status = "" },
            modifier = Modifier.fillMaxWidth(), label = { Text("Preferred name") }, singleLine = true
        )
        OutlinedTextField(
            value = bio, onValueChange = { bio = it; status = "" },
            modifier = Modifier.fillMaxWidth(), label = { Text("About me") }, minLines = 4
        )
        Button(
            onClick = {
                prefs.edit().putString("profile_name", name.trim())
                    .putString("profile_bio", bio.trim()).apply()
                status = "Profile saved on this device."
            },
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
        ) { Text("Save profile") }
        OutlinedButton(onClick = {
            prefs.edit().remove("profile_name").remove("profile_bio").apply()
            name = ""; bio = ""; status = "Profile cleared from this device."
        }) { Text("Clear profile", color = Color.White) }
        if (status.isNotBlank()) Text(status, color = Gold, fontSize = 12.sp)
        Text(
            "You can edit or clear these fields at any time. Profile details are not sent to an AI provider in this build.",
            color = Muted, fontSize = 11.sp
        )
    }
}

@Composable
private fun AssistantSettings(prefs: android.content.SharedPreferences) {
    var assistantName by remember { mutableStateOf(prefs.getString("assistant_name", "Meher") ?: "Meher") }
    var mode by remember { mutableStateOf(prefs.getString("assistant_mode", "Meher Mode") ?: "Meher Mode") }
    var language by remember { mutableStateOf(prefs.getString("assistant_language", "Auto Detect") ?: "Auto Detect") }
    var personality by remember { mutableStateOf(prefs.getString("custom_personality", "") ?: "") }
    var status by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = assistantName, onValueChange = { assistantName = it; status = "" },
            modifier = Modifier.fillMaxWidth(), label = { Text("Assistant name") }, singleLine = true
        )
        Text("Personality", color = Gold, fontWeight = FontWeight.SemiBold)
        listOf("Meher Mode", "Best Friend Mode", "Custom Personality").forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = mode == option,
                    onClick = { mode = option; status = "" },
                    colors = RadioButtonDefaults.colors(selectedColor = Gold)
                )
                Text(option, color = Color.White)
            }
        }
        if (mode == "Custom Personality") {
            OutlinedTextField(
                value = personality, onValueChange = { personality = it; status = "" },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Describe your assistant's personality") }, minLines = 3
            )
            Text("Write the tone and behaviour you want, such as calm, funny, thoughtful or motivating.", color = Muted, fontSize = 11.sp)
        }
        Text("Preferred language", color = Gold, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text(language, color = Color.White)
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(expanded, { expanded = false }) {
                listOf("Auto Detect", "Hindi", "Hinglish", "English", "Urdu").forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = { language = it; expanded = false; status = "" })
                }
            }
        }
        Button(
            onClick = {
                prefs.edit()
                    .putString("assistant_name", assistantName.trim().ifBlank { "Meher" })
                    .putString("assistant_mode", mode)
                    .putString("assistant_language", language)
                    .putString("custom_personality", personality.trim())
                    .apply()
                assistantName = assistantName.trim().ifBlank { "Meher" }
                status = "Assistant preferences saved on this device."
            },
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
        ) { Text("Save assistant settings") }
        OutlinedButton(onClick = {
            prefs.edit().remove("assistant_name").remove("assistant_mode")
                .remove("assistant_language").remove("custom_personality").apply()
            assistantName = "Meher"; mode = "Meher Mode"; language = "Auto Detect"; personality = ""
            status = "Assistant settings reset to defaults."
        }) { Text("Reset to defaults", color = Color.White) }
        if (status.isNotBlank()) Text(status, color = Gold, fontSize = 12.sp)
        Text(
            "These preferences are saved locally. They will guide AI replies after a provider is connected; AI replies are not connected in this build yet.",
            color = Muted, fontSize = 11.sp
        )
    }
}

@Composable
private fun ConnectionsSettings() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard("Gemini · Voice", "Gemini Live will be used for real-time voice conversations.")
        InfoCard("Groq · Text chat", "Groq will be used for text conversations. Multiple user keys and rotation are planned.")
        Text("API keys are not stored or transmitted by this build. Secure local key storage and connection testing must be added before enabling key entry.", color = Muted, fontSize = 12.sp)
        Text("Status: Not connected", color = Gold, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun VoiceSettings(prefs: android.content.SharedPreferences) {
    var speed by remember { mutableFloatStateOf(prefs.getFloat("voice_speed", 1f)) }
    var language by remember { mutableStateOf(prefs.getString("voice_language", "Auto Detect") ?: "Auto Detect") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Speaking speed · ${"%.1f".format(speed)}×", color = Color.White)
        Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.7f..1.5f,
            colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold))
        Text("Voice language", color = Gold, fontWeight = FontWeight.SemiBold)
        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(language, color = Color.White); Icon(Icons.Default.ArrowDropDown, null) }
            DropdownMenu(expanded, { expanded = false }) {
                listOf("Auto Detect", "Hindi", "Hinglish", "English", "Urdu").forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = { language = it; expanded = false })
                }
            }
        }
        Button(onClick = { prefs.edit().putFloat("voice_speed", speed).putString("voice_language", language).apply() },
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)) { Text("Save voice preferences") }
        Text("Voice conversation is not connected in this build.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun InfoSettings(text: String) {
    Text(text, color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
}

@Composable
private fun InfoCard(title: String, subtitle: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
        colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}
