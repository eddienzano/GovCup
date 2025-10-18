package com.example.gvnrcup.ui.admin.operations

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.gvnrcup.api.ApiService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratePoolsScreen(api: ApiService, navController: NavHostController) {
    val scope = rememberCoroutineScope()
    Scaffold(topBar = { TopAppBar(title = { Text("Generate Pools") }) }) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = {
                scope.launch {
                    try {
                        // ✅ Use Map<String, String> instead of IdRequest
                        val res = api.generatePools(mapOf("id" to "all")).execute().body()
                        if (res?.status == "success") {
                            navController.popBackStack()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }) {
                Text("Generate Pools")
            }
        }
    }
}
