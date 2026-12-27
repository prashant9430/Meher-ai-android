package com.meherai.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meherai.app.data.MeherDatabase
import java.util.Calendar

/**
 * Home, rebuilt to the approved mockup's structure:
 * greeting row -> orb stage -> greeting banner -> stat row -> Quick Tools grid
 * -> Today's Plan card. Copy stays capability-first; the only decorative line
 * is his tagline.
 */
private val HInk = Color(0xFF0B0616)
private val HPanel = Color(0xFF231038)
private val HGold = Color(0xFFF1CB7B)
private val HMuted = Color(0xFFB9A5D4)
private val HViolet = Color(0xFFB06BFF)

private fun greeting(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        h < 12 -> "Good morning!"
        h < 17 -> "Good afternoon!"
        else -> "Good evening!"
    }
}

@Composable
fun HomeScreenV2(
    db: MeherDatabase,
    modifier: Modifier,
    openChat: () -> Unit,
    openFunctions: () -> Unit,
    aiConnected: Boolean = false,
    openCredits: () -> Unit = {},
    openVoice: () -> Unit = {}
) {
    val messages by db.chatMessageDao().observeAll().collectAsState(initial = emptyList())
    val tasks by db.taskDao().observeAll().collectAsState(initial = emptyList())
    val notes by db.noteDao().observeAll().collectAsState(initial = emptyList())
    val pending = tasks.count { !it.done }

    LazyColumn(
        modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2A1149), Color(0xFF170A2B), HInk, HInk)
                )
            )
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. greeting row
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(46.dp).clip(CircleShape)
                        .border(1.5.dp, Brush.linearGradient(listOf(HGold, HViolet)), CircleShape)
                        .background(HPanel, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.meher_splash_girl),
                        contentDescription = "Meher",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Hello, I'm Meher",
                        color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (aiConnected) "Groq connected · ready" else "Groq key chahiye — Settings",
                        color = HMuted, fontSize = 11.sp
                    )
                }
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(HPanel).clickable { openFunctions() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.NotificationsNone, "Reminders", tint = HGold, modifier = Modifier.size(19.dp))
                }
            }
        }

        // 2. orb stage
        item { OrbStage(openChat) }

        // 3. greeting banner
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Color(0x2E3A2263))
                    .border(1.dp, Color(0x33F1CB7B), RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(greeting(), color = HGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (pending > 0) "$pending kaam baaki hain, aaj hi nipat lo." else "Aaj koi kaam pending nahi.",
                        color = HMuted, fontSize = 11.sp
                    )
                }
                Text("✨", fontSize = 16.sp)
            }
        }

        // 4. stat row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatTile("Messages", messages.size.toString(), Icons.Default.ArrowForward, Modifier.weight(1f)) { openChat() }
                StatTile("Baaki kaam", pending.toString(), Icons.Default.Checklist, Modifier.weight(1f)) { openFunctions() }
                StatTile("Notes", notes.size.toString(), Icons.Default.EditNote, Modifier.weight(1f)) { openFunctions() }
            }
        }

        // 5. Quick Tools
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quick Tools ✨", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(
                    "See All", color = HGold, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { openFunctions() }
                )
            }
        }
        item {
            ToolGrid(
                listOf(
                    Triple("To-do & Planner", Icons.Default.Checklist, 0),
                    Triple("Notes & Journal", Icons.Default.EditNote, 1),
                    Triple("Poetry & Shayari", Icons.Default.FormatQuote, 2),
                    Triple("Mood Journal", Icons.Default.Mood, 3),
                    Triple("Story Generator", Icons.Default.AutoStories, 4),
                    Triple("More Tools", Icons.Default.Apps, 5)
                )
            ) { openFunctions() }
        }

        // 6. Today's Plan
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF2E1A4D), Color(0xFF1E0F35)))
                    )
                    .border(1.dp, Color(0x26F1CB7B), RoundedCornerShape(20.dp))
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Color(0xFF3A2263)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AccessTime, null, tint = HGold, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("Today's Plan", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (pending > 0) "You have $pending task${if (pending == 1) "" else "s"} today"
                        else "Koi task nahi, plan banao",
                        color = HMuted, fontSize = 10.5.sp
                    )
                }
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(HGold).clickable { openFunctions() }
                        .padding(horizontal = 13.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("View", color = HInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, null, tint = HInk, modifier = Modifier.size(13.dp))
                }
            }
        }

        item {
            Text(
                "A Friend · A Guide · A Dream Companion",
                color = Color(0xFFE9C98C), fontSize = 10.sp, fontStyle = FontStyle.Italic,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
            )
        }
        item { CreatorCreditRow(onClick = openCredits) }
    }
}

/** The orb from his mockup: gold orbit rings around a violet core. */
@Composable
private fun OrbStage(openChat: () -> Unit) {
    val motion = rememberInfiniteTransition(label = "orb")
    val spin by motion.animateFloat(
        0f, 360f, infiniteRepeatable(tween(16000, easing = androidx.compose.animation.core.LinearEasing)),
        label = "orbSpin"
    )
    val breathe by motion.animateFloat(
        0.97f, 1.03f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orbBreathe"
    )
    Box(
        Modifier.fillMaxWidth().height(196.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF2B1050), Color(0xFF160A2B), Color(0xFF0D0619)))
            )
            .clickable { openChat() },
        contentAlignment = Alignment.Center
    ) {
        // star field
        repeat(18) { i ->
            val x = ((i * 53) % 100) / 100f
            val y = ((i * 37) % 100) / 100f
            Box(
                Modifier.offset(x = (x * 320).dp - 160.dp, y = (y * 160).dp - 80.dp)
                    .size(if (i % 4 == 0) 3.dp else 2.dp)
                    .background(if (i % 3 == 0) HGold.copy(alpha = 0.7f) else Color(0x66D9B3FF), CircleShape)
            )
        }
        Box(
            Modifier.size(190.dp).background(
                Brush.radialGradient(listOf(Color(0x556C3FB0), Color.Transparent)), CircleShape
            )
        )
        // gold orbit rings
        Box(
            Modifier.size(158.dp).graphicsLayer { rotationZ = spin }
                .border(1.4.dp, Brush.sweepGradient(listOf(Color.Transparent, HGold, Color.Transparent)), CircleShape)
        )
        Box(
            Modifier.size(178.dp).graphicsLayer { rotationZ = -spin * 0.6f }
                .border(1.dp, Brush.sweepGradient(listOf(Color.Transparent, Color(0xFFC9A3FF), Color.Transparent)), CircleShape)
        )
        // core
        Box(
            Modifier.size(104.dp).graphicsLayer { scaleX = breathe; scaleY = breathe }
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFE7D4FF), Color(0xFFA768FF), Color(0xFF4A2084))
                    ), CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("AI", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        // caption + action
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(HGold).padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Talk to Meher", color = HInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(5.dp))
                Icon(Icons.Default.ArrowForward, null, tint = HInk, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF2E1A4D), Color(0xFF1E0F35))))
            .border(1.dp, Color(0x2EF1CB7B), RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(26.dp).clip(RoundedCornerShape(9.dp)).background(Color(0x33F1CB7B)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = HGold, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(value, color = HGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = HMuted, fontSize = 9.5.sp)
    }
}

/** 3 x 2 grid, like the mockup's Quick Tools block. */
@Composable
private fun ToolGrid(
    tools: List<Triple<String, ImageVector, Int>>,
    onOpen: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        tools.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEach { (title, icon, index) ->
                    val tint = when (index % 3) {
                        0 -> Color(0xFF4B2E7A)
                        1 -> Color(0xFF2C3F6B)
                        else -> Color(0xFF4A2B52)
                    }
                    Column(
                        Modifier.weight(1f).height(92.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF2A1746), Color(0xFF1B0E30)))
                            )
                            .border(1.dp, Color(0x267C5BC0), RoundedCornerShape(18.dp))
                            .clickable { onOpen() }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            Modifier.size(28.dp).clip(RoundedCornerShape(10.dp)).background(tint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, null, tint = HGold, modifier = Modifier.size(15.dp))
                        }
                        Text(title, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Medium, lineHeight = 12.sp)
                    }
                }
            }
        }
    }
}
