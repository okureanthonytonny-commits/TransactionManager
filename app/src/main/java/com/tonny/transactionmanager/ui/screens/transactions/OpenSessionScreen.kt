package com.tonny.transactionmanager.ui.screens.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tonny.transactionmanager.data.local.entities.Profile
import com.tonny.transactionmanager.viewmodel.TransactionViewModel

@Composable
fun OpenSessionScreen(
    viewModel: TransactionViewModel,
    onSessionOpened: (sessionId: Long) -> Unit
) {
    val profiles by viewModel.allProfiles.collectAsState(initial = emptyList())

    var selectedType by remember { mutableStateOf("SALE") }
    var selectedProfile by remember { mutableStateOf<Profile?>(null) }
    var typeDropdownOpen by remember { mutableStateOf(false) }
    var profileDropdownOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("New Session", style = MaterialTheme.typography.headlineMedium)

        // Session type picker
        Text("Type")
        Box {
            OutlinedButton(onClick = { typeDropdownOpen = true }) {
                Text(selectedType)
            }
            DropdownMenu(
                expanded = typeDropdownOpen,
                onDismissRequest = { typeDropdownOpen = false }
            ) {
                listOf("SALE", "PURCHASE").forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            selectedType = type
                            typeDropdownOpen = false
                        }
                    )
                }
            }
        }

        // Profile picker
        Text("Customer / Supplier (optional)")
        Box {
            OutlinedButton(onClick = { profileDropdownOpen = true }) {
                Text(selectedProfile?.displayName ?: "Anonymous")
            }
            DropdownMenu(
                expanded = profileDropdownOpen,
                onDismissRequest = { profileDropdownOpen = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Anonymous") },
                    onClick = {
                        selectedProfile = null
                        profileDropdownOpen = false
                    }
                )
                profiles.forEach { profile ->
                    DropdownMenuItem(
                        text = { Text(profile.displayName) },
                        onClick = {
                            selectedProfile = profile
                            profileDropdownOpen = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

//        Button(
//            onClick = {
//                viewModel.insertSession(
//                    type = selectedType,
//                    profileId = selectedProfile?.id,
//                    recordedBy = 1 // hardcoded for now, auth comes later
//                )
//                // TODO: navigate to session detail after insert
//            },
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Open Session")
//        }
    }
}