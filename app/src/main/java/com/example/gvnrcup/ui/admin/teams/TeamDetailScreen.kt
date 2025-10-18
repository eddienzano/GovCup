package com.example.gvnrcup.ui.admin.teams

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.ManageOfficialRequest
import com.example.gvnrcup.api.TeamOfficial
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDetailScreen(
    api: ApiService,
    navController: NavHostController,
    teamId: Int,
    teamName: String
) {
    val scope = rememberCoroutineScope()
    var officials by remember { mutableStateOf<List<TeamOfficial>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog states
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<TeamOfficial?>(null) }
    var showDeleteDialog by remember { mutableStateOf<TeamOfficial?>(null) }

    // Load officials
    LaunchedEffect(teamId) {
        loadOfficials(api, teamId) { officials = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Team: $teamName",
                        color = Color(0xFF006E38),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF006E38),
                contentColor = Color.White
            ) {
                Text("+", style = MaterialTheme.typography.titleLarge)
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF006E38))
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Team Details",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color(0xFF006E38),
                        fontWeight = FontWeight.Bold
                    )
                )
                Text("ID: $teamId", color = Color.Gray)
                Text("Name: $teamName", color = Color.Gray)

                Divider(
                    color = Color(0xFF006E38).copy(alpha = 0.3f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Text(
                    "Officials",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color(0xFF006E38),
                        fontWeight = FontWeight.Bold
                    )
                )

                if (officials.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No officials added yet.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(officials) { official ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        official.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF006E38)
                                        )
                                    )
                                    Text("Position: ${official.position}", color = Color.DarkGray)
                                    official.id_no?.let { Text("ID No: $it", color = Color.Gray) }
                                    official.phone?.let { Text("Phone: $it", color = Color.Gray) }

                                    Row(
                                        horizontalArrangement = Arrangement.End,
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) {
                                        TextButton(
                                            onClick = { showEditDialog = official },
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = Color(0xFF006E38)
                                            )
                                        ) { Text("Edit") }

                                        TextButton(
                                            onClick = { showDeleteDialog = official },
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = Color.Red
                                            )
                                        ) { Text("Delete") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Official Dialog
    if (showAddDialog) {
        OfficialDialog(
            title = "Add Official",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, pos, idNo, phone ->
                scope.launch {
                    isLoading = true
                    try {
                        val res = api.manageOfficial(
                            ManageOfficialRequest(
                                action = "add",
                                team_id = teamId,
                                name = name,
                                position = pos,
                                id_no = idNo,
                                phone = phone
                            )
                        )
                        if (res.status == "success") {
                            snackbarHostState.showSnackbar("Official added successfully")
                            loadOfficials(api, teamId) { officials = it }
                        } else {
                            snackbarHostState.showSnackbar("Error: ${res.message}")
                        }
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("Network error")
                    } finally {
                        isLoading = false
                        showAddDialog = false
                    }
                }
            }
        )
    }

    // Edit Official Dialog
    showEditDialog?.let { official ->
        OfficialDialog(
            title = "Edit Official",
            initialName = official.name,
            initialPosition = official.position,
            initialIdNo = official.id_no ?: "",
            initialPhone = official.phone ?: "",
            onDismiss = { showEditDialog = null },
            onConfirm = { name, pos, idNo, phone ->
                scope.launch {
                    isLoading = true
                    try {
                        val res = api.manageOfficial(
                            ManageOfficialRequest(
                                action = "update",
                                id = official.id,
                                name = name,
                                position = pos,
                                id_no = idNo,
                                phone = phone
                            )
                        )
                        if (res.status == "success") {
                            snackbarHostState.showSnackbar("Official updated successfully")
                            loadOfficials(api, teamId) { officials = it }
                        } else {
                            snackbarHostState.showSnackbar("Error: ${res.message}")
                        }
                    } catch (e: Exception) {
                        snackbarHostState.showSnackbar("Network error")
                    } finally {
                        isLoading = false
                        showEditDialog = null
                    }
                }
            }
        )
    }

    // Delete Dialog
    showDeleteDialog?.let { official ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Official") },
            text = { Text("Are you sure you want to delete ${official.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        isLoading = true
                        try {
                            val res = api.manageOfficial(
                                ManageOfficialRequest(
                                    action = "delete",
                                    id = official.id
                                )
                            )
                            if (res.status == "success") {
                                snackbarHostState.showSnackbar("Official deleted successfully")
                                loadOfficials(api, teamId) { officials = it }
                            } else {
                                snackbarHostState.showSnackbar("Error: ${res.message}")
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("Network error")
                        } finally {
                            isLoading = false
                            showDeleteDialog = null
                        }
                    }
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialDialog(
    title: String,
    initialName: String = "",
    initialPosition: String = "",
    initialIdNo: String = "",
    initialPhone: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var position by remember { mutableStateOf(initialPosition) }
    var idNo by remember { mutableStateOf(initialIdNo) }
    var phone by remember { mutableStateOf(initialPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                title,
                color = Color(0xFF006E38),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color(0xFF006E38),
                        unfocusedIndicatorColor = Color(0xFFBDBDBD)
                    )
                )
                OutlinedTextField(
                    value = position,
                    onValueChange = { position = it },
                    label = { Text("Position") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color(0xFF006E38),
                        unfocusedIndicatorColor = Color(0xFFBDBDBD)
                    )
                )
                OutlinedTextField(
                    value = idNo,
                    onValueChange = { idNo = it },
                    label = { Text("ID No") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color(0xFF006E38),
                        unfocusedIndicatorColor = Color(0xFFBDBDBD)
                    )
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color(0xFF006E38),
                        unfocusedIndicatorColor = Color(0xFFBDBDBD)
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, position, idNo, phone) },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF006E38))
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)
            ) { Text("Cancel") }
        }
    )
}
/**
 * Loads officials for a team via API.
 */
suspend fun loadOfficials(
    api: ApiService,
    teamId: Int,
    onLoaded: (List<TeamOfficial>) -> Unit
) {
    try {
        val response = api.getTeamOfficials(teamId)
        if (response.status == "success" && response.data != null) {
            onLoaded(response.data)
        } else {
            onLoaded(emptyList())
        }
    } catch (e: Exception) {
        e.printStackTrace()
        onLoaded(emptyList())
    }
}
