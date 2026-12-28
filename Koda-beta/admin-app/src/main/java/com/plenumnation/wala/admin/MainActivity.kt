package com.plenumnation.wala.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AdminHome() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminHome() {
    val sections = listOf(
        "Music & Songs" to "Upload, edit and remove audio catalogue items",
        "Videos" to "Manage uploaded video catalogue",
        "YouTube" to "Manage permitted YouTube links and metadata",
        "Users" to "Review accounts and block or unblock users",
        "Premium & Payments" to "Plans: Rs. 99 monthly / Rs. 999 yearly; eSewa, Khalti and manual review",
        "Ads & AdMob" to "Configure ad placements and test mode",
        "Notifications" to "Prepare push notification campaigns",
        "Analytics & Settings" to "View reports and configure app settings"
    )
    Scaffold(topBar = {
        TopAppBar(title = { Text("Plenum Nation Admin") })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Admin workspace", style = MaterialTheme.typography.titleLarge)
                        Text("Firebase project: plenumnationwala", style = MaterialTheme.typography.bodyMedium)
                        Text("Initial UI scaffold — secure sign-in, role checks and live data actions must be completed before production use.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            items(sections) { (title, detail) ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(detail, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
