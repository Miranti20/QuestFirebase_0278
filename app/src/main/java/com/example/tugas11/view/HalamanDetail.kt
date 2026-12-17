package com.example.tugas11.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tugas11.R
import com.example.tugas11.view.route.DestinasiDetail
import com.example.tugas11.viewmodel.DetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    navigateToEditItem: (Long) -> Unit,
    navigateBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: DetailViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val siswa = state.siswa
    val canNavigateBack = !state.isDeleting && !state.isDeleted

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onDeleted()
    }

    BackHandler(enabled = !canNavigateBack) {}

    Scaffold(
        modifier = modifier,
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = canNavigateBack,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        val padding = dimensionResource(R.dimen.padding_medium)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(padding)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator()

                siswa != null -> {
                    ItemSiswa(
                        siswa = siswa,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { navigateToEditItem(siswa.id) },
                        enabled = !state.isDeleting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.update))
                    }

                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        enabled = !state.isDeleting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val label = if (state.isDeleting) {
                            R.string.loading
                        } else {
                            R.string.delete
                        }
                        Text(stringResource(label))
                    }
                }
            }

            state.errorRes?.let { errorRes ->
                Text(
                    text = stringResource(errorRes),
                    color = MaterialTheme.colorScheme.error
                )

                if (siswa == null) {
                    TextButton(onClick = viewModel::loadSiswa) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }

    if (showDeleteDialog && siswa != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.attention)) },
            text = { Text(stringResource(R.string.tanya)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.hapusSiswa()
                    }
                ) {
                    Text(stringResource(R.string.yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }
}