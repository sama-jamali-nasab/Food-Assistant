package com.example.sofrehyar.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.core.network.NotificationDto
import com.example.sofrehyar.core.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onBackClick: () -> Unit = {}) {
    val context = LocalContext.current
    val api = remember(context) { RetrofitClient.getNotificationApiService(context) }
    val scope = rememberCoroutineScope()
    var notifications by remember { mutableStateOf<List<NotificationDto>>(emptyList()) }
    var unreadCount by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            try {
                val response = api.getNotifications()
                if (response.isSuccessful && response.body() != null) {
                    notifications = response.body()!!.items
                    unreadCount = response.body()!!.unreadCount
                    error = null
                } else error = "دریافت اعلان‌ها ناموفق بود (کد ${response.code()})."
            } catch (_: Exception) { error = "ارتباط با سرور برقرار نشد." }
            finally { loading = false }
        }
    }

    LaunchedEffect(Unit) { load() }

    Scaffold(
        containerColor = Color(0xFFFBF8F2),
        topBar = {
            TopAppBar(
                title = { Text("اعلان‌ها  ($unreadCount خوانده‌نشده)", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت") } },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            try {
                                val response = api.markAllRead()
                                if (response.isSuccessful) load() else error = "علامت‌گذاری اعلان‌ها ناموفق بود."
                            } catch (_: Exception) { error = "ارتباط با سرور برقرار نشد." }
                        }
                    }) { Icon(Icons.Default.DoneAll, contentDescription = "خواندن همه") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFBF8F2))
            )
        }
    ) { padding ->
        when {
            loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            error != null -> Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
                Text("تلاش دوباره", color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { load() })
            }
            notifications.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text("اعلانی وجود ندارد.") }
            else -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notifications, key = { it.id }) { notification ->
                    Column(
                        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
                            .clickable(enabled = !notification.isRead) {
                                scope.launch {
                                    try {
                                        val response = api.markRead(notification.id)
                                        if (response.isSuccessful) load() else error = "به‌روزرسانی اعلان ناموفق بود."
                                    } catch (_: Exception) { error = "ارتباط با سرور برقرار نشد." }
                                }
                            }.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(notification.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (!notification.isRead) Text("جدید", color = Color(0xFFE8590C), fontWeight = FontWeight.Bold)
                        }
                        Text(notification.message, color = Color(0xFF5F5A55))
                        Text(notification.referenceDate, color = Color(0xFF8A817A), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
