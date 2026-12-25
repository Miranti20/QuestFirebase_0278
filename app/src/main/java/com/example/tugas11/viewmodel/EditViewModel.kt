package com.example.tugas11.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas11.modeldata.DetailSiswa
import com.example.tugas11.modeldata.UIStateSiswa
import com.example.tugas11.modeldata.toDataSiswa
import com.example.tugas11.modeldata.toDetailSiswa
import com.example.tugas11.repositori.RepositorySiswa
import com.example.tugas11.view.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val idSiswa = checkNotNull(
        savedStateHandle.get<String>(DestinasiEdit.itemIdArg)?.toLongOrNull()
    ) { "ID siswa untuk halaman Edit tidak valid" }

    var uiStateSiswa by mutableStateOf<UIStateSiswa?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var saveFailed by mutableStateOf(false)
        private set

    init {
        loadSiswa()
    }

    fun loadSiswa() {
        if (isLoading || isSaving) return
        isLoading = true

        viewModelScope.launch {
            try {
                uiStateSiswa = repositorySiswa.getSatuSiswa(idSiswa)
                    ?.toDetailSiswa()
                    ?.let(::buatUiState)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiStateSiswa = null
            } finally {
                isLoading = false
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        if (isSaving || uiStateSiswa == null) return

        uiStateSiswa = buatUiState(detailSiswa)
        saveFailed = false
    }

    suspend fun editSatuSiswa(): Boolean {
        val state = uiStateSiswa ?: return false
        if (!state.isEntryValid || isSaving) return false

        isSaving = true
        saveFailed = false

        return try {
            val siswa = state.detailSiswa.copy(id = idSiswa).toDataSiswa()
            repositorySiswa.editSatuSiswa(idSiswa, siswa)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            saveFailed = true
            false
        } finally {
            isSaving = false
        }
    }

    private fun buatUiState(detailSiswa: DetailSiswa): UIStateSiswa {
        return UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = detailSiswa.nama.isNotBlank() &&
                    detailSiswa.alamat.isNotBlank() &&
                    detailSiswa.telpon.isNotBlank()
        )
    }
}