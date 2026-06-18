package com.example.appbanco_s8.ui.transferencia_programada

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appbanco_s8.data.repository.TransferenciaProgramadaRepository

class TransferenciaProgramadaViewModelFactory(
    private val repository: TransferenciaProgramadaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransferenciaProgramadaViewModel::class.java)) {
            return TransferenciaProgramadaViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}