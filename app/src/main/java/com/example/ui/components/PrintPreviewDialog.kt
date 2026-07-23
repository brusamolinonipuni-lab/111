package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.MistakeEntity
import com.example.data.model.VariantQuestion
import com.example.util.PrintMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrintPreviewDialog(
    mistakes: List<MistakeEntity>,
    onDismiss: () -> Unit,
    onConfirmPrint: (mode: PrintMode, title: String, studentName: String) -> Unit
) {
    var selectedMode by remember { mutableStateOf(PrintMode.STUDENT_PRACTICE) }
    var paperTitle by remember { mutableStateOf("【错题举一反三特训卷】") }
    var studentName by remember { mutableStateOf("姓名：______  班级：______") }

    val moshi = remember { Moshi.Builder().add(KotlinJsonAdapterFactory()).build() }
    val listType = remember { Types.newParameterizedType(List::class.java, VariantQuestion::class.java) }
    val jsonAdapter = remember { moshi.adapter<List<VariantQuestion>>(listType) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PDF 打印与排版预览",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "关闭")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Selector Segmented Buttons
                Text(
                    text = "选择打印模式：",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedMode == PrintMode.STUDENT_PRACTICE,
                        onClick = { selectedMode = PrintMode.STUDENT_PRACTICE },
                        label = {
                            Text("📝 学生练习卷 (预留作答线)")
                        },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )

                    FilterChip(
                        selected = selectedMode == PrintMode.TEACHER_ANSWER,
                        onClick = { selectedMode = PrintMode.TEACHER_ANSWER },
                        label = {
                            Text("👨‍🏫 教师卷 (含解析易错点)")
                        },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Inputs
                OutlinedTextField(
                    value = paperTitle,
                    onValueChange = { paperTitle = it },
                    label = { Text("试卷主标题") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("考生信息栏") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "A4 页面排版预览 (共 ${mistakes.size} 道错题)：",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Page Paper Mock Box
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                    color = Color.White, // Paper White
                    shape = RoundedCornerShape(12.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        item {
                            // Paper Header
                            Text(
                                text = paperTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E40AF),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = studentName,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Divider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = Color.LightGray
                            )
                        }

                        itemsIndexed(mistakes) { mIndex, mistake ->
                            val variants = remember(mistake.variantQuestionsJson) {
                                try {
                                    jsonAdapter.fromJson(mistake.variantQuestionsJson) ?: emptyList()
                                } catch (e: Exception) {
                                    emptyList()
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                // Subject Tag
                                Surface(
                                    color = Color(0xFFEEF2FF),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "【错题 #${mIndex + 1} · ${mistake.subject}】考点：${mistake.knowledgePoint}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1D4ED8),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "【原错题】${mistake.originalQuestion}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Black
                                )

                                if (selectedMode == PrintMode.TEACHER_ANSWER && mistake.originalAnswer.isNotBlank()) {
                                    Text(
                                        text = "  原题答案：${mistake.originalAnswer}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF15803D),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "⚡【举一反三变式训练】",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )

                                variants.forEachIndexed { vIndex, variant ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "（${vIndex + 1}）${variant.question}",
                                        fontSize = 11.5.sp,
                                        color = Color.Black
                                    )

                                    if (selectedMode == PrintMode.STUDENT_PRACTICE) {
                                        // Answer writing lines
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Divider(
                                            color = Color.LightGray,
                                            thickness = 0.8.dp,
                                            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
                                        )
                                    } else {
                                        if (variant.answer.isNotBlank()) {
                                            Text(
                                                text = "    答案：${variant.answer}",
                                                fontSize = 10.5.sp,
                                                color = Color(0xFF15803D)
                                            )
                                        }
                                        if (variant.analysis.isNotBlank()) {
                                            Text(
                                                text = "    解析：${variant.analysis}",
                                                fontSize = 10.5.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                        if (variant.errorPoints.isNotBlank()) {
                                            Text(
                                                text = "    易错点：${variant.errorPoints}",
                                                fontSize = 10.5.sp,
                                                color = Color(0xFFB91C1C),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Divider(
                                    modifier = Modifier.padding(top = 12.dp),
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Print Action Button
                val context = LocalContext.current
                Button(
                    onClick = {
                        onConfirmPrint(selectedMode, paperTitle, studentName)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "立即调用系统打印 / 导出 PDF",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
