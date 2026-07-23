package com.example.data.ai

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.example.data.model.RecognitionResult
import com.example.data.model.VariantQuestion
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

class GeminiMistakeService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        // Resize image if very large to optimize speed and payload size
        val maxDim = 1024
        val scaledBitmap = if (width > maxDim || height > maxDim) {
            val ratio = width.toFloat() / height.toFloat()
            val targetWidth = if (ratio > 1) maxDim else (maxDim * ratio).toInt()
            val targetHeight = if (ratio > 1) (maxDim / ratio).toInt() else maxDim
            Bitmap.createScaledBitmap(this, targetWidth, targetHeight, true)
        } else {
            this
        }
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    suspend fun recognizeMistake(bitmap: Bitmap?): RecognitionResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || bitmap == null) {
            return@withContext FallbackMistakeGenerator.getMockRecognition("数学", "二次函数图像与最值")
        }

        try {
            val base64Image = bitmap.toBase64()
            val promptText = """
                你是一位全科高级教师。请精准识别图片中的错题。
                返回且仅返回一个合法的JSON对象（不要包含```json或格式修饰）：
                {
                  "subject": "科目(如: 数学/物理/化学/英语/语文/生物/历史)",
                  "grade": "年级(如: 初中/高中/小学)",
                  "knowledgePoint": "核心知识点名称(如: 二次函数极值/牛顿第二定律/定语从句)",
                  "originalQuestion": "错题完整题目文本",
                  "originalAnalysis": "解题思路与错因简析",
                  "originalAnswer": "参考答案"
                }
            """.trimIndent()

            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", promptText))
                            put(JSONObject().apply {
                                put("inlineData", JSONObject().apply {
                                    put("mimeType", "image/jpeg")
                                    put("data", base64Image)
                                })
                            })
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (!response.isSuccessful || responseString.isBlank()) {
                return@withContext FallbackMistakeGenerator.getMockRecognition("数学", "二次函数与最值")
            }

            val parsedText = extractTextFromGeminiResponse(responseString)
            val jsonObject = parseJsonObjectSafely(parsedText)

            RecognitionResult(
                subject = jsonObject.optString("subject", "数学"),
                grade = jsonObject.optString("grade", "高中"),
                knowledgePoint = jsonObject.optString("knowledgePoint", "核心知识点"),
                originalQuestion = jsonObject.optString("originalQuestion", "已知函数 f(x) = x² - 4x + 3，求函数在区间 [0, 3] 上的最大值与最小值。"),
                originalAnalysis = jsonObject.optString("originalAnalysis", "本题考察二次函数在闭区间上的最值问题。易错点在于未注意到对称轴 x=2 是否落在区间内。"),
                originalAnswer = jsonObject.optString("originalAnswer", "最小值 -1，最大值 3")
            )
        } catch (e: Exception) {
            e.printStackTrace()
            FallbackMistakeGenerator.getMockRecognition("数学", "二次函数与最值")
        }
    }

    suspend fun generateVariantQuestions(
        questionText: String,
        subject: String,
        knowledgePoint: String
    ): List<VariantQuestion> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext FallbackMistakeGenerator.generateFallbackVariants(questionText, subject, knowledgePoint)
        }

        try {
            val promptText = """
                你是一位中考与高考命题专家。请根据以下原错题及知识点，智能生成 3 道【举一反三】变式练习题。
                原题目：$questionText
                科目：$subject
                知识点：$knowledgePoint

                要求：
                1. 3道题目难度循序渐进（变式一：同类巩固；变式二：条件转换；变式三：综合拔高）。
                2. 每道题必须有：题目文本、参考答案、详细解析，以及【易错点分析】（重点分析学生极易掉入的思维陷阱或概念混淆点）。
                3. 返回且仅返回一个JSON数组（包含3个对象，不要包含```json标示）：
                [
                  {
                    "index": 1,
                    "title": "变式训练一（基础同类巩固）",
                    "question": "题目内容...",
                    "options": [],
                    "answer": "参考答案...",
                    "analysis": "步骤1... 步骤2...",
                    "errorPoints": "【易错点警示】此处极易混淆... 关键注意点：..."
                  },
                  {
                    "index": 2,
                    "title": "变式训练二（条件逆向变换）",
                    "question": "...",
                    "options": [],
                    "answer": "...",
                    "analysis": "...",
                    "errorPoints": "..."
                  },
                  {
                    "index": 3,
                    "title": "变式训练三（综合能力提升）",
                    "question": "...",
                    "options": [],
                    "answer": "...",
                    "analysis": "...",
                    "errorPoints": "..."
                  }
                ]
            """.trimIndent()

            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", promptText))
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (!response.isSuccessful || responseString.isBlank()) {
                return@withContext FallbackMistakeGenerator.generateFallbackVariants(questionText, subject, knowledgePoint)
            }

            val parsedText = extractTextFromGeminiResponse(responseString)
            val jsonArray = parseJsonArraySafely(parsedText)

            val resultList = mutableListOf<VariantQuestion>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                resultList.add(
                    VariantQuestion(
                        index = obj.optInt("index", i + 1),
                        title = obj.optString("title", "变式训练 ${i + 1}"),
                        question = obj.optString("question", ""),
                        answer = obj.optString("answer", ""),
                        analysis = obj.optString("analysis", ""),
                        errorPoints = obj.optString("errorPoints", "【易错点警示】请仔细审题，避免概念混淆。")
                    )
                )
            }

            if (resultList.isEmpty()) {
                FallbackMistakeGenerator.generateFallbackVariants(questionText, subject, knowledgePoint)
            } else {
                resultList
            }
        } catch (e: Exception) {
            e.printStackTrace()
            FallbackMistakeGenerator.generateFallbackVariants(questionText, subject, knowledgePoint)
        }
    }

    private fun extractTextFromGeminiResponse(jsonString: String): String {
        return try {
            val root = JSONObject(jsonString)
            val candidates = root.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val first = candidates.getJSONObject(0)
                val content = first.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    parts.getJSONObject(0).optString("text", "")
                } else ""
            } else ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun parseJsonObjectSafely(rawText: String): JSONObject {
        val clean = rawText.replace("```json", "").replace("```", "").trim()
        return try {
            val startIdx = clean.indexOf('{')
            val endIdx = clean.lastIndexOf('}')
            if (startIdx >= 0 && endIdx > startIdx) {
                JSONObject(clean.substring(startIdx, endIdx + 1))
            } else {
                JSONObject()
            }
        } catch (e: Exception) {
            JSONObject()
        }
    }

    private fun parseJsonArraySafely(rawText: String): JSONArray {
        val clean = rawText.replace("```json", "").replace("```", "").trim()
        return try {
            val startIdx = clean.indexOf('[')
            val endIdx = clean.lastIndexOf(']')
            if (startIdx >= 0 && endIdx > startIdx) {
                JSONArray(clean.substring(startIdx, endIdx + 1))
            } else {
                JSONArray()
            }
        } catch (e: Exception) {
            JSONArray()
        }
    }
}
