package com.example.tugas11.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas11.R
import com.example.tugas11.modeldata.DetailSiswa
import com.example.tugas11.modeldata.toDataSiswa
import com.example.tugas11.modeldata.toDetailSiswa
import com.example.tugas11.repositori.RepositorySiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditSiswaUiState(
    val detailSiswa: DetailSiswa? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorRes: Int? = null
) {
    val isEntryValid: Boolean
        get() = detailSiswa?.let {
            it.nama.isNotBlank() && it.alamat.isNotBlank() && it.telpon.isNotBlank()
        } == true
}

class EditViewModel(
    private val idSiswa: Long,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditSiswaUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSiswa()
    }

    fun loadSiswa() {
        val current = _uiState.value
        if (current.isLoading || current.isSaving || current.isSaved) return

        _uiState.value = EditSiswaUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                _uiState.value = EditSiswaUiState(
                    detailSiswa = siswa?.toDetailSiswa(),
                    errorRes = if (siswa == null) R.string.gagal else null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = EditSiswaUiState(errorRes = R.string.gagal)
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        val current = _uiState.value
        if (current.isSaving || current.isSaved) return

        _uiState.value = current.copy(detailSiswa = detailSiswa, errorRes = null)
    }

    fun simpanSiswa() {
        val current = _uiState.value
        val detailSiswa = current.detailSiswa ?: return
        if (!current.isEntryValid || current.isSaving || current.isSaved) return

        _uiState.value = current.copy(isSaving = true, errorRes = null)

        viewModelScope.launch {
            try {
                val siswa = detailSiswa.copy(
                    id = idSiswa,
                    nama = detailSiswa.nama.trim(),
                    alamat = detailSiswa.alamat.trim(),
                    telpon = detailSiswa.telpon.trim()
                ).toDataSiswa()

                repositorySiswa.editSatuSiswa(id = idSiswa, siswa = siswa)
                _uiState.value = current.copy(isSaved = true, errorRes = null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = current.copy(errorRes = R.string.gagal)
            }
        }
    }
}