package com.example.teachercontractnotifier.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.teachercontractnotifier.data.TeacherContract

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolTeachersScreen(
    schoolType: String,
    teachers: List<TeacherContract>,
    onBackClick: () -> Unit,
    onTeacherClick: (TeacherContract) -> Unit,
    onDeleteClick: (TeacherContract) -> Unit
) {
    val filteredTeachers = teachers.filter { it.school == schoolType }
    
    // Dark Premium Background
    val darkGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Dark Blue
            Color(0xFF1E1E2E), // Mid
            Color(0xFF000000)  // Black
        )
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkGradient)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { 
                        Text(
                            "$schoolType Öğretmenleri",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.Default.ArrowBack, 
                                contentDescription = "Geri",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { padding ->
            if (filteredTeachers.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Bu okulda kayıtlı öğretmen yok.",
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredTeachers) { teacher ->
                        TeacherItem(
                            teacher = teacher,
                            onClick = { onTeacherClick(teacher) },
                            onDelete = { onDeleteClick(teacher) }
                        )
                    }
                }
            }
        }
    }
}
