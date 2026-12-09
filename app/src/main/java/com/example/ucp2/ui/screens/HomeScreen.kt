package com.example.ucp2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2.model.Katalog
import com.example.ucp2.ui.components.EmptyStateView
import com.example.ucp2.ui.components.ErrorStateView
import com.example.ucp2.ui.components.KatalogCard
import com.example.ucp2.ui.components.LoadingView
import com.example.ucp2.ui.components.TernakTopAppBar
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.UiState

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    katalogViewModel: KatalogViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCreate: () -> Unit,
    onLogout: () -> Unit
) {
    val listState by katalogViewModel.katalogListState.collectAsState()
    val searchQuery by katalogViewModel.searchQuery.collectAsState()
    val sessionExpired by katalogViewModel.sessionExpired.collectAsState()

    LaunchedEffect(Unit) {
        katalogViewModel.loadKatalog()
    }

    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            katalogViewModel.acknowledgeSessionExpired()
            authViewModel.logout()
            onLogout()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = "Katalog TernakKU",
                actions = {
                    IconButton(onClick = { katalogViewModel.loadKatalog() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Ternak")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Halo, ${authViewModel.getCurrentUserName()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Terautentikasi JWT • Manajemen Katalog",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        val count = (listState as? UiState.Success<List<Katalog>>)?.data?.size ?: 0
                        Text(
                            text = "$count Hewan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { katalogViewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari nama atau jenis hewan...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { katalogViewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus Pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when (val state = listState) {
                is UiState.Loading -> LoadingView("Mengambil data katalog ternak...")
                is UiState.Error -> ErrorStateView(
                    message = state.message,
                    onRetry = { katalogViewModel.loadKatalog() }
                )
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            message = if (searchQuery.isNotBlank()) {
                                "Tidak ada ternak yang cocok dengan \"$searchQuery\"."
                            } else {
                                "Belum ada data katalog ternak. Tekan tombol + untuk menambah."
                            }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.data, key = { it.id }) { item ->
                                KatalogCard(
                                    item = item,
                                    onClick = { onNavigateToDetail(item.id) }
                                )
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}
