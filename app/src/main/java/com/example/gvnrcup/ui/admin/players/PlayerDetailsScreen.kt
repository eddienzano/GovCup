package com.example.gvnrcup.ui.admin.players

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.gvnrcup.api.ApiResponse
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.Player
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailsScreen(
    api: ApiService,
    navController: NavHostController,
    playerIdParam: String
) {
    val context = LocalContext.current
    var player by remember { mutableStateOf<Player?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val playerId = playerIdParam.toIntOrNull() ?: -1

    LaunchedEffect(playerIdParam) {
        if (playerId <= 0) {
            Toast.makeText(context, "Invalid player id", Toast.LENGTH_LONG).show()
            isLoading = false
            return@LaunchedEffect
        }

        api.getPlayer(playerId).enqueue(object : Callback<ApiResponse<Player>> {
            override fun onResponse(call: Call<ApiResponse<Player>>, response: Response<ApiResponse<Player>>) {
                val res = response.body()
                if (res?.status == "success") {
                    player = res.data
                } else {
                    Toast.makeText(context, res?.message ?: "Player not found", Toast.LENGTH_LONG).show()
                }
                isLoading = false
            }

            override fun onFailure(call: Call<ApiResponse<Player>>, t: Throwable) {
                Toast.makeText(context, "Error loading player: ${t.message}", Toast.LENGTH_LONG).show()
                isLoading = false
            }
        })
    }

    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF004D40), Color(0xFF00796B), Color(0xFF43A047))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🏃 Player Details",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = Color(0xFF1B5E20)
                )
            )
        },
        containerColor = Color.Transparent
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                player == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Player not found",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                else -> {
                    val p = player!!

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Profile Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Player Photo
                                if (!p.photo.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = "https://www.aaagrowers.co.ke/govcup/uploads/${p.photo}",
                                        contentDescription = "Player photo",
                                        modifier = Modifier
                                            .size(160.dp)
                                            .padding(8.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1B5E20)
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    DetailRow("ID", p.id.toString())
                                    DetailRow("ID No", p.id_no ?: "N/A")
                                    DetailRow("Year of Birth", p.year_of_birth ?: "N/A")
                                    DetailRow("Position", p.position)
                                    DetailRow("Team ID", p.team_id.toString())
                                    DetailRow("Joined", p.created_at ?: "N/A")
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = { navController.popBackStack() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF1B5E20),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(0.6f)
                                ) {
                                    Text("Back", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "⚽ Powered by Governors Cup Committee",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF004D40)
        )
        Text(
            text = value,
            color = Color(0xFF00796B)
        )
    }
}
