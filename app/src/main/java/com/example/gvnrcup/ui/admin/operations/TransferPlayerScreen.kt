package com.example.gvnrcup.ui.admin.operations

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.TransferPlayerRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferPlayerScreen(api: ApiService, navController: NavHostController) {
    var playerId by remember { mutableStateOf("") }
    var newTeamId by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(topBar = { TopAppBar(title = { Text("Transfer Player") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = playerId, onValueChange = { playerId = it }, label = { Text("Player ID") })
            OutlinedTextField(value = newTeamId, onValueChange = { newTeamId = it }, label = { Text("New Team ID") })
            Button(onClick = {
                scope.launch {
                    try {
                        val res = api.transferPlayer(TransferPlayerRequest(playerId, newTeamId)).execute().body()
                        if (res?.status == "success") navController.popBackStack()
                    } catch (e: Exception) { e.printStackTrace() }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Transfer") }
        }
    }
}
