package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiMistakeService
import com.example.data.ai.PresetSample
import com.example.data.db.MistakeDatabase
import com.example.data.db.MistakeRepository
import com.example.data.model.MistakeEntity
import com.example.data.model.VariantQuestion
import com.example.util.PdfPrintAdapter
import com.example.util.PrintMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MistakeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MistakeRepository
    private val aiService = GeminiMistakeService()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, VariantQuestion::class.java)
    private val jsonAdapter = moshi.adapter<List<VariantQuestion>>(listType)

    init {
        val dao = MistakeDatabase.getDatabase(application).mistakeDao()
        repository = MistakeRepository(dao)
    }

    // Navigation state
    val selectedTab = MutableStateFlow(0) // 0: Recognition & Generation, 1: Notebook

    // --- Tab 1: Recognition & Generation State ---
    val selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageBitmap = MutableStateFlow<Bitmap?>(null)

    val isRecognizing = MutableStateFlow(false)
    val recognitionStepText = MutableStateFlow("")

    val extractedSubject = MutableStateFlow("数学")
    val extractedGrade = MutableStateFlow("高中")
    val extractedKnowledgePoint = MutableStateFlow("二次函数在闭区间上的最值与对称轴讨论")
    val extractedQuestion = MutableStateFlow("已知二次函数 f(x) = x² - 4x + 3，求函数在闭区间 [0, 3] 上的最大值和最小值。")
    val extractedAnalysis = MutableStateFlow("本题考察二次函数闭区间最值。易错点在于忽略对称轴 x=2 是否在区间 [0, 3] 内。")
    val extractedAnswer = MutableStateFlow("最小值 -1（在 x = 2 处），最大值 3（在 x = 0 处）。")

    val isEditingExtracted = MutableStateFlow(false)

    val isGeneratingVariants = MutableStateFlow(false)
    val generatedVariants = MutableStateFlow<List<VariantQuestion>>(emptyList())
    val isSavedToBank = MutableStateFlow(false)

    // --- Tab 2: Notebook State ---
    val selectedSubjectFilter = MutableStateFlow("全部")
    val searchQuery = MutableStateFlow("")
    val isMultiSelectMode = MutableStateFlow(false)
    val selectedMistakeIds = MutableStateFlow<Set<Long>>(emptySet())

    val rawSavedMistakes = repository.allMistakes

    val filteredMistakes: StateFlow<List<MistakeEntity>> = combine(
        rawSavedMistakes,
        selectedSubjectFilter,
        searchQuery
    ) { list, subject, query ->
        list.filter { item ->
            val matchSubject = subject == "全部" || item.subject == subject
            val matchQuery = query.isBlank() ||
                    item.originalQuestion.contains(query, ignoreCase = true) ||
                    item.knowledgePoint.contains(query, ignoreCase = true) ||
                    item.originalAnalysis.contains(query, ignoreCase = true)
            matchSubject && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Print Preview Modal State ---
    val showPrintPreviewDialog = MutableStateFlow(false)
    val previewPrintMode = MutableStateFlow(PrintMode.STUDENT_PRACTICE)
    val previewPaperTitle = MutableStateFlow("【错题举一反三特训卷】")
    val previewStudentName = MutableStateFlow("姓名：______  班级：______")
    val printTargetMistakes = MutableStateFlow<List<MistakeEntity>>(emptyList())

    // --- Detail View Dialog State ---
    val selectedDetailMistake = MutableStateFlow<MistakeEntity?>(null)

    // --- Action Methods ---

    fun onImagePicked(bitmap: Bitmap?, uri: Uri?) {
        selectedImageBitmap.value = bitmap
        selectedImageUri.value = uri
        isSavedToBank.value = false

        if (bitmap == null) return

        viewModelScope.launch {
            isRecognizing.value = true
            recognitionStepText.value = "📷 上传图片成功，正在通过 AI 识别题干..."

            val result = aiService.recognizeMistake(bitmap)

            extractedSubject.value = result.subject
            extractedGrade.value = result.grade
            extractedKnowledgePoint.value = result.knowledgePoint
            extractedQuestion.value = result.originalQuestion
            extractedAnalysis.value = result.originalAnalysis
            extractedAnswer.value = result.originalAnswer

            recognitionStepText.value = "✅ 错题识别成功，已提取知识点：" + result.knowledgePoint
            isRecognizing.value = false

            // Automatically generate 3 variant questions upon recognition!
            generateVariants()
        }
    }

    fun loadPresetSample(sample: PresetSample) {
        selectedImageBitmap.value = null
        selectedImageUri.value = null
        isSavedToBank.value = false

        extractedSubject.value = sample.result.subject
        extractedGrade.value = sample.result.grade
        extractedKnowledgePoint.value = sample.result.knowledgePoint
        extractedQuestion.value = sample.result.originalQuestion
        extractedAnalysis.value = sample.result.originalAnalysis
        extractedAnswer.value = sample.result.originalAnswer

        generateVariants()
    }

    fun generateVariants() {
        viewModelScope.launch {
            isGeneratingVariants.value = true
            isSavedToBank.value = false

            val variants = aiService.generateVariantQuestions(
                questionText = extractedQuestion.value,
                subject = extractedSubject.value,
                knowledgePoint = extractedKnowledgePoint.value
            )

            generatedVariants.value = variants
            isGeneratingVariants.value = false
        }
    }

    fun regenerateVariants() {
        generateVariants()
    }

    fun saveCurrentToMistakeBank() {
        if (extractedQuestion.value.isBlank()) return

        viewModelScope.launch {
            val variantsJson = jsonAdapter.toJson(generatedVariants.value)
            val entity = MistakeEntity(
                subject = extractedSubject.value,
                grade = extractedGrade.value,
                knowledgePoint = extractedKnowledgePoint.value,
                originalQuestion = extractedQuestion.value,
                originalAnalysis = extractedAnalysis.value,
                originalAnswer = extractedAnswer.value,
                imagePathOrUri = selectedImageUri.value?.toString(),
                createdAt = System.currentTimeMillis(),
                variantQuestionsJson = variantsJson
            )

            repository.insertMistake(entity)
            isSavedToBank.value = true
        }
    }

    // --- Notebook selection & deletion ---

    fun toggleMistakeSelection(id: Long) {
        val current = selectedMistakeIds.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        selectedMistakeIds.value = current
    }

    fun toggleSelectAll(allMistakes: List<MistakeEntity>) {
        if (selectedMistakeIds.value.size == allMistakes.size) {
            selectedMistakeIds.value = emptySet()
        } else {
            selectedMistakeIds.value = allMistakes.map { it.id }.toSet()
        }
    }

    fun deleteSelectedMistakes() {
        val ids = selectedMistakeIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.deleteMistakes(ids)
            selectedMistakeIds.value = emptySet()
        }
    }

    fun deleteSingleMistake(id: Long) {
        viewModelScope.launch {
            repository.deleteMistake(id)
        }
    }

    // --- Print Preview Trigger ---

    fun openPrintPreviewForSelected() {
        val currentSelected = selectedMistakeIds.value
        val all = filteredMistakes.value
        val targets = if (currentSelected.isNotEmpty()) {
            all.filter { currentSelected.contains(it.id) }
        } else {
            all
        }
        if (targets.isNotEmpty()) {
            printTargetMistakes.value = targets
            showPrintPreviewDialog.value = true
        }
    }

    fun openPrintPreviewForCurrentScan() {
        val variantsJson = jsonAdapter.toJson(generatedVariants.value)
        val tempScanMistake = MistakeEntity(
            id = -1,
            subject = extractedSubject.value,
            grade = extractedGrade.value,
            knowledgePoint = extractedKnowledgePoint.value,
            originalQuestion = extractedQuestion.value,
            originalAnalysis = extractedAnalysis.value,
            originalAnswer = extractedAnswer.value,
            variantQuestionsJson = variantsJson
        )
        printTargetMistakes.value = listOf(tempScanMistake)
        showPrintPreviewDialog.value = true
    }

    fun triggerPrint(context: android.content.Context) {
        val targets = printTargetMistakes.value
        if (targets.isEmpty()) return
        PdfPrintAdapter.doPrint(
            context = context,
            mistakes = targets,
            printMode = previewPrintMode.value,
            paperTitle = previewPaperTitle.value,
            studentName = previewStudentName.value
        )
        showPrintPreviewDialog.value = false
    }
}
