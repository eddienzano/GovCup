package com.example.gvnrcup.ui.admin.teams

import android.widget.Toast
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.gvnrcup.api.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewTeamsScreen(api: ApiService, navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var counties by remember { mutableStateOf(listOf<DropdownItem>()) }
    var constituencies by remember { mutableStateOf(listOf<DropdownItem>()) }
    var wards by remember { mutableStateOf(listOf<DropdownItem>()) }

    var selectedCounty by remember { mutableStateOf<DropdownItem?>(null) }
    var selectedConstituency by remember { mutableStateOf<DropdownItem?>(null) }
    var selectedWard by remember { mutableStateOf<DropdownItem?>(null) }

    var teams by remember { mutableStateOf<List<Team>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    // Load dropdown data
    LaunchedEffect(Unit) {
        try {
            val res = api.getDropdownData()
            if (res.status == "success" && res.data != null) {
                counties = res.data.counties
                constituencies = res.data.constituencies
                wards = res.data.wards
            } else {
                Toast.makeText(context, "Failed to load dropdowns", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error loading dropdowns: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun fetchTeams(countyId: Int?, constituencyId: Int?, wardId: Int?) {
        scope.launch {
            isLoading = true
            try {
                val res = api.getTeams("all")
                if (res.status == "success") {
                    teams = res.data?.filter { team ->
                        (countyId == null || team.county_id == countyId) &&
                                (constituencyId == null || team.constituency_id == constituencyId) &&
                                (wardId == null || team.ward_id == wardId)
                    } ?: emptyList()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading teams: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "View Teams",
                        color = Color(0xFF006E38),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFEFFAF2), Color.White)
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Filter Teams",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color(0xFF006E38),
                        fontWeight = FontWeight.Bold
                    )
                )

                DropdownFieldModern("County", counties, selectedCounty) {
                    selectedCounty = it
                    selectedConstituency = null
                    selectedWard = null
                    fetchTeams(it.id, null, null)
                }

                val filteredConstituencies = if (selectedCounty != null)
                    constituencies.filter { c -> c.county_id == selectedCounty!!.id }
                else emptyList()

                DropdownFieldModern("Constituency", filteredConstituencies, selectedConstituency) {
                    selectedConstituency = it
                    selectedWard = null
                    fetchTeams(selectedCounty?.id, it.id, null)
                }

                val filteredWards = if (selectedConstituency != null)
                    wards.filter { w -> w.constituency_id == selectedConstituency!!.id }
                else emptyList()

                DropdownFieldModern("Ward", filteredWards, selectedWard) {
                    selectedWard = it
                    fetchTeams(selectedCounty?.id, selectedConstituency?.id, it.id)
                }

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF006E38))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(teams) { team ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        navController.navigate("teamDetails/${team.id}/${team.name}")
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = team.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color(0xFF006E38),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Ward ID: ${team.ward_id}",
                                        style = MaterialTheme.typography.bodySmall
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
