package com.example.gvnrcup.ui.admin.pools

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
fun PoolsScreen(api: ApiService) {
    var pools by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = api.getPools(mapOf("id" to "all")).execute().body()
                if (res?.status == "success" && res.data is List<*>) {
                    @Suppress("UNCHECKED_CAST")
                    pools = res.data as List<Map<String, Any>>
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Pools") }) }) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
            items(pools) { p ->
                Text("Pool ${p["name"]}: ${p["teams"]}")
            }
        }
    }
}
