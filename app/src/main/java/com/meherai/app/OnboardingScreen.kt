package com.meherai.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meherai.app.ai.ChatEngine
import com.meherai.app.settings.MeherSettings
import kotlinx.coroutines.launch

private val OnbGold = Color(0xFFE8C477)
private val OnbInk = Color(0xFF090B14)
private val OnbMuted = Color(0xFFAAB1C4)
private val OnbPanel = Color(0xFF151A2A)

/**
 * First run, three steps: meet Meher, paste the free Groq key, test the
 * connection. Nothing here fakes a reply - the test really calls Groq.
 */
@Composable
fun OnboardingScreen(settings: MeherSettings, engine: ChatEngine, onDone: () -> Unit) {
    val context = LocalContext.current
    val haptic = rememberMeherHaptic()
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(0) }
    var key by remember { mutableStateOf(settings.groqKey) }
    var status by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(OnbInk).verticalScroll(rememberScrollState())
            .imePadding().padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (step) {
            0 -> {
                MeherAvatar(size = 128.dp, state = Presence.IDLE)
                Spacer(Modifier.height(22.dp))
                Text("Main Meher hoon.", color = OnbGold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Aapki apni AI — chat, voice aur roz ke kaam ke tools. Sab kuch is phone me rehta hai, koi account nahi.",
                    color = Color.White, fontSize = 14.sp, lineHeight = 21.sp
                )
                Spacer(Modifier.height(26.dp))
                Button(
                    onClick = { haptic(true); step = 1 },
                    colors = ButtonDefaults.buttonColors(containerColor = OnbGold, contentColor = OnbInk),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Shuru karein", fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.height(10.dp))
                Text("Do chhote steps: key daalna, phir test.", color = OnbMuted, fontSize = 11.sp)
            }
            1 -> {
                Text("Meher ko bolne ke liye ek free key chahiye", color = OnbGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Groq ki free key 2 minute me ban jati hai: console.groq.com kholiye, 'API Keys' me 'Meher AI Android' naam se key banaiye, copy kariye aur yahan paste kar dijiye. Koi card, koi payment nahi.",
                    color = Color.White, fontSize = 13.sp, lineHeight = 20.sp
                )
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        haptic(false)
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://console.groq.com/keys"))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (e: Exception) {
                            status = "Browser nahi khul paya. Address manually kholiye: console.groq.com/keys"
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Icon(Icons.Default.OpenInNew, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("console.groq.com kholein", fontSize = 12.sp)
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it; status = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Groq API key (gsk_…)") },
                    placeholder = { Text("Yahan paste kariye", color = OnbMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OnbGold, unfocusedBorderColor = OnbMuted,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            haptic(false)
                            val text = clipboard.getText()?.text
                            if (!text.isNullOrBlank()) key = text.trim()
                            else status = "Clipboard khali hai. Key khud paste kariye."
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.ContentPaste, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Paste", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val value = key.trim()
                            if (value.length < 20) {
                                status = "Key chhoti lag rahi hai. Poori key paste kariye."
                            } else {
                                settings.groqKey = value
                                key = settings.groqKey
                                haptic(true)
                                step = 2
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OnbGold, contentColor = OnbInk),
                        modifier = Modifier.weight(1f)
                    ) { Text("Save karein", fontWeight = FontWeight.SemiBold) }
                }
                status?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, color = Color(0xFFFFD7A8), fontSize = 12.sp)
                }
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { haptic(false); settings.onboarded = true; onDone() }) {
                    Text("Baad me karunga", color = OnbMuted, fontSize = 12.sp)
                }
            }
            else -> {
                MeherAvatar(size = 96.dp, state = if (ok) Presence.IDLE else Presence.THINKING)
                Spacer(Modifier.height(18.dp))
                Text(
                    if (ok) "Bas, ho gaya." else "Ab dekhte hain connection chalta hai ya nahi",
                    color = OnbGold, fontSize = 19.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    if (ok) "Meher ab jawab de sakti hai. Chat me kuch bhi poochhiye."
                    else "Ye test asli Groq call karta hai, isliye internet chahiye.",
                    color = Color.White, fontSize = 13.sp, lineHeight = 20.sp
                )
                Spacer(Modifier.height(18.dp))
                if (ok) {
                    Icon(Icons.Default.CheckCircle, null, tint = OnbGold, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { haptic(true); settings.onboarded = true; onDone() },
                        colors = ButtonDefaults.buttonColors(containerColor = OnbGold, contentColor = OnbInk),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) { Text("Chat kholen", fontWeight = FontWeight.SemiBold) }
                } else {
                    Button(
                        onClick = {
                            haptic(false)
                            busy = true
                            status = null
                            scope.launch {
                                val result = engine.testConnection(settings.groqKey)
                                busy = false
                                ok = result.startsWith("Connection theek")
                                status = result
                                haptic(ok)
                            }
                        },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = OnbGold, contentColor = OnbInk),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = OnbInk, strokeWidth = 2.dp)
                        else Text("Connection test karein", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { haptic(false); step = 1 },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) { Text("Key badalni hai", fontSize = 12.sp) }
                }
                status?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = if (ok) OnbGold else Color(0xFFFFD7A8), fontSize = 12.sp)
                }
            }
        }
    }
}
