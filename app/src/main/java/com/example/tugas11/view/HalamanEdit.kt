package com.example.tugas11.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tugas11.R
import com.example.tugas11.view.route.DestinasiEdit
import com.example.tugas11.viewmodel.EditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSiswaScreen(
    navigateBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detailSiswa = state.detailSiswa
    val canEdit = !state.isSaving && !state.isSaved

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    BackHandler(enabled = !canEdit) {}

    Scaffold(
        modifier = modifier,
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = canEdit,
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

                detailSiswa != null -> {
                    FormTambahSiswa(
                        detailSiswa = detailSiswa,
                        modifier = Modifier.fillMaxWidth(),
                        onValueChange = viewModel::updateUiState,
                        enabled = canEdit
                    )

                    Button(
                        onClick = viewModel::simpanSiswa,
                        enabled = state.isEntryValid && canEdit,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val label = if (state.isSaving) {
                            R.string.loading
                        } else {
                            R.string.btn_submit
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

                if (detailSiswa == null) {
                    TextButton(onClick = viewModel::loadSiswa) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}