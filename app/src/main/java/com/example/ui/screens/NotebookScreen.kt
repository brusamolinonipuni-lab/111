package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MistakeEntity
import com.example.ui.MistakeViewModel
import com.example.ui.components.MistakeCard
import com.example.ui.components.MistakeDetailDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookScreen(viewModel: MistakeViewModel) {
    val mistakes by viewModel.filteredMistakes.collectAsState()
    val rawAllMistakes by viewModel.rawSavedMistakes.collectAsState(initial = emptyList())

    val selectedSubjectFilter by viewModel.selectedSubjectFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isMultiSelectMode by viewModel.isMultiSelectMode.collectAsState()
    val selectedIds by viewModel.selectedMistakeIds.collectAsState()

    val selectedDetailMistake by viewModel.selectedDetailMistake.collectAsState()

    val subjects = listOf("全部", "数学", "物理", "英语", "化学", "语文", "生物", "历史")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("搜索错题、知识点考点或解析...", fontSize = 13.sp) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "清除搜索")
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Subject Chips Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(subjects) { subj ->
                FilterChip(
                    selected = selectedSubjectFilter == subj,
                    onClick = { viewModel.selectedSubjectFilter.value = subj },
                    label = { Text(subj, fontSize = 12.sp, fontWeight = if (selectedSubjectFilter == subj) FontWeight.Bold else FontWeight.Normal) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = androidx.compose.ui.graphics.Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Top Action Bar ("全选/多选" & "打印" & "删除")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = isMultiSelectMode,
                        onClick = {
                            viewModel.isMultiSelectMode.value = !isMultiSelectMode
                            if (!viewModel.isMultiSelectMode.value) {
                                viewModel.selectedMistakeIds.value = emptySet()
                            }
                        },
                        label = {
                            Text(if (isMultiSelectMode) "退出多选" else "多选管理", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        },
                        shape = CircleShape,
                        leadingIcon = {
                            Icon(
                                imageVector = if (isMultiSelectMode) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )

                    if (isMultiSelectMode && mistakes.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        TextButton(onClick = { viewModel.toggleSelectAll(mistakes) }) {
                            Text(
                                text = if (selectedIds.size == mistakes.size) "取消全选" else "全选",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isMultiSelectMode && selectedIds.isNotEmpty()) {
                        IconButton(onClick = { viewModel.deleteSelectedMistakes() }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "删除选中项",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.openPrintPreviewForSelected() },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        enabled = mistakes.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val printLabel = if (selectedIds.isNotEmpty()) "打印选中的 ${selectedIds.size} 项" else "打印全部 (${mistakes.size})"
                        Text(text = printLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mistake Cards List or Empty State
        if (mistakes.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "错题本暂无记录",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "切换至『错题识别』拍照并生成举一反三后保存",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.selectedTab.value = 0 },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("去拍照识别错题")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(mistakes, key = { it.id }) { mistake ->
                    MistakeCard(
                        mistake = mistake,
                        isSelected = selectedIds.contains(mistake.id),
                        isSelectionMode = isMultiSelectMode,
                        onSelectToggle = { viewModel.toggleMistakeSelection(mistake.id) },
                        onCardClick = { viewModel.selectedDetailMistake.value = mistake },
                        onDeleteClick = { viewModel.deleteSingleMistake(mistake.id) },
                        onPrintClick = {
                            viewModel.printTargetMistakes.value = listOf(mistake)
                            viewModel.showPrintPreviewDialog.value = true
                        }
                    )
                }
            }
        }
    }

    // Detail Dialog
    if (selectedDetailMistake != null) {
        MistakeDetailDialog(
            mistake = selectedDetailMistake!!,
            onDismiss = { viewModel.selectedDetailMistake.value = null },
            onPrintSingle = { m ->
                viewModel.printTargetMistakes.value = listOf(m)
                viewModel.showPrintPreviewDialog.value = true
            },
            onDeleteSingle = { id ->
                viewModel.deleteSingleMistake(id)
            }
        )
    }
}
