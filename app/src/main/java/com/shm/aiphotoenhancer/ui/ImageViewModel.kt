package com.shm.aiphotoenhancer.ui

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shm.aiphotoenhancer.data.repository.ImageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ImageViewModel : ViewModel() {

    private val repository = ImageRepository()

    private val _enhancedImage = MutableLiveData<Bitmap?>()
    val enhancedImage: LiveData<Bitmap?> get() = _enhancedImage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun uploadImage(file: File) {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.enhanceImage(file)
            }

            _isLoading.value = false

            result.onSuccess { bitmap ->
                _enhancedImage.value = bitmap
            }.onFailure { exception ->
                _error.value = exception.message ?: "Unknown Error"
            }
        }
    }
}
