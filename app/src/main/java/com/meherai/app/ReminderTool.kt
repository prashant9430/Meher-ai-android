package com.meherai.app

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.meherai.app.data.MeherDatabase
import com.meherai.app.data.Reminder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val RemInk = Color(0xFF090B14)
private val RemPanel = Color(0xFF151A2A)
private val RemGold = Color(0xFFE8C477)
private val RemMuted = Color(0xFFAAB1C4)

/**
 * Alarm plumbing for reminders. Uses an inexact one-minute window alarm so no
 * exact-alarm permission is needed, and re-arms everything after a reboot.
 */
object ReminderScheduler {

    const val CHANNEL_ID = "meher_reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Meher reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Yaad dilane wale reminders jo aapne Meher me set kiye"
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    private fun requestCode(id: Long): Int = (id % Int.MAX_VALUE).toInt()

    private fun fireIntent(context: Context, reminder: Reminder): Intent =
        Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, reminder.id)
            putExtra(ReminderReceiver.EXTRA_TEXT, reminder.text)
        }

    fun schedule(context: Context, reminder: Reminder) {
        if (reminder.at <= System.currentTimeMillis()) return
        ensureChannel(context)
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(reminder.id),
            fireIntent(context, reminder),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Inexact window alarm: no SCHEDULE_EXACT_ALARM permission needed and
        // it still fires in doze, within a minute of the chosen time.
        manager.setWindow(AlarmManager.RTC_WAKEUP, reminder.at, 60_000L, pending)
    }

    fun cancel(context: Context, id: Long) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(id),
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) manager.cancel(pending)
    }

    /** Re-arms every future reminder, e.g. after the phone restarts. */
    suspend fun reschedulePending(context: Context) {
        val dao = MeherDatabase.getInstance(context.applicationContext).reminderDao()
        dao.pending(System.currentTimeMillis()).forEach { schedule(context, it) }
    }
}

private fun prettyTime(millis: Long): String =
    SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(Date(millis))

private fun nextRoundTime(): Long {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MINUTE, 30)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val minute = cal.get(Calendar.MINUTE)
    cal.set(Calendar.MINUTE, minute - minute % 5)
    return cal.timeInMillis
}

private fun pickDateTime(context: Context, base: Long, onPicked: (Long) -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = base }
    DatePickerDialog(
        context,
        { _, year, month, day ->
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, month)
            cal.set(Calendar.DAY_OF_MONTH, day)
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    cal.set(Calendar.HOUR_OF_DAY, hour)
                    cal.set(Calendar.MINUTE, minute)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    onPicked(cal.timeInMillis)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            ).show()
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

@Composable
fun ReminderTool(db: MeherDatabase, modifier: Modifier = Modifier, onBack: () -> Unit) {
    val context = LocalContext.current
    val reminders by db.reminderDao().observeAll().collectAsState(initial = emptyList())
    var text by remember { mutableStateOf("") }
    var at by remember { mutableLongStateOf(nextRoundTime()) }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        status = if (granted) "Notification chalu. Reminder time par dikhega."
        else "Notification band hai — reminder set hoga par dikhega nahi. Phone settings me notification allow karein."
    }

    LaunchedEffect(Unit) {
        ReminderScheduler.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val now = System.currentTimeMillis()
    val upcoming = reminders.filter { !it.done && it.at >= now }.sortedBy { it.at }
    val past = reminders.filter { it.done || it.at < now }.sortedByDescending { it.at }

    Column(Modifier.fillMaxSize().background(RemInk).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = RemGold) }
            Text("Reminder", color = RemGold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it; status = "" },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Kya yaad dilana hai?", color = RemMuted) },
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = RemPanel),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().clickable { pickDateTime(context, at) { at = it; status = "" } }
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = RemGold)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Kab yaad dilana hai", color = RemMuted, fontSize = 11.sp)
                    Text(prettyTime(at), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Icon(Icons.Default.Edit, "Badlein", tint = RemGold)
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuickChip("15 min") { at = System.currentTimeMillis() + 15 * 60_000L }
            QuickChip("1 ghanta") { at = System.currentTimeMillis() + 60 * 60_000L }
            QuickChip("Kal 8 baje") {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 8)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                at = cal.timeInMillis
            }
        }
        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                val message = text.trim()
                when {
                    message.isEmpty() -> status = "Pehle likhein kya yaad dilana hai."
                    at <= System.currentTimeMillis() -> status = "Ye time nikal gaya. Naya time chunein."
                    else -> {
                        val reminder = Reminder(text = message, at = at)
                        scope.launch {
                            val id = db.reminderDao().insert(reminder)
                            ReminderScheduler.schedule(context, reminder.copy(id = id))
                            text = ""
                            at = nextRoundTime()
                            status = "Reminder set: ${prettyTime(reminder.at)}"
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = RemGold, contentColor = RemInk),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Reminder set karein") }

        if (status.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(status, color = RemGold, fontSize = 12.sp)
        }
        Spacer(Modifier.height(14.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (upcoming.isEmpty() && past.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        Text("Abhi koi reminder nahi.", color = RemMuted)
                    }
                }
            }
            if (upcoming.isNotEmpty()) {
                item { Text("Aane wale", color = RemGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                items(upcoming, key = { it.id }) { reminder ->
                    ReminderRow(reminder, done = false,
                        onToggle = {
                            scope.launch {
                                db.reminderDao().setDone(reminder.id, true)
                                ReminderScheduler.cancel(context, reminder.id)
                            }
                        },
                        onDelete = {
                            scope.launch {
                                db.reminderDao().delete(reminder.id)
                                ReminderScheduler.cancel(context, reminder.id)
                            }
                        })
                }
            }
            if (past.isNotEmpty()) {
                item { Text("Purane", color = RemMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                items(past, key = { it.id }) { reminder ->
                    ReminderRow(reminder, done = true, onToggle = {}, onDelete = {
                        scope.launch { db.reminderDao().delete(reminder.id) }
                    })
                }
            }
        }
    }
}

@Composable
private fun QuickChip(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
    ) { Text(label, fontSize = 11.sp) }
}

@Composable
private fun ReminderRow(reminder: Reminder, done: Boolean, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = RemPanel), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (done) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                null, tint = if (done) RemMuted else RemGold
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(reminder.text, color = if (done) RemMuted else Color.White)
                Text(prettyTime(reminder.at), color = RemMuted, fontSize = 11.sp)
            }
            if (!done) {
                IconButton(onClick = onToggle) { Icon(Icons.Default.Done, "Ho gaya", tint = RemMuted) }
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Delete", tint = RemMuted) }
        }
    }
}
