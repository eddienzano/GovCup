package com.example.gvnrcup.ui.admin.fixtures

import android.util.Log
import androidx.compose.foundation.background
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
import com.example.gvnrcup.api.ApiService
import com.example.gvnrcup.api.FixturePool
import com.example.gvnrcup.api.RegionItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixturesScreen(api: ApiService) {
    val scope = rememberCoroutineScope()

    var regionType by remember { mutableStateOf("") }
    var regionId by remember { mutableStateOf("") }
    var regions by remember { mutableStateOf<List<RegionItem>>(emptyList()) }
    var fixtures by remember { mutableStateOf<List<FixturePool>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val regionTypes = listOf("ward", "constituency", "county")

    // --- Load regions when regionType changes ---
    LaunchedEffect(regionType) {
        if (regionType.isNotEmpty()) {
            isLoading = true
            try {
                val res = api.getRegions(regionType)
                if (res.status == "success" && res.data != null) {
                    regions = res.data
                    error = null
                } else {
                    regions = emptyList()
                    error = res.message ?: "Failed to load regions"
                }
            } catch (e: Exception) {
                Log.e("REGIONS", "Failed to load regions", e)
                error = "Failed to load regions."
                regions = emptyList()
            } finally {
                isLoading = false
            }
        } else {
            regions = emptyList()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "🏆 View Fixtures",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        // ===== REGION TYPE DROPDOWN =====
        var expandedType by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandedType,
            onExpandedChange = { expandedType = !expandedType }
        ) {
            TextField(
                value = regionType.ifEmpty { "Select Region Type" },
                onValueChange = {},
                readOnly = true,
                label = { Text("Region Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedType,
                onDismissRequest = { expandedType = false }
            ) {
                regionTypes.forEach {
                    DropdownMenuItem(
                        text = { Text(it.replaceFirstChar { c -> c.uppercase() }) },
                        onClick = {
                            regionType = it
                            expandedType = false
                            regionId = ""
                            fixtures = emptyList()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ===== REGION DROPDOWN =====
        if (regions.isNotEmpty()) {
            var expandedRegion by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedRegion,
                onExpandedChange = { expandedRegion = !expandedRegion }
            ) {
                TextField(
                    value = regions.find { it.id.toString() == regionId }?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Region") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRegion) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedRegion,
                    onDismissRequest = { expandedRegion = false }
                ) {
                    regions.forEach {
                        DropdownMenuItem(
                            text = { Text(it.name) },
                            onClick = {
                                regionId = it.id.toString()
                                expandedRegion = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ===== LOAD FIXTURES BUTTON =====
        Button(
            onClick = {
                if (regionType.isNotEmpty() && regionId.isNotEmpty()) {
                    scope.launch {
                        isLoading = true
                        error = null
                        try {
                            val res = api.getFixturesByRegion(
                                mapOf(
                                    "region_type" to regionType,
                                    "region_id" to regionId
                                )
                            )
                            if (res.status == "success" && res.data != null) {
                                fixtures = res.data
                            } else {
                                error = res.message ?: "Failed to load fixtures"
                                fixtures = emptyList()
                            }
                        } catch (e: Exception) {
                            Log.e("FIXTURES", "Failed to load fixtures", e)
                            error = "Error: ${e.message}"
                            fixtures = emptyList()
                        } finally {
                            isLoading = false
                        }
                    }
                } else {
                    error = "Please select both region type and region."
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Load Fixtures")
        }

        Spacer(Modifier.height(16.dp))

        // ===== DISPLAY FIXTURES =====
        when {
            isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Text(error!!, color = Color.Red)
            }

            fixtures.isEmpty() -> {
                Text("No fixtures to display.")
            }

            else -> {
                LazyColumn {
                    items(fixtures) { pool ->
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    pool.pool_name,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.height(8.dp))
                                pool.fixtures.forEach { fx ->
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (fx.status.equals("Passed", true))
                                                    Color(0xFFF0F0F0)
                                                else
                                                    Color(0xFFE8F5E9)
                                            )
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Date: ${fx.match_date ?: "TBD"}")
                                            Text("${fx.team1} vs ${fx.team2}")
                                        }
                                        Text(
                                            fx.status,
                                            color = if (fx.status.equals("Passed", true))
                                                Color.Gray else Color(0xFF2E7D32),
                                            fontWeight = FontWeight.Bold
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
