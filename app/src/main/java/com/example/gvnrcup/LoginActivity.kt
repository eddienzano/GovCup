package com.example.gvnrcup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.LoginRequest
import com.example.gvnrcup.ui.admin.AdminActivity
import kotlinx.coroutines.launch
import com.example.gvnrcup.ui.admin.*

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val role = intent.getStringExtra("role") ?: "admin"

        setContent {
            MaterialTheme {
                LoginScreen(role = role) { username, password ->
                    performLogin(username, password, role)
                }
            }
        }
    }

    private fun performLogin(username: String, password: String, role: String) {
        val api = ApiService.create()
        val scope = lifecycleScope
        val session = SessionManager(this)

        scope.launch {
            try {
                val response = api.login(LoginRequest(username, password, role))

                if (response.status == "success" && response.data != null) {
                    // Save session
                    session.saveUserSession(response.data.username, response.data.role)

                    // Success toast
                    Toast.makeText(
                        this@LoginActivity,
                        "Login successful",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Navigate based on role
                    when (role) {
                        "admin" -> startActivity(
                            Intent(this@LoginActivity, AdminActivity::class.java)
                        )
                        "official" -> startActivity(
                            Intent(this@LoginActivity, OfficialActivity::class.java)
                        )
                    }
                    finish()
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        response.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Login failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

@Composable
fun LoginScreen(role: String, onLogin: (String, String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$role Login",
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onLogin(username, password) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }
        }
    }
}
