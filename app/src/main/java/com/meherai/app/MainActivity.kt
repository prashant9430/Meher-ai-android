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
        modifier = modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF15182A), Ink, Ink)))
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 34.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("MEHER AI", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(10.dp))
            Text("Hello, welcome back.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            Text("Your personal AI space.", color = Muted, fontSize = 15.sp)
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(190.dp)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF34304A), Color(0xFF171D31), Color(0xFF242034))),
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(78.dp).background(Color(0x33E8C477), RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Gold, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Meher", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ready when you are", color = Muted, fontSize = 13.sp)
                }
            }
        }
        item {
            Text("QUICK ACTIONS", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("Start chat", Icons.Default.Chat, Modifier.weight(1f), openChat)
                QuickAction("Voice mode", Icons.Default.Mic, Modifier.weight(1f)) { }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("Analyze image", Icons.Default.Image, Modifier.weight(1f)) { }
                QuickAction("Add task", Icons.Default.AddTask, Modifier.weight(1f)) { }
            }
        }
        item {
            Text("YOUR SPACE", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            InfoCard("Planner", "Tasks, reminders and daily notes")
            InfoCard("Memory", "Review the things Meher remembers")
        }
        item {
            Text("Milestone 1 · Local chat history is ready. AI connection is next.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun QuickAction(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
    ) {
        Icon(icon, null, tint = Gold)
        Spacer(Modifier.width(7.dp))
        Text(title, fontSize = 12.sp)
    }
}

@Composable
private fun ChatScreen(dao: com.meherai.app.data.ChatMessageDao, modifier: Modifier = Modifier) {
    val messages by dao.observeAll().collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(modifier.fillMaxSize().background(Ink).padding(16.dp)) {
        Text("Meher Chat", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Messages are saved on this phone. AI is not connected yet.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))

        if (messages.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Start your first conversation.", color = Muted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    val isUser = message.sender == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (isUser) Color(0xFF34304A) else Panel,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Text(message.text, color = Color.White, modifier = Modifier.padding(13.dp))
                        }
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Write a message…", color = Muted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val text = draft.trim()
                    if (text.isNotEmpty()) {
                        scope.launch { dao.insert(ChatMessage(text = text, sender = "user")) }
                        draft = ""
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = Muted,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White
                )
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val text = draft.trim()
                    if (text.isNotEmpty()) {
                        scope.launch { dao.insert(ChatMessage(text = text, sender = "user")) }
                        draft = ""
                    }
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Gold)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(name: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(Ink), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name, color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("This module will be built in the next milestone.", color = Muted)
        }
    }
}
