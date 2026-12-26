package com.meherai.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AboutGold = Color(0xFFE9C77E)
private val AboutInk = Color(0xFF140812)
private val AboutPanel = Color(0xFF2A1220)
private val AboutMuted = Color(0xFFC9A9B8)

/**
 * About the Creator. The copy is his, word for word; this file only lays it out
 * in the Velvet system. Do not rewrite or shorten it.
 */
@Composable
fun AboutScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2E1424), AboutInk, AboutInk)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AboutGold) }
            Text("About the Creator", color = AboutGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))

        Box(
            Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(28.dp))
                .border(1.dp, AboutGold.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.creator_prashant),
                contentDescription = "Prashant Kumar Pandey",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0.58f to Color.Transparent,
                        1f to Color(0xF2140812)
                    )
                )
            )
        }

        Spacer(Modifier.height(16.dp))
        Text("Prashant Kumar Pandey", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text("Founder & Creator of Meher AI", color = AboutGold, fontSize = 12.sp)

        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(AboutPanel).padding(16.dp)
        ) {
            Text(
                "Prashant Kumar Pandey is a technology enthusiast, aspiring developer, and the creator of Meher AI. " +
                    "Passionate about Artificial Intelligence, Android development, and innovation, he envisioned " +
                    "Meher AI as a smart, personal AI companion designed to make everyday life easier, smarter, and more creative.",
                color = Color(0xFFE8D5DE), fontSize = 13.sp, lineHeight = 21.sp
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            "Designed with Vision. Built with Innovation.",
            color = AboutGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://prashantpandey.vercel.app"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (e: Exception) {
                    // the address is printed in the button label anyway
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.OpenInNew, null, tint = AboutGold, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(7.dp))
            Text("Portfolio · prashantpandey.vercel.app", color = Color.White, fontSize = 12.sp)
        }

        Spacer(Modifier.height(22.dp))
        Text(
            "© 2027 Prashant Kumar Pandey. All Rights Reserved.",
            color = AboutMuted, fontSize = 10.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(26.dp))
    }
}

/** The small credit line on Home, with the same photo at avatar size. */
@Composable
fun CreatorCreditRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF2A1220)).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.creator_prashant),
            contentDescription = "Prashant Kumar Pandey",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.size(34.dp).clip(CircleShape)
                .border(1.dp, AboutGold.copy(alpha = 0.5f), CircleShape)
        )
        Column(Modifier.weight(1f)) {
            Text("Made by Prashant Kumar Pandey", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("About the Creator", color = AboutMuted, fontSize = 9.sp)
        }
        Icon(Icons.Default.OpenInNew, null, tint = AboutGold, modifier = Modifier.size(14.dp))
    }
}
