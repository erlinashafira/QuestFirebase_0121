package com.example.firebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.modeldata.Siswa
import com.example.firebase.repositori.RepositorySiswa
import com.example.firebase.view.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satuSiswa: Siswa) : StatusUIDetail
    data object Error : StatusUIDetail
    data object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val idSiswa: Long = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    init {
        getSatuSiswa()
    }

    fun getSatuSiswa() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            val hasil = repositorySiswa.getSatuSiswa(idSiswa)
            statusUIDetail = if (hasil != null) {
                StatusUIDetail.Success(hasil)
            } else {
                StatusUIDetail.Error
            }
        }
    }

    suspend fun hapusSatuSiswa(): Boolean {
        return try {
            repositorySiswa.hapusSatuSiswa(idSiswa)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
