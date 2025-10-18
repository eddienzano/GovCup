package com.example.gvnrcup.ui.admin.operations

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.UpdateScoresRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateScoresScreen(api: ApiService, navController: NavHostController) {
    var matchId by remember { mutableStateOf("") }
    var homeScore by remember { mutableStateOf("") }
    var awayScore by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(topBar = { TopAppBar(title = { Text("Update Scores") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = matchId, onValueChange = { matchId = it }, label = { Text("Match ID") })
            OutlinedTextField(value = homeScore, onValueChange = { homeScore = it }, label = { Text("Home Score") })
            OutlinedTextField(value = awayScore, onValueChange = { awayScore = it }, label = { Text("Away Score") })
            Button(onClick = {
                scope.launch {
                    try {
                        val res = api.updateScores(UpdateScoresRequest(matchId, homeScore, awayScore)).execute().body()
                        if (res?.status == "success") navController.popBackStack()
                    } catch (e: Exception) { e.printStackTrace() }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Update") }
        }
    }
}
