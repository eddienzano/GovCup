package com.example.gvnrcup.ui.admin.players

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.Player
import com.example.gvnrcup.api.Team
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewPlayersScreen(
    api: ApiService,
    onPlayerClick: (Player) -> Unit
) {
    var teams by remember { mutableStateOf<List<Team>>(emptyList()) }
    var selectedTeam by remember { mutableStateOf<Team?>(null) }
    var players by remember { mutableStateOf<List<Player>>(emptyList()) }
    var loadingTeams by remember { mutableStateOf(true) }
    var loadingPlayers by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Load teams on entry
    LaunchedEffect(Unit) {
        try {
            val response = api.getTeams()
            teams = response.data ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            loadingTeams = false
        }
    }

    // Main layout
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "View Players",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF006E38) // your theme green
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFE8F5E9), Color(0xFFF1F8E9))
                    )
                )
                .padding(padding)
                .padding(16.dp)
        ) {
            // Dropdown for teams
            if (loadingTeams) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF006E38))
                }
            } else if (teams.isNotEmpty()) {
                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    TextField(
                        value = selectedTeam?.name ?: "Select a Team",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Teams") },
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color(0xFF006E38),
                            unfocusedIndicatorColor = Color(0xFFBDBDBD),
                            focusedLabelColor = Color(0xFF006E38),
                            unfocusedLabelColor = Color.Gray,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        teams.forEach { team ->
                            DropdownMenuItem(
                                text = { Text(team.name) },
                                onClick = {
                                    expanded = false
                                    selectedTeam = team
                                    scope.launch {
                                        loadingPlayers = true
                                        try {
                                            val res = api.getPlayersByTeam(team.id)
                                            players = res.data ?: emptyList()
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        } finally {
                                            loadingPlayers = false
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Player list section
            when {
                loadingPlayers -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Color(0xFF006E38)) }

                players.isEmpty() && selectedTeam != null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { Text("No players found for ${selectedTeam!!.name}", color = Color.Gray) }

                players.isNotEmpty() -> {
                    Text(
                        "Players in ${selectedTeam?.name}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF006E38)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(players) { player ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(4.dp, RoundedCornerShape(16.dp))
                                    .clickable { onPlayerClick(player) },
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth()
                                ) {
                                    AsyncImage(
                                        model = "https://www.aaagrowers.co.ke/govcup/uploads/${player.photo}",
                                        contentDescription = "Player photo",
                                        modifier = Modifier
                                            .size(72.dp)
                                            .padding(end = 16.dp)
                                    )
                                    Column {
                                        Text(
                                            player.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF004D25)
                                            )
                                        )
                                        Text(
                                            "Position: ${player.position}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            "Team ID: ${player.team_id}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
