package com.meherai.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meherai.app.ai.WriterEngine
import com.meherai.app.data.MeherDatabase
import com.meherai.app.data.MoodEntry
import com.meherai.app.data.Note
import com.meherai.app.data.TaskItem
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val ToolInk = Color(0xFF0B0616)
private val ToolPanel = Color(0xFF231038)
private val ToolGold = Color(0xFFF1CB7B)
private val ToolMuted = Color(0xFFB9A5D4)

private data class ToolEntry(
    val key: String,
    val title: String,
    val subtitle: String,
    val ready: Boolean,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val tools = listOf(
    ToolEntry("todo", "To-do List", "Kaam likhein aur tick karein", true, Icons.Default.Checklist),
    ToolEntry("reminder", "Reminder", "Time par notification aayega", true, Icons.Default.NotificationsActive),
    ToolEntry("calc", "Calculator", "Bina internet ka hisaab", true, Icons.Default.Calculate),
    ToolEntry("planner", "Daily Planner", "Aaj ke kaam ek jagah", true, Icons.Default.Today),
    ToolEntry("notes", "Notes & Journal", "Soch, diary aur likhawat", true, Icons.Default.EditNote),
    ToolEntry("mood", "Mood Journal", "Aaj ka mood aur ek line", true, Icons.Default.Mood),
    ToolEntry("story", "Stories & Storytelling", "AI se kahani likhwayein", true, Icons.Default.AutoStories),
    ToolEntry("poem", "Poetry & Shayari", "AI se shayari banwayein", true, Icons.Default.FormatQuote),
    ToolEntry("quiz", "Quiz, Puzzle & Paheli", "AI se 5 sawaal ka quiz", true, Icons.Default.Quiz),
    ToolEntry("dashboard", "Personal Dashboard", "Aapka poora hisaab", true, Icons.Default.Insights)
)

private val galleryTints = listOf(
    Color(0xFF4B2E7A), Color(0xFF28465A), Color(0xFF5B365D), Color(0xFF315346)
)

/**
 * Two-column tool gallery from his UI/UX pass, filled with the tools that
 * actually work in this build.
 */
@Composable
fun ToolList(modifier: Modifier = Modifier, onOpen: (String) -> Unit) {
    LazyColumn(
        modifier.fillMaxSize().background(ToolInk).padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 22.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Function Studio", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Create · Plan · Explore", color = ToolGold, fontSize = 10.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x33F1CB7B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    Modifier.background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(Color(0xFF3A2263), Color(0xFF22103A))
                        )
                    )
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Unlock Your Creativity\nwith Meher AI",
                                color = Color.White, fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp, lineHeight = 19.sp
                            )
                            Spacer(Modifier.height(9.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ToolGold,
                                modifier = Modifier.clickable { onOpen("story") }
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Explore", color = Color(0xFF1A0B2E), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.ArrowForward, null, tint = Color(0xFF1A0B2E), modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                        // little robot mascot, drawn from shapes
                        Box(Modifier.size(74.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier.size(4.dp).background(ToolGold, RoundedCornerShape(50))
                                )
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    Modifier.size(width = 52.dp, height = 44.dp)
                                        .background(
                                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                                listOf(Color(0xFFEDE3FF), Color(0xFFB9A0FF))
                                            ), RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        Box(Modifier.size(7.dp).background(Color(0xFF3A2263), androidx.compose.foundation.shape.CircleShape))
                                        Box(Modifier.size(7.dp).background(Color(0xFF3A2263), androidx.compose.foundation.shape.CircleShape))
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    Modifier.size(width = 38.dp, height = 20.dp)
                                        .background(Color(0xFF8E69C8), RoundedCornerShape(8.dp))
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(19.dp), color = Color(0xFF2A1746), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = ToolGold, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Aaj ke kaam", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("To-do se reminder tak, sab yahin.", color = Color(0xFFCBB9E6), fontSize = 10.sp)
                    }
                }
            }
        }
        items(tools.chunked(2).withIndex().toList()) { entry ->
            val row = entry.index
            val pair = entry.value
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEachIndexed { col, tool ->
                    val i = row * 2 + col
                    val trans = rememberInfiniteTransition(label = "tool$i")
                    val scale by trans.animateFloat(
                        1f, 1.012f,
                        infiniteRepeatable(tween(2200 + i * 60), RepeatMode.Reverse),
                        label = "toolScale"
                    )
                    val tint = galleryTints[i % galleryTints.size]
                    Surface(
                        Modifier.weight(1f).height(132.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clickable { onOpen(tool.key) },
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF2B1442),
                        border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = 0.7f))
                    ) {
                        Column(
                            Modifier.padding(12.dp).fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                Modifier.size(35.dp).background(tint, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(tool.icon, null, tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    tool.title, color = Color.White, fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold, maxLines = 1
                                )
                                Text(
                                    tool.subtitle, color = ToolMuted, fontSize = 9.sp,
                                    maxLines = 2, lineHeight = 12.sp
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ToolScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(ToolInk).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = ToolGold) }
            Text(title, color = ToolGold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        content()
    }
}

private fun dayLabel(millis: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))

private fun startOfToday(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

@Composable
fun TodoTool(db: MeherDatabase, modifier: Modifier = Modifier, onBack: () -> Unit) {
    val tasks by db.taskDao().observeAll().collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    ToolScaffold("To-do List", onBack) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Naya kaam likhein", color = ToolMuted) },
                singleLine = true
            )
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = {
                val text = draft.trim()
                if (text.isNotEmpty()) {
                    scope.launch { db.taskDao().insert(TaskItem(text = text)) }
                    draft = ""
                }
            }) { Icon(Icons.Default.Add, "Add", tint = ToolGold) }
        }
        Spacer(Modifier.height(10.dp))
        Text("${tasks.count { !it.done }} baaki · ${tasks.count { it.done }} ho gaye", color = ToolMuted, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        if (tasks.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Abhi koi kaam nahi. Upar se add karein.", color = ToolMuted)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tasks, key = { it.id }) { task ->
                    Card(colors = CardDefaults.cardColors(containerColor = ToolPanel), shape = RoundedCornerShape(20.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = task.done,
                                onCheckedChange = { checked ->
                                    scope.launch { db.taskDao().setDone(task.id, checked) }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = ToolGold)
                            )
                            Text(
                                task.text,
                                color = if (task.done) ToolMuted else Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { scope.launch { db.taskDao().delete(task.id) } }) {
                                Icon(Icons.Default.DeleteOutline, "Delete", tint = ToolMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlannerTool(db: MeherDatabase, modifier: Modifier = Modifier, onBack: () -> Unit) {
    val tasks by db.taskDao().observeAll().collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val today = startOfToday()
    ToolScaffold("Daily Planner", onBack) {
        Text("Aaj ka plan — ${dayLabel(System.currentTimeMillis())}", color = ToolMuted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Aaj ka ek kaam", color = ToolMuted) },
                singleLine = true
            )
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = {
                val text = draft.trim()
                if (text.isNotEmpty()) {
                    scope.launch { db.taskDao().insert(TaskItem(text = text, dueAt = today)) }
                    draft = ""
                }
            }) { Icon(Icons.Default.Add, "Add", tint = ToolGold) }
        }
        Spacer(Modifier.height(10.dp))
        val todayTasks = tasks.filter { it.dueAt >= today || it.dueAt == 0L }
        if (todayTasks.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Aaj ke liye kuch nahi. Ek kaam add karein.", color = ToolMuted)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(todayTasks, key = { it.id }) { task ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { checked -> scope.launch { db.taskDao().setDone(task.id, checked) } },
                            colors = CheckboxDefaults.colors(checkedColor = ToolGold)
                        )
                        Text(task.text, color = if (task.done) ToolMuted else Color.White, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun NotesTool(db: MeherDatabase, modifier: Modifier = Modifier, onBack: () -> Unit) {
    val notes by db.noteDao().observeAll().collectAsState(initial = emptyList())
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    ToolScaffold("Notes & Journal", onBack) {
        OutlinedTextField(
            value = title, onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Title", color = ToolMuted) },
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = body, onValueChange = { body = it },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            placeholder = { Text("Aaj kya likhna hai…", color = ToolMuted) }
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val t = title.trim().ifBlank { "Note" }
                val b = body.trim()
                if (b.isNotEmpty()) {
                    scope.launch { db.noteDao().insert(Note(title = t, body = b)) }
                    title = ""; body = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ToolGold, contentColor = ToolInk)
        ) { Text("Save note") }
        Spacer(Modifier.height(12.dp))
        if (notes.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Abhi koi note nahi.", color = ToolMuted)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes, key = { it.id }) { note ->
                    Card(colors = CardDefaults.cardColors(containerColor = ToolPanel), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(note.title, color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { scope.launch { db.noteDao().delete(note.id) } }) {
                                    Icon(Icons.Default.DeleteOutline, "Delete", tint = ToolMuted)
                                }
                            }
                            Text(note.body, color = Color(0xFFDCD0F0), fontSize = 13.sp)
                            Text(dayLabel(note.createdAt), color = ToolMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

private val moods = listOf("Khush 😊", "Theek 🙂", "Normal 😐", "Udaas 😔", "Gussa 😤", "Thaka 😴")

@Composable
fun MoodTool(db: MeherDatabase, modifier: Modifier = Modifier, onBack: () -> Unit) {
    val entries by db.moodDao().observeAll().collectAsState(initial = emptyList())
    var selected by remember { mutableStateOf(moods[1]) }
    var note by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    ToolScaffold("Mood Journal", onBack) {
        Text("Aaj kaisa mehsoos hua?", color = ToolMuted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Column {
            moods.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { mood ->
                        val isOn = selected == mood
                        OutlinedButton(
                            onClick = { selected = mood },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isOn) ToolGold else Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) { Text(mood, fontSize = 10.sp) }
                    }
                    if (row.size < 3) {
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
        OutlinedTextField(
            value = note, onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ek line me aaj ki baat", color = ToolMuted) }
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                scope.launch { db.moodDao().insert(MoodEntry(mood = selected, note = note.trim())) }
                note = ""
            },
            colors = ButtonDefaults.buttonColors(containerColor = ToolGold, contentColor = ToolInk)
        ) { Text("Save mood") }
        Spacer(Modifier.height(12.dp))
        if (entries.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Aaj ka mood save karein.", color = ToolMuted)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries, key = { it.id }) { entry ->
                    Card(colors = CardDefaults.cardColors(containerColor = ToolPanel), shape = RoundedCornerShape(20.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.mood, color = Color.White, fontWeight = FontWeight.SemiBold)
                                if (entry.note.isNotBlank()) Text(entry.note, color = Color(0xFFDCD0F0), fontSize = 13.sp)
                                Text(dayLabel(entry.createdAt), color = ToolMuted, fontSize = 10.sp)
                            }
                            IconButton(onClick = { scope.launch { db.moodDao().delete(entry.id) } }) {
                                Icon(Icons.Default.DeleteOutline, "Delete", tint = ToolMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WriterTool(
    kind: String,
    title: String,
    hint: String,
    writer: WriterEngine,
    onBack: () -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    val busy by writer.busy.collectAsState()
    val error by writer.error.collectAsState()
    val scope = rememberCoroutineScope()

    ToolScaffold(title, onBack) {
        OutlinedTextField(
            value = prompt, onValueChange = { prompt = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(hint, color = ToolMuted) },
            minLines = 2
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                scope.launch {
                    val text = writer.write(kind, prompt)
                    if (text != null) output = text
                }
            },
            enabled = !busy,
            colors = ButtonDefaults.buttonColors(containerColor = ToolGold, contentColor = ToolInk)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(16.dp), color = ToolInk, strokeWidth = 2.dp)
            else Text("Banayein")
        }
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color(0xFFFFB4B4), fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        if (output.isNotEmpty()) {
            LazyColumn(Modifier.weight(1f)) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = ToolPanel), shape = RoundedCornerShape(20.dp)) {
                        Text(output, color = Color.White, modifier = Modifier.padding(14.dp))
                    }
                }
            }
        } else if (!busy) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Topic likhein aur 'Banayein' dabayein.", color = ToolMuted)
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Likha ja raha hai…", color = ToolMuted)
            }
        }
    }
}

@Composable
fun DashboardTool(db: MeherDatabase, onBack: () -> Unit) {
    val tasks by db.taskDao().observeAll().collectAsState(initial = emptyList())
    val notes by db.noteDao().observeAll().collectAsState(initial = emptyList())
    val moods by db.moodDao().observeAll().collectAsState(initial = emptyList())
    val messages by db.chatMessageDao().observeAll().collectAsState(initial = emptyList())
    ToolScaffold("Personal Dashboard", onBack) {
        StatRow("Chat messages", messages.size.toString())
        StatRow("Baaki kaam", tasks.count { !it.done }.toString())
        StatRow("Ho gaye kaam", tasks.count { it.done }.toString())
        StatRow("Notes", notes.size.toString())
        StatRow("Mood entries", moods.size.toString())
        Spacer(Modifier.height(12.dp))
        Text(
            "Sab kuch is phone me hi save hai. Koi account nahi, koi cloud backup nahi.",
            color = ToolMuted, fontSize = 11.sp
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ToolPanel),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color.White, modifier = Modifier.weight(1f))
            Text(value, color = ToolGold, fontWeight = FontWeight.Bold)
        }
    }
}
