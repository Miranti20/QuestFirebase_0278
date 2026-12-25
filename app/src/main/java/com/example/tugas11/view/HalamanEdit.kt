package com.example.tugas11.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas11.R
import com.example.tugas11.view.route.DestinasiEdit
import com.example.tugas11.viewmodel.EditViewModel
import com.example.tugas11.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSiswaScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val uiStateSiswa = viewModel.uiStateSiswa

    Scaffold(
        modifier = modifier,
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = !viewModel.isSaving,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            when {
                viewModel.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.padding(
                        dimensionResource(R.dimen.padding_medium)
                    )
                )

                uiStateSiswa == null -> ErrorScreen(
                    retryAction = viewModel::loadSiswa,
                    modifier = Modifier.fillMaxWidth()
                )

                else -> {
                    EntrySiswaBody(
                        uiStateSiswa = uiStateSiswa.copy(
                            isEntryValid = uiStateSiswa.isEntryValid && !viewModel.isSaving
                        ),
                        onSiswaValueChange = viewModel::updateUiState,
                        onSaveClick = {
                            coroutineScope.launch {
                                if (viewModel.editSatuSiswa()) {
                                    navigateBack()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (viewModel.saveFailed) {
                        Text(
                            text = stringResource(R.string.gagal),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.padding_medium)
                            )
                        )
                    }
                }
            }
        }
    }
}