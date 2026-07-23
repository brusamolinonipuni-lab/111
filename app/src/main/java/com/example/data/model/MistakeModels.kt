package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class VariantQuestion(
    val index: Int = 1,
    val title: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val answer: String = "",
    val analysis: String = "",
    val errorPoints: String = "" // 易错点分析 & 高亮关键词
)

data class RecognitionResult(
    val subject: String = "数学",
    val grade: String = "高中",
    val knowledgePoint: String = "",
    val originalQuestion: String = "",
    val originalAnalysis: String = "",
    val originalAnswer: String = ""
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val grade: String = "初中",
    val knowledgePoint: String,
    val originalQuestion: String,
    val originalAnalysis: String = "",
    val originalAnswer: String = "",
    val imagePathOrUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val variantQuestionsJson: String = "[]"
)

class MistakeConverters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, VariantQuestion::class.java)
    private val adapter = moshi.adapter<List<VariantQuestion>>(listType)

    @TypeConverter
    fun fromVariantQuestionsList(list: List<VariantQuestion>): String {
        return adapter.toJson(list)
    }

    @TypeConverter
    fun toVariantQuestionsList(json: String): List<VariantQuestion> {
        return try {
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
