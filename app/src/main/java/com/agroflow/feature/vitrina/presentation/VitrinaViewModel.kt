package com.agroflow.feature.vitrina.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agroflow.core.RetrofitClient
import com.agroflow.feature.vitrina.data.CreatePublicacionRequest
import com.agroflow.feature.vitrina.data.Publicacion
import com.agroflow.feature.vitrina.data.UpdateEstadoRequest
import com.agroflow.feature.vitrina.data.VitrinaApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody

class VitrinaViewModel : ViewModel() {
    private val apiService = RetrofitClient.getRetrofit().create(VitrinaApiService::class.java)

    private val _publicacionesActivas = MutableStateFlow<List<Publicacion>>(emptyList())
    val publicacionesActivas: StateFlow<List<Publicacion>> = _publicacionesActivas

    private val _misPublicaciones = MutableStateFlow<List<Publicacion>>(emptyList())
    val misPublicaciones: StateFlow<List<Publicacion>> = _misPublicaciones

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    /**
     * Reduce la imagen (máx. 1280px), la comprime a JPEG y la sube al backend.
     * Devuelve la URL completa de la imagen subida.
     */
    private suspend fun uploadImage(context: android.content.Context, imageUri: android.net.Uri): String {
        val file = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val resolver = context.contentResolver
            // 1) Leer solo dimensiones para calcular el factor de reducción
            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(imageUri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= 1280 || bounds.outHeight / (sample * 2) >= 1280) sample *= 2

            // 2) Decodificar reducida
            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = resolver.openInputStream(imageUri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, opts) }
                ?: throw IllegalStateException("No se pudo leer la imagen seleccionada")

            val f = java.io.File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
            java.io.FileOutputStream(f).use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, out)
            }
            bitmap.recycle()
            f
        }

        val reqFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val body = okhttp3.MultipartBody.Part.createFormData("file", file.name, reqFile)
        val uploadResponse = apiService.uploadImage(body)
        file.delete()
        return com.agroflow.core.session.SessionManager.baseUrl + uploadResponse.url.removePrefix("/")
    }

    fun loadPublicacionesActivas() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _publicacionesActivas.value = apiService.getPublicacionesActivas()
            } catch (e: Exception) {
                _error.value = "Error al cargar publicaciones: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMisPublicaciones(fincaId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _misPublicaciones.value = apiService.getPublicacionesByFinca(fincaId)
            } catch (e: Exception) {
                _error.value = "Error al cargar mis publicaciones: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createPublicacion(request: CreatePublicacionRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                apiService.createPublicacion(request)
                loadMisPublicaciones(request.fincaId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = "Error al crear publicación: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createPublicacionWithImage(
        context: android.content.Context,
        imageUri: android.net.Uri?,
        request: CreatePublicacionRequest,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                var finalUrl = request.imagenUrl
                if (imageUri != null) {
                    finalUrl = uploadImage(context, imageUri)
                }

                val finalRequest = request.copy(imagenUrl = finalUrl)
                apiService.createPublicacion(finalRequest)
                loadMisPublicaciones(request.fincaId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = "Error al crear: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateEstado(id: String, estado: String, fincaId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                apiService.updateEstadoPublicacion(id, UpdateEstadoRequest(estado))
                loadMisPublicaciones(fincaId)
            } catch (e: Exception) {
                _error.value = "Error al actualizar estado: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updatePublicacion(id: String, request: CreatePublicacionRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                apiService.updatePublicacion(id, request)
                loadMisPublicaciones(request.fincaId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = "Error al editar publicación: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updatePublicacionWithImage(
        id: String,
        context: android.content.Context,
        imageUri: android.net.Uri?,
        request: CreatePublicacionRequest,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                var finalUrl = request.imagenUrl
                if (imageUri != null && imageUri.scheme == "content") {
                    finalUrl = uploadImage(context, imageUri)
                }

                val finalRequest = request.copy(imagenUrl = finalUrl)
                apiService.updatePublicacion(id, finalRequest)
                loadMisPublicaciones(request.fincaId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = "Error al editar publicacin: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deletePublicacion(id: String, fincaId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                apiService.deletePublicacion(id)
                loadMisPublicaciones(fincaId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = "Error al eliminar publicación: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
