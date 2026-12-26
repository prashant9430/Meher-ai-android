package com.meherai.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meherai.app.ai.ChatEngine
import com.meherai.app.ai.GeminiKeyTest
import com.meherai.app.settings.MeherSettings
import kotlinx.coroutines.launch

private val ConGold = Color(0xFFE8C477)
private val ConInk = Color(0xFF090B14)
private val ConPanel = Color(0xFF151A2A)
private val ConMuted = Color(0xFFAAB1C4)

/**
 * Both keys, same pattern, in one place: what it is for, where to get it,
 * paste, save, test. Each card shows its own connected state.
 */
@Composable
fun ConnectionsSettings(engine: ChatEngine, settings: MeherSettings) {
    val context = LocalContext.current
    val haptic = rememberMeherHaptic()
    var groqKey by remember { mutableStateOf(settings.groqKey) }
    var geminiKey by remember { mutableStateOf(settings.geminiKey) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "Do keys, do kaam. Dono free hain, koi card nahi lagta.",
            color = ConMuted, fontSize = 12.sp
        )

        KeyCard(
            title = "Groq",
            purpose = "Chat ka dimaag — text jawab isi se aate hain.",
            statusOk = settings.hasGroqKey(),
            keyValue = groqKey,
            onKeyChange = { groqKey = it },
            getKeyLabel = "console.groq.com/keys kholein",
            getKeyUrl = "https://console.groq.com/keys",
            steps = listOf(
                "Groq par apne Gmail se login karein (magic link, password nahi).",
                "'Create API Key' dabaiye, naam 'Meher AI' rakhein, key copy kariye."
            ),
            onSave = {
                settings.groqKey = groqKey
                groqKey = settings.groqKey
            },
            onTest = { engine.testConnection(groqKey) },
            onOpen = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://console.groq.com/keys"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (e: Exception) {
                    // the URL is printed in the card anyway
                }
            }
        )

        KeyCard(
            title = "Gemini",
            purpose = "Awaaz ka dimaag — voice baat isi se hoti hai.",
            statusOk = settings.geminiKey.isNotBlank(),
            keyValue = geminiKey,
            onKeyChange = { geminiKey = it },
            getKeyLabel = "aistudio.google.com/api-keys kholein",
            getKeyUrl = "https://aistudio.google.com/api-keys",
            steps = listOf(
                "Google AI Studio apne Gmail se kholein, 'Create API key' dabaiye.",
                "Key copy karke yahan paste karein — free tier me voice chalti hai."
            ),
            onSave = {
                settings.geminiKey = geminiKey
                geminiKey = settings.geminiKey
            },
            onTest = { GeminiKeyTest.check(geminiKey) },
            onOpen = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/api-keys"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (e: Exception) {
                    // the URL is printed in the card anyway
                }
            }
        )

        OutlinedButton(
            onClick = {
                settings.groqKey = ""
                settings.geminiKey = ""
                groqKey = ""
                geminiKey = ""
                haptic(true)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Dono keys is phone se hata dein", color = Color.White, fontSize = 12.sp) }

        Text(
            "Keys sirf is phone me save hoti hain, repo me kabhi nahi. Test asli call karta hai, isliye internet chahiye.",
            color = ConMuted, fontSize = 10.sp
        )
    }
}

@Composable
private fun KeyCard(
    title: String,
    purpose: String,
    statusOk: Boolean,
    keyValue: String,
    onKeyChange: (String) -> Unit,
    getKeyLabel: String,
    getKeyUrl: String,
    steps: List<String>,
    onSave: () -> Unit,
    onTest: suspend () -> String,
    onOpen: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val haptic = rememberMeherHaptic()
    var reveal by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var ok by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = ConPanel),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = ConGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(purpose, color = ConMuted, fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(7.dp).background(
                            if (statusOk) Color(0xFF4ADE80) else Color(0xFFF59E0B),
                            CircleShape
                        )
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (statusOk) "connected" else "not connected",
                        color = if (statusOk) Color(0xFF4ADE80) else Color(0xFFF59E0B),
                        fontSize = 10.sp
                    )
                }
            }

            OutlinedButton(
                onClick = onOpen,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Icon(Icons.Default.OpenInNew, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(getKeyLabel, fontSize = 11.sp)
            }
            Text(getKeyUrl, color = ConMuted, fontSize = 9.sp)

            steps.forEachIndexed { index, step ->
                Text("${index + 1}. $step", color = Color(0xFFD8CDEB), fontSize = 11.sp, lineHeight = 16.sp)
            }

            OutlinedTextField(
                value = keyValue,
                onValueChange = { onKeyChange(it); status = "" },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("$title API key") },
                singleLine = true,
                visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { reveal = !reveal }) {
                        Icon(
                            if (reveal) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Show or hide key",
                            tint = ConMuted
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ConGold, unfocusedBorderColor = ConMuted,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = {
                        haptic(false)
                        val text = clipboard.getText()?.text
                        if (!text.isNullOrBlank()) {
                            onKeyChange(text.trim())
                            status = "Clipboard se paste ho gaya. Ab Save dabaiye."
                            ok = true
                        } else {
                            status = "Clipboard khali hai."
                            ok = false
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Icon(Icons.Default.ContentPaste, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Paste", fontSize = 11.sp)
                }
                Button(
                    onClick = { onSave(); haptic(true); status = "Key save ho gayi."; ok = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ConGold, contentColor = ConInk)
                ) { Text("Save", fontSize = 12.sp) }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            testing = true
                            val result = onTest()
                            testing = false
                            ok = result.contains("theek hai") || result.contains("chal raha")
                            status = result
                            haptic(ok)
                        }
                    },
                    enabled = !testing
                ) {
                    if (testing) {
                        CircularProgressIndicator(Modifier.size(14.dp), color = ConGold, strokeWidth = 2.dp)
                    } else {
                        Text("Test", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            if (status.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (ok) {
                        Icon(Icons.Default.CheckCircle, null, tint = ConGold, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(status, color = if (ok) ConGold else Color(0xFFFFB4B4), fontSize = 11.sp)
                }
            }
        }
    }
}
