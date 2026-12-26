package com.meherai.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meherai.app.ai.ChatEngine
import com.meherai.app.ai.VoiceSession
import com.meherai.app.ai.WriterEngine
import com.meherai.app.data.ChatMessage
import com.meherai.app.data.ChatMessageDao
import com.meherai.app.data.MeherDatabase
import com.meherai.app.settings.MeherSettings
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private val Ink = Color(0xFF090B14)
private val Panel = Color(0xFF151A2A)
private val Gold = Color(0xFFE8C477)
private val Muted = Color(0xFFAAB1C4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = MeherDatabase.getInstance(applicationContext)
        setContent { MeherApp(db, applicationContext) }
    }
}

@Composable
fun MeherApp(db: MeherDatabase, context: Context) {
    val dao = db.chatMessageDao()
    val settings = remember { MeherSettings(context) }
    val engine = remember { ChatEngine(dao, settings) }
    val writer = remember { WriterEngine(settings) }
    var selected by remember { mutableStateOf("HOME") }
    var splashVisible by remember { mutableStateOf(true) }
    var onboarded by remember { mutableStateOf(settings.onboarded || settings.hasGroqKey()) }
    LaunchedEffect(Unit) {
        // Room is already opened by MainActivity. Keep the branded intro brief,
        // then reveal the app instead of leaving users on an endless fake loader.
        delay(2450)
        splashVisible = false
    }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Gold,
        onPrimary = Ink, onBackground = Color.White, onSurface = Color.White
    )) {
        if (splashVisible) {
            CosmicSplashScreen()
        } else if (!onboarded) {
            OnboardingScreen(settings, engine) {
                onboarded = true
                selected = "CHAT"
            }
        } else Scaffold(
            containerColor = Ink,
            bottomBar = {
                FloatingNavigationBar(selected) { selected = it }
            }
        ) { padding ->
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInHorizontally(tween(320)) { full -> full / 14 })
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "tabContent"
            ) { tab ->
                when (tab) {
                    "HOME" -> HomeScreen(db, Modifier.padding(padding), { selected = "CHAT" }, { selected = "FUNCTION" }, settings.hasGroqKey())
                    "CHAT" -> ChatScreen(dao, engine, settings, Modifier.padding(padding), { selected = "SETTING" })
                    "HISTORY" -> HistoryScreen(dao, Modifier.padding(padding))
                    "FUNCTION" -> FunctionScreen(db, writer, Modifier.padding(padding))
                    else -> SettingsScreen(context, settings, engine, dao, Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun CosmicSplashScreen() {
    val motion = rememberInfiniteTransition(label = "splashMotion")
    val floatY by motion.animateFloat(
        initialValue = -7f, targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "characterFloat"
    )
    val glow by motion.animateFloat(
        initialValue = 0.22f, targetValue = 0.62f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "characterGlow"
    )
    val ringRotation by motion.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = androidx.compose.animation.core.LinearEasing)),
        label = "ringRotation"
    )
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = 1f, animationSpec = tween(2250, easing = FastOutSlowInEasing), label = "splashProgress"
    )

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF080714), Color(0xFF17102D), Color(0xFF080914)))
        )
    ) {
        // Soft cosmic light fields behind the character.
        Box(Modifier.align(Alignment.Center).size(330.dp).background(
            Brush.radialGradient(listOf(Color(0x665D2DAD).copy(alpha = glow), Color.Transparent)), CircleShape
        ))
        Box(Modifier.align(Alignment.Center).size(292.dp).graphicsLayer { rotationZ = ringRotation }
            .border(1.dp, Brush.sweepGradient(listOf(Color.Transparent, Color(0xFF8A4DFF), Gold, Color.Transparent)), CircleShape))
        Box(Modifier.align(Alignment.Center).size(316.dp).graphicsLayer { rotationZ = -ringRotation * 0.55f }
            .border(1.dp, Brush.sweepGradient(listOf(Color.Transparent, Color(0xFF3B8DFF), Color(0xFFB65CFF), Color.Transparent)), CircleShape))

        Column(
            Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("MEHER AI", color = Gold, fontSize = 31.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                Spacer(Modifier.height(6.dp))
                Text("ADVANCED AI ASSISTANT", color = Color(0xFFD8CDEB), fontSize = 10.sp, letterSpacing = 2.2.sp)
                Spacer(Modifier.height(13.dp))
                Box(Modifier.width(92.dp).height(2.dp).background(
                    Brush.horizontalGradient(listOf(Color.Transparent, Gold, Color(0xFF9A62FF), Color.Transparent)), RoundedCornerShape(50)
                ))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    Box(Modifier.size(286.dp).background(Color(0x225E39A8), CircleShape))
                    Image(
                        painter = painterResource(id = R.drawable.meher_splash_girl),
                        contentDescription = "Meher AI character",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(width = 252.dp, height = 326.dp)
                            .offset(y = floatY.dp)
                            .graphicsLayer { shadowElevation = 28f; shape = RoundedCornerShape(34.dp); clip = true }
                            .border(1.5.dp, Brush.linearGradient(listOf(Gold, Color(0xFF9C62FF), Color(0xFF4A9DFF))), RoundedCornerShape(34.dp))
                    )
                    Box(Modifier.align(Alignment.BottomCenter).offset(y = 16.dp).width(188.dp).height(18.dp)
                        .background(Color(0x665D2DAD).copy(alpha = glow), RoundedCornerShape(50)))
                }
                Spacer(Modifier.height(25.dp))
                Text("Meher AI", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Chat · Voice · Tools, ready in a moment.", color = Color(0xFFBDB5D0), fontSize = 13.sp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp), color = Gold, strokeWidth = 2.5.dp,
                        trackColor = Color(0xFF38294F)
                    )
                    Text("Starting Meher…", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(17.dp))
                Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)).background(Color(0xFF332447))) {
                    Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(Gold, Color(0xFFFFDCA0), Color(0xFF9C62FF))), RoundedCornerShape(50)))
                }
                Spacer(Modifier.height(17.dp))
                Text("CHAT  •  VOICE  •  TOOLS  •  CREATE", color = Color(0xFF9E93B7), fontSize = 9.sp, letterSpacing = 1.5.sp)
            }
        }
    }
}

/**
 * The floating pill navigation from his UI/UX pass (v0.4.0 zip): translucent
 * bar, gold active tab, spring scale on the selected icon.
 */
@Composable
private fun FloatingNavigationBar(selected: String, onSelect: (String) -> Unit) {
    val tabs = listOf(
        Triple("HOME", Icons.Default.Home, "Home"),
        Triple("CHAT", Icons.Default.ChatBubbleOutline, "Chat"),
        Triple("HISTORY", Icons.Default.History, "History"),
        Triple("FUNCTION", Icons.Default.AutoAwesome, "Function"),
        Triple("SETTING", Icons.Default.Settings, "Setting")
    )
    Surface(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(25.dp),
        color = Color(0xF21A1B2B),
        border = BorderStroke(1.dp, Color(0x338E69C8)),
        shadowElevation = 14.dp
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { tab ->
                val key = tab.first
                val icon = tab.second
                val label = tab.third
                val active = selected == key
                val scale by animateFloatAsState(
                    if (active) 1.12f else 1f,
                    spring(dampingRatio = 0.55f),
                    label = "navScale"
                )
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(key) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
                            .background(
                                if (active) Color(0x333F3470) else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 13.dp, vertical = 5.dp)
                    ) {
                        Icon(icon, label, tint = if (active) Gold else Muted, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        label,
                        color = if (active) Gold else Muted,
                        fontSize = 9.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

/**
 * Home hero from his design: gradient card, breathing orb core and one clear
 * action. The orb is Meher's core, as he described it.
 */
@Composable
private fun HeroOrbCard(openChat: () -> Unit) {
    val motion = rememberInfiniteTransition(label = "homeOrb")
    val orbScale by motion.animateFloat(
        0.96f, 1.045f, infiniteRepeatable(tween(1700), RepeatMode.Reverse), label = "orbScale"
    )
    val glow by motion.animateFloat(
        0.22f, 0.55f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "orbGlow"
    )
    Surface(
        Modifier.fillMaxWidth().height(220.dp),
        shape = RoundedCornerShape(29.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0x668E69C8))
    ) {
        Box(
            Modifier.background(
                Brush.linearGradient(listOf(Color(0xFF382B59), Color(0xFF171A31), Color(0xFF211A36)))
            )
        ) {
            Box(
                Modifier.align(Alignment.CenterEnd).size(210.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0x667F55D9).copy(alpha = glow), Color.Transparent)
                        ), CircleShape
                    )
            )
            Row(
                Modifier.fillMaxSize().padding(17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR AI COMPANION", color = Color(0xFFD8C9F5), fontSize = 9.sp, letterSpacing = 1.7.sp)
                    Text("Hello, I'm Meher", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Chat, voice aur roz ke kaam —\nsab ek jagah.", color = Color(0xFFC2B9D5), fontSize = 12.sp, lineHeight = 18.sp)
                    Button(
                        onClick = openChat,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text("Talk to Meher", fontSize = 11.sp)
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.ArrowForward, null, Modifier.size(14.dp))
                    }
                }
                Box(
                    Modifier.size(118.dp).graphicsLayer { scaleX = orbScale; scaleY = orbScale },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size(116.dp)
                            .border(1.dp, Color(0x88C29BFF), CircleShape)
                            .background(Color(0x225F4A9B), CircleShape)
                    )
                    Box(
                        Modifier.size(83.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFB9A0FF), Color(0xFF6546A4), Color(0xFF17152B))
                                ), CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    db: MeherDatabase,
    modifier: Modifier,
    openChat: () -> Unit,
    openFunctions: () -> Unit,
    aiConnected: Boolean = false
) {
    val messages by db.chatMessageDao().observeAll().collectAsState(initial = emptyList())
    val tasks by db.taskDao().observeAll().collectAsState(initial = emptyList())
    val notes by db.noteDao().observeAll().collectAsState(initial = emptyList())

    LazyColumn(
        modifier = modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF12162A), Ink, Ink)))
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 26.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("MEHER AI", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Spacer(Modifier.height(6.dp))
                Text("Advanced AI assistant", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(9.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(7.dp).background(
                            if (aiConnected) Color(0xFF4ADE80) else Color(0xFFF59E0B), CircleShape
                        )
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (aiConnected) "Groq connected · ready"
                        else "Groq key chahiye — Settings > Connections",
                        color = Muted, fontSize = 11.sp
                    )
                }
            }
        }
        item { HeroOrbCard(openChat) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard("Messages", messages.size.toString(), Modifier.weight(1f))
                StatCard("Baaki kaam", tasks.count { !it.done }.toString(), Modifier.weight(1f))
                StatCard("Notes", notes.size.toString(), Modifier.weight(1f))
            }
        }
        item {
            SectionTitle("TOOLS")
            Spacer(Modifier.height(9.dp))
            ToolTileRow(
                listOf(
                    Triple("To-do & Planner", Icons.Default.Checklist, openFunctions),
                    Triple("Notes & Journal", Icons.Default.EditNote, openFunctions)
                )
            )
            Spacer(Modifier.height(9.dp))
            ToolTileRow(
                listOf(
                    Triple("AI kahani & shayari", Icons.Default.AutoAwesome, openFunctions),
                    Triple("Mood & Quiz", Icons.Default.Mood, openFunctions)
                )
            )
        }
        item {
            Text(
                "Voice: Chat tab ke mic se bol ke baat karein (Gemini key chahiye).",
                color = Muted, fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun HeroCard(openChat: () -> Unit) {
    val pulse = rememberInfiniteTransition(label = "heroPulse")
    val glow by pulse.animateFloat(
        initialValue = 0.18f, targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heroGlow"
    )
    val ring by pulse.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(16000, easing = androidx.compose.animation.core.LinearEasing)),
        label = "heroRing"
    )
    Box(
        Modifier.fillMaxWidth().height(212.dp)
            .background(
                Brush.linearGradient(listOf(Color(0xFF2A2440), Color(0xFF151B2E), Color(0xFF211C33))),
                RoundedCornerShape(28.dp)
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Gold.copy(alpha = 0.55f), Color(0xFF6D5BD0).copy(alpha = 0.35f), Color.Transparent)
                ),
                RoundedCornerShape(28.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.fillMaxSize().graphicsLayer { rotationZ = ring }
                        .border(
                            1.dp,
                            Brush.sweepGradient(
                                listOf(Color.Transparent, Gold.copy(alpha = glow), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                Box(
                    Modifier.size(70.dp).background(Color(0x22E8C477), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Gold, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Meher AI", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("Chat · Voice · Tools", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = openChat,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
            ) { Text("Chat shuru karein", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(vertical = 14.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ToolTileRow(tiles: List<Triple<String, androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>>) {
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        tiles.forEach { (title, icon, onClick) ->
            Card(
                modifier = Modifier.weight(1f).clickable { onClick() },
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Icon(icon, null, tint = Gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
}

@Composable
private fun QuickAction(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(56.dp).animateContentSize(), shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
        Icon(icon, null, tint = Gold); Spacer(Modifier.width(6.dp)); Text(title, fontSize = 11.sp)
    }
}

@Composable
private fun ChatScreen(
    dao: ChatMessageDao,
    engine: ChatEngine,
    settings: MeherSettings,
    modifier: Modifier = Modifier,
    openConnections: () -> Unit
) {
    val messages by dao.observeAll().collectAsState(initial = emptyList())
    val sending by engine.sending.collectAsState()
    val error by engine.error.collectAsState()
    val streaming by engine.streaming.collectAsState()
    var draft by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf(false) }
    var showVoice by remember { mutableStateOf(false) }
    var think by remember { mutableStateOf(false) }
    var thinkingStart by remember { mutableLongStateOf(0L) }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val haptic = rememberMeherHaptic()

    LaunchedEffect(copiedNotice) {
        if (copiedNotice) {
            delay(1600)
            copiedNotice = false
        }
    }

    fun submit() {
        val value = draft.trim()
        if (value.isEmpty() || sending) return
        draft = ""
        haptic(true)
        scope.launch { engine.send(value, think) }
    }

    LaunchedEffect(sending) {
        if (sending) thinkingStart = System.currentTimeMillis()
    }

    // A soft tick when her reply lands.
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty() && messages.last().sender != "user") haptic(false)
    }

    LaunchedEffect(messages.size, sending) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier.fillMaxSize().background(Ink).padding(horizontal = 16.dp).imePadding()) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Meher Chat", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Groq AI se juda hua. Baatein is phone me hi save hoti hain.", color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = { showVoice = !showVoice }) {
                Icon(if (showVoice) Icons.Default.Close else Icons.Default.Mic, "Voice chat", tint = if (showVoice) Gold else Muted)
            }
            IconButton(onClick = { showClearDialog = true }) {
                Icon(Icons.Default.DeleteOutline, "Clear chat", tint = Muted)
            }
        }
        if (showVoice) {
            VoicePanel(dao, settings, Modifier.weight(1f))
            return@Column
        }
        Spacer(Modifier.height(10.dp))
        if (messages.isEmpty() && !sending) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Gold, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Boliye, kya karna hai? Main sun rahi hoon.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(14.dp))
                    listOf("Aaj ka plan banao", "Shayari likho", "Quiz do", "Kuch samjhao").chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                            row.forEach { suggestion ->
                                OutlinedButton(
                                    onClick = { scope.launch { engine.send(suggestion) } },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) { Text(suggestion, fontSize = 11.sp) }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    MessageBubble(message) {
                        clipboard.setText(AnnotatedString(message.text))
                        copiedNotice = true
                    }
                }
                val live = streaming
                if (live != null && live.isNotEmpty()) {
                    item(key = "streaming") { StreamingBubble(live) }
                } else if (sending) {
                    item(key = "typing") { ThinkingCard(thinkingStart) }
                } else if (messages.lastOrNull()?.sender == "meher") {
                    item(key = "regenerate") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                val lastUser = messages.lastOrNull { it.sender == "user" }
                                if (lastUser != null) draft = lastUser.text
                            }) {
                                Icon(Icons.Default.Edit, null, tint = Muted, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Badlein", color = Muted, fontSize = 11.sp)
                            }
                            TextButton(onClick = { scope.launch { engine.regenerate(think) } }) {
                                Icon(Icons.Default.Refresh, null, tint = Muted, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Dobara likhein", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        val currentError = error
        if (currentError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3A2028)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(currentError, color = Color(0xFFFFDCDC), fontSize = 12.sp)
                    Row {
                        TextButton(onClick = { engine.clearError() }) {
                            Text("Theek hai", color = Gold, fontSize = 12.sp)
                        }
                        TextButton(onClick = openConnections) {
                            Text("Settings kholen", color = Gold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        if (copiedNotice) {
            Text("Copy ho gaya", color = Gold, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            FilterChip(
                selected = think,
                onClick = { think = !think },
                label = { Text(if (think) "Sochna: on" else "Sochna", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Psychology, null, modifier = Modifier.size(14.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Panel,
                    labelColor = Muted,
                    iconColor = Muted,
                    selectedContainerColor = Gold.copy(alpha = 0.18f),
                    selectedLabelColor = Gold,
                    selectedLeadingIconColor = Gold
                )
            )
            AssistChip(
                onClick = { showVoice = true },
                label = { Text("Voice", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Mic, null, modifier = Modifier.size(14.dp)) },
                colors = AssistChipDefaults.assistChipColors(containerColor = Panel, labelColor = Muted, leadingIconContentColor = Muted)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Write a message…", color = Muted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submit() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold, unfocusedBorderColor = Muted,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White
                )
            )
            Spacer(Modifier.width(6.dp))
            if (sending) {
                IconButton(onClick = { haptic(true); engine.stop() }) {
                    Icon(Icons.Default.Stop, "Rokein", tint = Gold)
                }
            } else {
                IconButton(onClick = { submit() }) {
                    Icon(Icons.Default.Send, "Send", tint = Gold)
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Chat clear karein?") },
            text = { Text("Saari saved baatein is phone se mit jayengi. Ye wapas nahi aayengi.") },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    scope.launch { engine.clearHistory() }
                }) { Text("Clear karein", color = Gold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Nahi", color = Color.White) }
            },
            containerColor = Panel
        )
    }
}

@Composable
private fun VoicePanel(dao: ChatMessageDao, settings: MeherSettings, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val session = remember { VoiceSession() }
    val state by session.state.collectAsState()
    val userText by session.userText.collectAsState()
    val modelText by session.modelText.collectAsState()
    val error by session.error.collectAsState()
    val level by session.level.collectAsState()
    var permissionDenied by remember { mutableStateOf(false) }
    var use3d by remember { mutableStateOf(true) }
    val haptic = rememberMeherHaptic()
    var keyMissing by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun saveTranscript() {
        if (saved) return
        val spoken = userText.trim()
        val answer = modelText.trim()
        if (spoken.isEmpty() && answer.isEmpty()) return
        saved = true
        scope.launch {
            if (spoken.isNotEmpty()) dao.insert(ChatMessage(text = spoken, sender = "user"))
            if (answer.isNotEmpty()) dao.insert(ChatMessage(text = answer, sender = "meher"))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            saveTranscript()
            session.stop()
        }
    }

    LaunchedEffect(state) {
        if (state == VoiceSession.State.IDLE) saveTranscript()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            session.connect(settings.geminiKey, settings.voicePrompt(), settings.voiceName, settings.speechLanguageCode())
        } else {
            permissionDenied = true
        }
    }

    fun toggle() {
        keyMissing = false
        if (session.isActive()) {
            session.stop()
            saveTranscript()
        } else {
            if (settings.geminiKey.isBlank()) {
                keyMissing = true
                return
            }
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) session.connect(settings.geminiKey, settings.voicePrompt(), settings.voiceName, settings.speechLanguageCode())
            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val pulse = rememberInfiniteTransition(label = "voicePulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 0.96f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "micPulse"
    )

    Column(
        modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            when (state) {
                VoiceSession.State.CONNECTING -> "Meher se connection ban raha hai…"
                VoiceSession.State.LISTENING -> "Sun rahi hoon… boliye"
                VoiceSession.State.SPEAKING -> "Meher bol rahi hai — beech me boliye to ruk jayegi"
                VoiceSession.State.ERROR -> "Kuch galat hua"
                else -> "Voice chat"
            },
            color = Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
        )
        if (use3d) {
            Spacer(Modifier.height(8.dp))
            MeherStage(
                state = when (state) {
                    VoiceSession.State.SPEAKING -> Presence.SPEAKING
                    VoiceSession.State.CONNECTING -> Presence.THINKING
                    VoiceSession.State.LISTENING -> Presence.LISTENING
                    else -> Presence.IDLE
                },
                level = level,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AssistChip(
                onClick = { haptic(false); use3d = !use3d },
                label = { Text(if (use3d) "3D: on" else "3D: off", fontSize = 11.sp) },
                colors = AssistChipDefaults.assistChipColors(containerColor = Panel, labelColor = Muted)
            )
            if (session.isActive()) {
                VoiceWaveform(speaking = state == VoiceSession.State.SPEAKING, level = level)
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.size(112.dp)
                .graphicsLayer {
                    val active = session.isActive()
                    scaleX = if (active) pulseScale else 1f
                    scaleY = if (active) pulseScale else 1f
                }
                .background(
                    if (session.isActive()) Color(0x33E8C477) else Panel,
                    CircleShape
                )
                .clickable { toggle() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (session.isActive()) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = "Mic",
                tint = Gold,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (session.isActive()) "Band karne ke liye dabayein" else "Bolne ke liye dabayein",
            color = Muted, fontSize = 11.sp
        )
        Spacer(Modifier.height(14.dp))
        if (keyMissing) {
            Text(
                "Voice ke liye Gemini API key chahiye. Settings > Connections me daalein.",
                color = Color(0xFFFFB4B4), fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
        }
        if (permissionDenied) {
            Text(
                "Mic ki permission nahi mili. Phone ki Settings > Apps > Meher AI > Permissions me Microphone chalu karein.",
                color = Color(0xFFFFB4B4), fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
        }
        error?.let {
            Text(it, color = Color(0xFFFFB4B4), fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
        }
        if (modelText.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Meher", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text(modelText, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (userText.isNotEmpty()) {
            Text("Aap: $userText", color = Color(0xFFD8CDEB), fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Voice baat Chat history me save ho jaati hai. Gemini free tier par ek session 10 minute tak chalta hai.",
            color = Muted, fontSize = 10.sp
        )
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, onCopy: () -> Unit = {}) {
    val isUser = message.sender == "user"
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 18.dp)
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) Color(0xFF34304A) else Color(0xFF1A2033),
            shape = shape,
            border = if (isUser) null else BorderStroke(1.dp, Gold.copy(alpha = 0.22f)),
            modifier = Modifier.widthIn(max = 300.dp).clickable { onCopy() }
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(message.text, color = Color.White)
                Text(if (isUser) "You" else "Meher", color = Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val motion = rememberInfiniteTransition(label = "typingDots")
    val first by motion.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dot1"
    )
    val second by motion.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dot2"
    )
    val third by motion.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dot3"
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.padding(horizontal = 2.dp).size(7.dp).background(Gold.copy(alpha = first), CircleShape))
                Box(Modifier.padding(horizontal = 2.dp).size(7.dp).background(Gold.copy(alpha = second), CircleShape))
                Box(Modifier.padding(horizontal = 2.dp).size(7.dp).background(Gold.copy(alpha = third), CircleShape))
            }
        }
    }
}

@Composable
private fun StreamingBubble(text: String) {
    val shimmer = rememberInfiniteTransition(label = "caret")
    val caretAlpha by shimmer.animateFloat(
        initialValue = 0.15f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "caretAlpha"
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            color = Panel,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f)),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    buildAnnotatedString {
                        append(text)
                        appendInlineContent("caret", "\u258D")
                    },
                    color = Color.White,
                    inlineContent = mapOf(
                        "caret" to InlineTextContent(
                            Placeholder(12.sp, 17.sp, PlaceholderVerticalAlign.TextCenter)
                        ) {
                            Box(
                                Modifier
                                    .size(width = 7.dp, height = 15.dp)
                                    .background(Gold.copy(alpha = caretAlpha), RoundedCornerShape(2.dp))
                            )
                        }
                    )
                )
                Text("Meher likh rahi hai…", color = Muted, fontSize = 9.sp)
            }
        }
    }
}

/**
 * Gold-tinted thinking card with a live timer. It shows while Meher prepares
 * the answer and collapses the moment the first token arrives.
 */
@Composable
private fun ThinkingCard(startedAt: Long) {
    var elapsed by remember { mutableLongStateOf(0L) }
    LaunchedEffect(startedAt) {
        val from = if (startedAt == 0L) System.currentTimeMillis() else startedAt
        while (true) {
            elapsed = System.currentTimeMillis() - from
            delay(120)
        }
    }
    val seconds = elapsed / 1000.0
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            color = Gold.copy(alpha = 0.10f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Gold, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Soch raha hoon…", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(10.dp))
                    Text(String.format("%.1fs", seconds), color = Muted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(7.dp))
                listOf(
                    "Sawaal samajh raha hoon" to 0.0,
                    "Jawab ke points chun raha hoon" to 0.9,
                    "Likhna shuru kar raha hoon" to 2.0
                ).forEach { pair ->
                    val label = pair.first
                    val visible = seconds >= pair.second
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 1.dp)) {
                        Box(
                            Modifier.size(4.dp).background(
                                if (visible) Gold else Muted.copy(alpha = 0.35f), CircleShape
                            )
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            label,
                            color = if (visible) Color.White.copy(alpha = 0.9f) else Muted.copy(alpha = 0.55f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceWaveform(speaking: Boolean, level: Float = 0f) {
    val motion = rememberInfiniteTransition(label = "wave")
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(30.dp)
    ) {
        repeat(9) { index ->
            val wave by motion.animateFloat(
                initialValue = 0.2f, targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(if (speaking) 300 else 620, delayMillis = index * 55, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse
                ),
                label = "bar$index"
            )
            // real loudness pushes the bars up; the animation keeps them alive
            val height = (0.18f + 0.82f * level) * wave
            Box(
                Modifier.width(4.dp).height((30 * height).dp)
                    .background(Gold.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
            )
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

@Composable
private fun FunctionScreen(db: MeherDatabase, writer: WriterEngine, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf<String?>(null) }
    val current = open
    if (current == null) {
        Box(modifier) { ToolList { open = it } }
        return
    }
    val back: () -> Unit = { open = null }
    Box(modifier) {
        when (current) {
            "todo" -> TodoTool(db, onBack = back)
            "reminder" -> ReminderTool(db, onBack = back)
            "calc" -> CalculatorTool(onBack = back)
            "planner" -> PlannerTool(db, onBack = back)
            "notes" -> NotesTool(db, onBack = back)
            "mood" -> MoodTool(db, onBack = back)
            "dashboard" -> DashboardTool(db, onBack = back)
            "story" -> WriterTool("story", "Stories & Storytelling", "Kis baare me kahani chahiye?", writer, back)
            "poem" -> WriterTool("poem", "Poetry & Shayari", "Kis baare me shayari chahiye?", writer, back)
            "quiz" -> WriterTool("quiz", "Quiz, Puzzle & Paheli", "Kis topic par quiz chahiye?", writer, back)
            else -> ToolList { open = it }
        }
    }
}

@Composable
private fun SettingsScreen(context: Context, settings: MeherSettings, engine: ChatEngine, dao: ChatMessageDao, modifier: Modifier = Modifier) {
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
                var shown by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { shown = true }
                AnimatedVisibility(visible = shown, enter = fadeIn(tween(300)) + slideInVertically(initialOffsetY = { it / 6 }, animationSpec = tween(300))) {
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
                "Connections" -> ConnectionsSettings(engine, settings)
                "Voice & Language" -> VoiceSettings(prefs)
                "Chats & Memory" -> ChatsMemorySettings(dao)
                "App Settings" -> AppSettings(context, settings, dao)
                "About" -> AboutSettings(context)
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
    var mode by remember {
        val saved = prefs.getString("assistant_mode", "Balanced") ?: "Balanced"
        mutableStateOf(
            when (saved) {
                "Meher Mode" -> "Balanced"
                "Best Friend Mode" -> "Friendly"
                "Custom Personality" -> "Custom"
                else -> saved
            }
        )
    }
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
        listOf("Balanced", "Friendly", "Custom").forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = mode == option,
                    onClick = { mode = option; status = "" },
                    colors = RadioButtonDefaults.colors(selectedColor = Gold)
                )
                Text(option, color = Color.White)
            }
        }
        if (mode == "Custom") {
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
            assistantName = "Meher"; mode = "Balanced"; language = "Auto Detect"; personality = ""
            status = "Assistant settings reset to defaults."
        }) { Text("Reset to defaults", color = Color.White) }
        if (status.isNotBlank()) Text(status, color = Gold, fontSize = 12.sp)
        Text(
            "Ye preferences is phone me save hoti hain aur agle reply se hi lagti hain. Groq key Settings > Connections me chahiye.",
            color = Muted, fontSize = 11.sp
        )
    }
}

@Composable
private fun ConnectionsSettings(engine: ChatEngine, settings: MeherSettings) {
    var groqKey by remember { mutableStateOf(settings.groqKey) }
    var geminiKey by remember { mutableStateOf(settings.geminiKey) }
    var model by remember { mutableStateOf(settings.groqModel) }
    var revealKey by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var modelMenu by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var statusOk by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard("Groq · Text chat", "Free Groq key se Meher ke text jawab chalte hain.")

        OutlinedTextField(
            value = groqKey,
            onValueChange = { groqKey = it; status = "" },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Groq API key") },
            singleLine = true,
            visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { revealKey = !revealKey }) {
                    Icon(
                        if (revealKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Show or hide key",
                        tint = Muted
                    )
                }
            }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    settings.groqKey = groqKey
                    groqKey = settings.groqKey
                    statusOk = settings.hasGroqKey()
                    status = if (settings.hasGroqKey()) "Key save ho gayi. Ab Chat tab me baat karein."
                    else "Key khali hai."
                },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
            ) { Text("Save key") }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        testing = true
                        val result = engine.testConnection(groqKey)
                        statusOk = result.contains("theek hai")
                        status = result
                        testing = false
                    }
                },
                enabled = !testing
            ) {
                if (testing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Gold, strokeWidth = 2.dp)
                } else {
                    Text("Test connection", color = Color.White)
                }
            }
        }

        Text("Model", color = Gold, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { modelMenu = true }) {
                Text(model, color = Color.White, fontSize = 12.sp)
                Icon(Icons.Default.ArrowDropDown, null, tint = Gold)
            }
            DropdownMenu(expanded = modelMenu, onDismissRequest = { modelMenu = false }) {
                MeherSettings.GROQ_MODELS.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontSize = 13.sp) },
                        onClick = {
                            model = option
                            settings.groqModel = option
                            modelMenu = false
                            statusOk = true
                            status = "Model set: $option"
                        }
                    )
                }
            }
        }

        if (status.isNotBlank()) {
            Text(status, color = if (statusOk) Gold else Color(0xFFFFB4B4), fontSize = 12.sp)
        }

        Spacer(Modifier.height(4.dp))
        InfoCard("Gemini · Voice", "Voice baat ke liye Gemini key. Voice agle phase me chalu hoga.")
        OutlinedTextField(
            value = geminiKey,
            onValueChange = { geminiKey = it; status = "" },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Gemini API key") },
            singleLine = true,
            visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    settings.geminiKey = geminiKey
                    geminiKey = settings.geminiKey
                    statusOk = true
                    status = "Gemini key save ho gayi."
                },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
            ) { Text("Save Gemini key") }
            OutlinedButton(onClick = {
                settings.groqKey = ""
                settings.geminiKey = ""
                groqKey = ""
                geminiKey = ""
                statusOk = true
                status = "Dono keys is phone se hata di gayi."
            }) { Text("Clear keys", color = Color.White) }
        }

        Text(
            "Keys sirf is phone me save hoti hain aur repo me kabhi nahi jaati. Groq free key console.groq.com se, Gemini free key aistudio.google.com se milti hai.",
            color = Muted, fontSize = 11.sp
        )
        Text(
            if (settings.hasGroqKey()) "Status: Groq connected" else "Status: Groq not connected",
            color = if (settings.hasGroqKey()) Gold else Muted,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ChatsMemorySettings(dao: ChatMessageDao) {
    val messages by dao.observeAll().collectAsState(initial = emptyList())
    var confirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard("Saved messages", "${messages.size} messages is phone me save hain")
        Text(
            "Chat history sirf is phone ke Room database me rehti hai. Koi cloud backup nahi, koi account nahi.",
            color = Muted, fontSize = 12.sp
        )
        Text(
            "Meher ko baat karte waqt pichhli ${ChatEngine.HISTORY_LIMIT} messages yaad rehti hain. Isse purani baatein provider ko nahi bheji jaati.",
            color = Muted, fontSize = 11.sp
        )
        Button(
            onClick = { confirm = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A2028), contentColor = Color.White)
        ) { Text("Saari chat history clear karein") }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("History clear karein?") },
            text = { Text("${messages.size} saved messages mit jayenge. Ye wapas nahi aayenge.") },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    scope.launch { dao.clearAll() }
                }) { Text("Clear karein", color = Gold) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text("Nahi", color = Color.White) }
            },
            containerColor = Panel
        )
    }
}

@Composable
private fun VoiceSettings(prefs: android.content.SharedPreferences) {
    var voiceName by remember { mutableStateOf(prefs.getString("voice_name", "Aoede") ?: "Aoede") }
    var language by remember { mutableStateOf(prefs.getString("voice_language", "Auto Detect") ?: "Auto Detect") }
    var voiceOpen by remember { mutableStateOf(false) }
    var langOpen by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Meher ki awaaz", color = Gold, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { voiceOpen = true }) {
                Text(
                    com.meherai.app.ai.VoiceSession.VOICES.firstOrNull { it.first == voiceName }?.second ?: voiceName,
                    color = Color.White
                )
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(voiceOpen, { voiceOpen = false }) {
                com.meherai.app.ai.VoiceSession.VOICES.forEach { (id, label) ->
                    DropdownMenuItem(text = { Text(label) }, onClick = { voiceName = id; voiceOpen = false; status = "" })
                }
            }
        }
        Text("Voice language", color = Gold, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { langOpen = true }) {
                Text(language, color = Color.White)
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(langOpen, { langOpen = false }) {
                listOf("Auto Detect", "Hindi", "Hinglish", "English", "Urdu").forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = { language = it; langOpen = false; status = "" })
                }
            }
        }
        Button(onClick = {
            prefs.edit().putString("voice_name", voiceName).putString("voice_language", language).apply()
            status = "Voice preference save ho gayi. Agli voice call se lag jayegi."
        }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)) { Text("Save voice preferences") }
        if (status.isNotBlank()) Text(status, color = Gold, fontSize = 12.sp)
        Text(
            "Voice Gemini Live se chalta hai (free tier). Gemini key Settings > Connections me daalein, phir Chat tab me mic dabayein.",
            color = Muted, fontSize = 11.sp
        )
    }
}

@Composable
private fun AboutSettings(context: Context) {
    val version = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.3.0"
        } catch (e: Exception) {
            "1.3.0"
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoCard("Meher AI", "Version $version")
        Text(
            "Ek advanced AI assistant. Chat Groq se live aata hai, voice Gemini Live se, aur Function tab ke tools (to-do, reminder, calculator, planner, notes, mood, AI kahani/shayari/quiz) phone me hi chalte hain.",
            color = Muted, fontSize = 13.sp, lineHeight = 20.sp
        )
        Text(
            "Data phone me hi rehta hai: chat history, notes, reminders sab local database me. Sirf aapke messages aur jawab AI provider ko jaate hain. API keys phone me save hoti hain, repo me kabhi nahi.",
            color = Muted, fontSize = 12.sp, lineHeight = 19.sp
        )
    }
}

@Composable
private fun AppSettings(context: Context, settings: MeherSettings, dao: ChatMessageDao) {
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    val version = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.3.0"
        } catch (e: Exception) {
            "1.3.0"
        }
    }
    val notificationsOn = remember {
        androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoCard("App version", version)
        InfoCard(
            "Notifications",
            if (notificationsOn) "Chalu — reminders time par dikhenge"
            else "Band — reminder ka notification nahi aayega. Yahan se chalu karein.",
            onClick = {
                val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try { context.startActivity(intent) } catch (e: Exception) { }
            }
        )
        InfoCard("AI provider", if (settings.hasGroqKey()) "Groq connected · ${settings.groqModel}" else "Groq connected nahi — Connections me key daalein")
        InfoCard("Assistant", "${settings.assistantName} · ${settings.assistantMode}")
        Button(
            onClick = { confirm = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A2028), contentColor = Color.White)
        ) { Text("Saara local data mitao") }
        if (status.isNotBlank()) Text(status, color = Gold, fontSize = 12.sp)
        Text("Isse chat history, notes, tasks, moods aur reminders sab mit jayenge. Settings aur API key rahengi.", color = Muted, fontSize = 11.sp)
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Saara data mitana hai?") },
            text = { Text("Chat, notes, tasks, moods aur reminders delete ho jayenge. Ye wapas nahi aayenge.") },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    scope.launch {
                        val db = com.meherai.app.data.MeherDatabase.getInstance(context)
                        dao.clearAll()
                        db.noteDao().clearAll()
                        db.taskDao().clearAll()
                        db.moodDao().clearAll()
                        db.reminderDao().clearAll()
                        status = "Saara local data mit gaya."
                    }
                }) { Text("Mita do", color = Gold) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Nahi", color = Color.White) } },
            containerColor = Panel
        )
    }
}

@Composable
private fun InfoSettings(text: String) {
    Text(text, color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
}

@Composable
private fun InfoCard(title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 7.dp).animateContentSize()
        .let { base -> if (onClick != null) base.clickable { onClick() } else base },
        colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}
