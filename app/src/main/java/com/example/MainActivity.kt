package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MistakeViewModel
import com.example.ui.components.PrintPreviewDialog
import com.example.ui.screens.NotebookScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MistakeViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val selectedTab by viewModel.selectedTab.collectAsState()
                val showPrintPreview by viewModel.showPrintPreviewDialog.collectAsState()
                val printTargets by viewModel.printTargetMistakes.collectAsState()
                val context = LocalContext.current

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.DocumentScanner,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "错题举一反三",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = Color(0xFFD1E4FF),
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    ) {
                                        Text(
                                            text = "Bento AI",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0061A4),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xFFF3F3FA),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { viewModel.selectedTab.value = 0 },
                                icon = {
                                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "错题识别")
                                },
                                label = { Text("错题识别", fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF001D36),
                                    selectedTextColor = Color(0xFF0061A4),
                                    indicatorColor = Color(0xFFD1E4FF)
                                )
                            )

                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { viewModel.selectedTab.value = 1 },
                                icon = {
                                    Icon(imageVector = Icons.Default.MenuBook, contentDescription = "错题本")
                                },
                                label = { Text("错题本", fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF001D36),
                                    selectedTextColor = Color(0xFF0061A4),
                                    indicatorColor = Color(0xFFD1E4FF)
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(targetState = selectedTab, label = "TabSwitch") { tab ->
                            when (tab) {
                                0 -> ScanScreen(viewModel = viewModel)
                                1 -> NotebookScreen(viewModel = viewModel)
                            }
                        }
                    }
                }

                // Global Print Preview Modal
                if (showPrintPreview) {
                    PrintPreviewDialog(
                        mistakes = printTargets,
                        onDismiss = { viewModel.showPrintPreviewDialog.value = false },
                        onConfirmPrint = { _, _, _ ->
                            viewModel.triggerPrint(context)
                        }
                    )
                }
            }
        }
    }
}
