package com.example.gvnrcup.ui.admin.standings

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.IdRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(api: ApiService) {
    var standings by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = api.getStandings(mapOf("id" to "all")).execute().body()
                if (res?.status == "success" && res.data is List<*>) {
                    @Suppress("UNCHECKED_CAST")
                    standings = res.data as List<Map<String, Any>>
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Standings") }) }) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
            items(standings) { s ->
                Text("${s["team"]}: ${s["points"]} pts")
            }
        }
    }
}
