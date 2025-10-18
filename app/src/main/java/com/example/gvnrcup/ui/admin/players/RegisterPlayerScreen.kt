package com.example.gvnrcup.ui.admin.players

import android.app.DatePickerDialog
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.gvnrcup.api.*
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPlayerScreen(api: ApiService, navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var idNo by remember { mutableStateOf("") }
    var yob by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("") }
    var teamId by remember { mutableStateOf(0) }
    var photoBase64 by remember { mutableStateOf<String?>(null) }

    var teams by remember { mutableStateOf<List<Team>>(emptyList()) }
    var selectedTeam by remember { mutableStateOf<Team?>(null) }
    var loadingTeams by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }

    // Fetch teams
    LaunchedEffect(Unit) {
        try {
            val response = api.getTeams()
            teams = response.data ?: emptyList()
        } catch (e: Exception) {
            Toast.makeText(context, "Error loading teams: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            loadingTeams = false
        }
    }

    // Date picker
    val calendar = Calendar.getInstance()
    val datePicker = DatePickerDialog(
        context,
        { _, year, month, day ->
            yob = String.format("%04d-%02d-%02d", year, month + 1, day)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register Player", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1B5E20),
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1B5E20), Color(0xFF81C784))
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Enter player information below",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(0.15f),
                        unfocusedContainerColor = Color.White.copy(0.1f),
                        focusedIndicatorColor = Color.White,
                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.8f)
                    )
                )

                OutlinedTextField(
                    value = idNo,
                    onValueChange = { idNo = it },
                    label = { Text("ID Number") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(0.15f),
                        unfocusedContainerColor = Color.White.copy(0.1f),
                        focusedIndicatorColor = Color.White,
                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.8f)
                    )
                )

                OutlinedTextField(
                    value = yob,
                    onValueChange = { yob = it },
                    label = { Text("Date of Birth (YYYY-MM-DD)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePicker.show() },
                    readOnly = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(0.15f),
                        unfocusedContainerColor = Color.White.copy(0.1f),
                        focusedIndicatorColor = Color.White,
                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.8f)
                    )
                )

                OutlinedTextField(
                    value = position,
                    onValueChange = { position = it },
                    label = { Text("Position") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(0.15f),
                        unfocusedContainerColor = Color.White.copy(0.1f),
                        focusedIndicatorColor = Color.White,
                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.8f)
                    )
                )

                if (loadingTeams) {
                    Text("Loading teams...", color = Color.White)
                } else if (teams.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        TextField(
                            value = selectedTeam?.name ?: "Select a Team",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Team") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(0.15f),
                                unfocusedContainerColor = Color.White.copy(0.1f),
                                focusedIndicatorColor = Color.White,
                                unfocusedIndicatorColor = Color.White.copy(alpha = 0.5f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color(0xFF2E7D32))
                        ) {
                            teams.forEach { team ->
                                DropdownMenuItem(
                                    text = { Text(team.name, color = Color.White) },
                                    onClick = {
                                        selectedTeam = team
                                        teamId = team.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || idNo.isBlank() || yob.isBlank() || position.isBlank() || teamId == 0) {
                            Toast.makeText(context, "All fields are required", Toast.LENGTH_LONG).show()
                            return@Button
                        }

                        val dateRegex = Regex("""\d{4}-\d{2}-\d{2}""")
                        if (!dateRegex.matches(yob)) {
                            Toast.makeText(context, "Invalid date format. Use YYYY-MM-DD", Toast.LENGTH_LONG).show()
                            return@Button
                        }

                        scope.launch {
                            val request = RegisterPlayerRequest(
                                name = name,
                                id_no = idNo,
                                yob = yob,
                                position = position,
                                team_id = teamId,
                                photo = photoBase64
                            )

                            Log.d("RegisterPlayer", "Sending request: $request")

                            api.registerPlayer(request).enqueue(object : Callback<ApiResponse<Any>> {
                                override fun onResponse(
                                    call: Call<ApiResponse<Any>>,
                                    response: Response<ApiResponse<Any>>
                                ) {
                                    val res = response.body()
                                    if (res?.status == "success") {
                                        Toast.makeText(context, "Player registered!", Toast.LENGTH_LONG).show()
                                        navController.popBackStack()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            res?.message ?: "Registration failed",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }

                                override fun onFailure(call: Call<ApiResponse<Any>>, t: Throwable) {
                                    Toast.makeText(context, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                                }
                            })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107))
                ) {
                    Text("Submit", color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
