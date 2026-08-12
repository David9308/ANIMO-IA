package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "mood_evaluations")
data class MoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val primaryEmotion: String,
    val emotionEmoji: String,
    val moodScore: Int,
    val stressLevel: String,
    val energyLevel: String,
    val facialCues: String,
    val empathySummary: String,
    val recommendationsJson: String, // Comma or JSON array of recommendations
    val positiveAffirmation: String,
    val imageBase64: String? = null,
    val userNotes: String? = null
)

@JsonClass(generateAdapter = true)
data class SecondaryEmotionDto(
    val emotion: String,
    val percentage: Int
)

@JsonClass(generateAdapter = true)
data class MoodAiAnalysisResult(
    val primaryEmotion: String,
    val emotionEmoji: String,
    val moodScore: Int,
    val stressLevel: String,
    val energyLevel: String,
    val facialCues: String,
    val empathySummary: String,
    val secondaryEmotions: List<SecondaryEmotionDto> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val positiveAffirmation: String
)
