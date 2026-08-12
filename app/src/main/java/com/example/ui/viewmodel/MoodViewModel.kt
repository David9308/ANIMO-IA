package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.MoodDatabase
import com.example.data.model.MoodEntity
import com.example.data.repository.MoodRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

data class MoodUiState(
    val isAnalyzing: Boolean = false,
    val analysisProgressText: String = "",
    val currentCapturedBitmap: Bitmap? = null,
    val activeResultEntity: MoodEntity? = null,
    val errorMessage: String? = null,
    val selectedTab: Int = 0, // 0 = Inicio, 1 = Historial, 2 = Respiración
    val isCameraPickerOpen: Boolean = false
)

class MoodViewModel(private val repository: MoodRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MoodUiState())
    val uiState: StateFlow<MoodUiState> = _uiState.asStateFlow()

    val allEvaluations: StateFlow<List<MoodEntity>> = repository.allEvaluations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val latestEvaluation: StateFlow<MoodEntity?> = repository.latestEvaluation
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun setSelectedTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    fun openCameraPicker(open: Boolean) {
        _uiState.update { it.copy(isCameraPickerOpen = open) }
    }

    fun processCapturedImage(bitmap: Bitmap, userNotes: String? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysisProgressText = "Optimizando fotografía...",
                    currentCapturedBitmap = bitmap,
                    errorMessage = null,
                    isCameraPickerOpen = false
                )
            }

            val base64Image = bitmapToBase64(bitmap)

            delay(300)
            _uiState.update { it.copy(analysisProgressText = "Escaneando microexpresiones faciales...") }

            delay(400)
            _uiState.update { it.copy(analysisProgressText = "Procesando estado anímico con IA...") }

            val result = repository.analyzeImageAndSave(base64Image, userNotes = userNotes)

            result.onSuccess { entity ->
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysisProgressText = "",
                        activeResultEntity = entity
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysisProgressText = "",
                        errorMessage = "No se pudo realizar el análisis: ${error.localizedMessage}"
                    )
                }
            }
        }
    }

    fun analyzeSampleFace(sampleType: String) {
        viewModelScope.launch {
            val sampleBitmap = createSampleFaceBitmap(sampleType)
            processCapturedImage(sampleBitmap, userNotes = "Análisis de prueba ($sampleType)")
        }
    }

    fun deleteEvaluation(id: Long) {
        viewModelScope.launch {
            repository.deleteEvaluation(id)
            if (_uiState.value.activeResultEntity?.id == id) {
                _uiState.update { it.copy(activeResultEntity = null) }
            }
        }
    }

    fun dismissResultModal() {
        _uiState.update { it.copy(activeResultEntity = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun showResultDetail(entity: MoodEntity) {
        _uiState.update { it.copy(activeResultEntity = entity) }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        // Compress bitmap to keep size reasonable for API call
        val maxDimension = 800
        val width = bitmap.width
        val height = bitmap.height
        val scaledBitmap = if (width > maxDimension || height > maxDimension) {
            val scale = maxDimension.toFloat() / maxOf(width, height)
            Bitmap.createScaledBitmap(bitmap, (width * scale).toInt(), (height * scale).toInt(), true)
        } else {
            bitmap
        }
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    private fun createSampleFaceBitmap(moodType: String): Bitmap {
        val width = 400
        val height = 400
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            color = when (moodType) {
                "Alegre" -> Color.parseColor("#FEF3C7")
                "Calmo" -> Color.parseColor("#E0F2FE")
                "Estresado" -> Color.parseColor("#FEE2E2")
                else -> Color.parseColor("#F3E8FF")
            }
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val facePaint = Paint().apply {
            color = Color.parseColor("#FDE047")
            isAntiAlias = true
        }
        canvas.drawCircle(width / 2f, height / 2f, 140f, facePaint)

        val eyePaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            isAntiAlias = true
            strokeWidth = 10f
            style = Paint.Style.STROKE
        }
        // Left & Right Eyes
        canvas.drawCircle(width / 2f - 45f, height / 2f - 30f, 12f, eyePaint.apply { style = Paint.Style.FILL })
        canvas.drawCircle(width / 2f + 45f, height / 2f - 30f, 12f, eyePaint.apply { style = Paint.Style.FILL })

        // Mouth curve according to mood
        val mouthPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            strokeWidth = 12f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        when (moodType) {
            "Alegre" -> {
                canvas.drawArc(
                    width / 2f - 60f, height / 2f,
                    width / 2f + 60f, height / 2f + 70f,
                    0f, 180f, false, mouthPaint
                )
            }
            "Estresado" -> {
                canvas.drawArc(
                    width / 2f - 50f, height / 2f + 40f,
                    width / 2f + 50f, height / 2f + 90f,
                    180f, 180f, false, mouthPaint
                )
            }
            else -> {
                canvas.drawLine(
                    width / 2f - 50f, height / 2f + 45f,
                    width / 2f + 50f, height / 2f + 45f, mouthPaint
                )
            }
        }

        return bitmap
    }
}

class MoodViewModelFactory(private val repository: MoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MoodViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
