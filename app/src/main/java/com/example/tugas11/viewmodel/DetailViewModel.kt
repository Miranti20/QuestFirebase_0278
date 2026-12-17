package com.example.tugas11.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas11.R
import com.example.tugas11.modeldata.Siswa
import com.example.tugas11.repositori.RepositorySiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailSiswaUiState(
    val siswa: Siswa? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val errorRes: Int? = null
)

class DetailViewModel(
    private val idSiswa: Long,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailSiswaUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSiswa()
    }

    fun loadSiswa() {
        val current = _uiState.value
        if (current.isLoading || current.isDeleting || current.isDeleted) return

        _uiState.value = DetailSiswaUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                _uiState.value = DetailSiswaUiState(
                    siswa = siswa,
                    errorRes = if (siswa == null) R.string.gagal else null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = DetailSiswaUiState(errorRes = R.string.gagal)
            }
        }
    }

    fun hapusSiswa() {
        val current = _uiState.value
        if (current.siswa == null || current.isDeleting || current.isDeleted) return

        _uiState.value = current.copy(isDeleting = true, errorRes = null)

        viewModelScope.launch {
            try {
                repositorySiswa.hapusSatuSiswa(idSiswa)
                _uiState.value = DetailSiswaUiState(isDeleted = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = current.copy(errorRes = R.string.gagal)
            }
        }
    }
}