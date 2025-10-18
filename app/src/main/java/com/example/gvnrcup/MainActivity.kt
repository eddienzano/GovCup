package com.example.gvnrcup

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import com.example.gvnrcup.dataStore   // ✅ shared DataStore extension


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF4F9F4)
                ) {
                    MainScreen(
                        onRoleSelected = { role -> redirectToRole(role) },
                        activity = this
                    )
                }
            }
        }
    }

    private fun redirectToRole(role: String) {
        when (role) {
            "public" -> {
                startActivity(Intent(this, PublicActivity::class.java))
            }
            "admin", "official" -> {
                val intent = Intent(this, LoginActivity::class.java)
                intent.putExtra("role", role)
                startActivity(intent)
            }
        }
        finish()
    }
}

@Composable
fun MainScreen(onRoleSelected: (String) -> Unit, activity: ComponentActivity) {
    val userRoleKey = stringPreferencesKey("user_role")

    // Auto-redirect if session exists
    LaunchedEffect(Unit) {
        val prefs = activity.dataStore.data.first()
        val role = prefs[userRoleKey]
        if (role != null) {
            onRoleSelected(role)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .background(Color.White)
                .padding(32.dp)
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to Governors Cup Portal",
                fontSize = 24.sp,
                color = Color(0xFF2E7D32)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Select your access:", fontSize = 16.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onRoleSelected("public") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text("Public Viewer", color = Color.White)
            }

            Button(
                onClick = { onRoleSelected("official") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text("Match Officials", color = Color.White)
            }

            Button(
                onClick = { onRoleSelected("admin") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text("Administrator", color = Color.White)
            }
        }
    }
}
