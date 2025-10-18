package com.example.gvnrcup.ui.admin.teams

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
fun RegisterTeamScreen(api: ApiService, navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }

    // Dropdown selections
    var selectedWard by remember { mutableStateOf<DropdownItem?>(null) }
    var selectedConstituency by remember { mutableStateOf<DropdownItem?>(null) }
    var selectedCounty by remember { mutableStateOf<DropdownItem?>(null) }

    // Dropdown options
    var wards by remember { mutableStateOf(listOf<DropdownItem>()) }
    var constituencies by remember { mutableStateOf(listOf<DropdownItem>()) }
    var counties by remember { mutableStateOf(listOf<DropdownItem>()) }

    // Load dropdown data from API
    LaunchedEffect(Unit) {
        try {
            val res = api.getDropdownData()
            if (res.status == "success" && res.data != null) {
                wards = res.data.wards
                constituencies = res.data.constituencies
                counties = res.data.counties
            } else {
                Toast.makeText(context, "Failed to load dropdowns", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error loading dropdowns: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Register Team",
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
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Team Information",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color(0xFF006E38),
                        fontWeight = FontWeight.Bold
                    )
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Team Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color(0xFF006E38),
                        unfocusedIndicatorColor = Color(0xFFBDBDBD),
                        focusedLabelColor = Color(0xFF006E38),
                        unfocusedLabelColor = Color.Gray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                DropdownFieldModern("Ward", wards, selectedWard) { selectedWard = it }
                DropdownFieldModern("Constituency (optional)", constituencies, selectedConstituency) { selectedConstituency = it }
                DropdownFieldModern("County (optional)", counties, selectedCounty) { selectedCounty = it }

                Button(
                    onClick = {
                        if (name.isBlank() || selectedWard == null) {
                            Toast.makeText(context, "Team name and ward are required", Toast.LENGTH_LONG).show()
                            return@Button
                        }

                        scope.launch {
                            try {
                                val req = RegisterTeamRequest(
                                    name = name,
                                    ward = selectedWard!!.id.toString(),
                                    constituency = selectedConstituency?.id?.toString(),
                                    county = selectedCounty?.id?.toString()
                                )
                                val res = api.registerTeam(req)
                                if (res.status == "success") {
                                    Toast.makeText(context, "Team registered successfully!", Toast.LENGTH_LONG).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF006E38),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Submit", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownFieldModern(
    label: String,
    options: List<DropdownItem>,
    selected: DropdownItem?,
    onSelect: (DropdownItem) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected?.name ?: "Select $label",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color(0xFF006E38),
                unfocusedIndicatorColor = Color(0xFFBDBDBD),
                focusedLabelColor = Color(0xFF006E38),
                unfocusedLabelColor = Color.Gray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.name, color = Color(0xFF333333)) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
