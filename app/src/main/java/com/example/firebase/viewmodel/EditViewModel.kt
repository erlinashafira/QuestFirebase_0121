package com.example.firebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.modeldata.DetailSiswa
import com.example.firebase.modeldata.UIStateSiswa
import com.example.firebase.modeldata.toDataSiswa
import com.example.firebase.modeldata.toUiStateSiswa
import com.example.firebase.repositori.RepositorySiswa
import com.example.firebase.view.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    val idSiswa: Long = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var isError by mutableStateOf(false)
        private set

    init {
        muatDataSiswa()
    }

    fun muatDataSiswa() {
        viewModelScope.launch {
            isLoading = true
            isError = false
            val siswa = repositorySiswa.getSatuSiswa(idSiswa)
            if (siswa != null) {
                uiStateSiswa = siswa.toUiStateSiswa(isEntryValid = true)
            } else {
                isError = true
            }
            isLoading = false
        }
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
    }

    suspend fun editSatuSiswa(): Boolean {
        if (!validasiInput()) return false
        return try {
            repositorySiswa.editSatuSiswa(
                idSiswa,
                uiStateSiswa.detailSiswa.toDataSiswa().copy(id = idSiswa)
            )
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
