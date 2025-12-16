package com.example.teachercontractnotifier.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate // Added import
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.teachercontractnotifier.data.TeacherContract
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    teachers: List<TeacherContract>,
    onAddClick: () -> Unit,
    onSchoolClick: (String) -> Unit,
    onImportClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    // Okul türlerine göre öğretmen sayılarını hesapla
    val ilkokulCount = teachers.count { it.school == "İlkokul" }
    val ortaokulCount = teachers.count { it.school == "Ortaokul" }
    val anasinifiCount = teachers.count { it.school == "Anasınıfı" }
    
    // Neon Colors
    val neonPink = Color(0xFFFF4081)
    val neonCyan = Color(0xFF00E5FF)
    val neonGreen = Color(0xFF76FF03)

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
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = neonCyan,
                    contentColor = Color.Black
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Ekle")
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                 // Custom Header with Date & Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Date & Time
                    val currentDateTime = remember {
                        val dateFormat = SimpleDateFormat("dd MMMM", Locale("tr"))
                        dateFormat.format(Date())
                    }
                    val currentTime = remember {
                        val timeFormat = SimpleDateFormat("HH:mm", Locale("tr"))
                        timeFormat.format(Date())
                    }
                    val currentDay = remember {
                        val dayFormat = SimpleDateFormat("EEEE", Locale("tr"))
                        dayFormat.format(Date())
                    }
                    
                    Column {
                        Text(
                            text = "SÖZLEŞME\nBİLDİRİCİ",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                            color = Color.White,
                            lineHeight = 32.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$currentDateTime, $currentDay",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    // Actions & Time
                    Column(horizontalAlignment = Alignment.End) {
                        Row {
                            IconButton(onClick = onImportClick) {
                                Icon(
                                    imageVector = Icons.Filled.Add, // Using Add as placeholder or import icon if available
                                    contentDescription = "Import",
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = onSettingsClick) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert, 
                                    contentDescription = "Ayarlar",
                                    tint = Color.White
                                )
                            }
                        }
                        Text(
                            text = currentTime,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = neonCyan
                        )
                    }
                }

                // 3 School Type Cards in a Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SchoolTypeCard(
                        schoolName = "Anasınıfı",
                        teacherCount = anasinifiCount,
                        neonColor = neonPink,
                        onClick = { onSchoolClick("Anasınıfı") },
                        modifier = Modifier.weight(1f)
                    )
                    
                    SchoolTypeCard(
                        schoolName = "İlkokul",
                        teacherCount = ilkokulCount,
                        neonColor = neonCyan,
                        onClick = { onSchoolClick("İlkokul") },
                        modifier = Modifier.weight(1f)
                    )
                    
                    SchoolTypeCard(
                        schoolName = "Ortaokul",
                        teacherCount = ortaokulCount,
                        neonColor = neonGreen,
                        onClick = { onSchoolClick("Ortaokul") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            
                // Yaklaşan sözleşme bitişleri
                val upcomingTeachers = teachers.filter {
                    val today = Calendar.getInstance().timeInMillis
                    val diffInMillis = it.endDate - today
                    val daysRemaining = (diffInMillis / (1000 * 60 * 60 * 24)).toInt()
                    daysRemaining in 0..30
                }.sortedBy { it.endDate }
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f) // Fill remaining space
                        .padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = "YAKLAŞAN BİTİŞLER",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    if (upcomingTeachers.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                             Text(
                                text = "Yaklaşan bitiş yok ✨",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.5f)
                             )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp) // Space for FAB
                        ) {
                            items(upcomingTeachers) { teacher ->
                                UpcomingContractCard(teacher)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SchoolTypeCard(
    schoolName: String,
    teacherCount: Int,
    neonColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(150.dp) // Fixed height
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f) // Glass effect
        ),
        border = BorderStroke(1.dp, neonColor.copy(alpha = 0.5f)), // Glowing border
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween, // Space out content
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Icon with Neon Glow
            Icon(
                imageVector = when(schoolName) {
                    "Anasınıfı" -> Icons.Filled.Edit 
                    "İlkokul" -> Icons.Filled.MenuBook 
                     else -> Icons.Filled.School
                }, 
                contentDescription = null,
                tint = neonColor,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = schoolName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )

            Text(
                text = "$teacherCount",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = neonColor
            )
        }
    }
}

@Composable
fun UpcomingContractCard(teacher: TeacherContract) {
    val today = Calendar.getInstance().timeInMillis
    val diffInMillis = teacher.endDate - today
    val daysRemaining = (diffInMillis / (1000 * 60 * 60 * 24)).toInt()
    val totalContractDays = 365 
    val progress = 1f - (daysRemaining.toFloat() / 30f).coerceIn(0f, 1f) 
    
    val urgencyColor = when {
        daysRemaining <= 7 -> Color(0xFFFF4081) // Neon Pink
        daysRemaining <= 15 -> Color(0xFFFFD740) // Neon Amber
        else -> Color(0xFF00E5FF) // Neon Cyan
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.08f) // Glass effect
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = teacher.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = teacher.school,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                
                Surface(
                    color = urgencyColor.copy(alpha = 0.15f),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if(daysRemaining < 0) "Bitti" else "$daysRemaining Gün",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = urgencyColor
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Neon Progress Bar
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp)),
                color = urgencyColor,
                trackColor = Color.White.copy(alpha = 0.1f),
            )
        }
    }
}

@Composable
fun TeacherItem(teacher: TeacherContract, onClick: () -> Unit, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    
    // Calculate remaining days
    val today = Calendar.getInstance().timeInMillis
    val endDate = teacher.endDate
    val diffInMillis = endDate - today
    val daysRemaining = (diffInMillis / (1000 * 60 * 60 * 24)).toInt()
    
    // Determine color based on days remaining
    val daysColor = when {
        daysRemaining <= 7 -> Color(0xFFFF4081) // Neon Pink
        daysRemaining <= 30 -> Color(0xFFFFD740) // Neon Amber
        else -> Color(0xFF00E5FF) // Neon Cyan
    }
    
    // Glassmorphic Card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f) // Glass effect
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = teacher.name, 
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                if (teacher.school.isNotBlank()) {
                    Text(
                        text = "Okul: ${teacher.school}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                if (teacher.branch.isNotBlank()) {
                    Text(
                        text = "Branş: ${teacher.branch}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Date & Countdown
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook, // Fallback icon, can be Calendar if available or just remove
                        contentDescription = null,
                        tint = daysColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${dateFormat.format(Date(teacher.endDate))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                     Surface(
                        color = daysColor.copy(alpha = 0.15f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                    ) {
                         val daysText = when {
                            daysRemaining < 0 -> "Süresi Doldu"
                            daysRemaining == 0 -> "Bugün"
                            else -> "$daysRemaining Gün"
                        }
                        Text(
                            text = daysText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = daysColor
                        )
                    }
                }
            }
            
            // Actions
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Edit Button
                IconButton(
                    onClick = onClick,
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Düzenle",
                        tint = Color(0xFF00E5FF), // Neon Cyan
                        modifier = Modifier.size(16.dp)
                    )
                }
                
                // Delete Button (can be more subtle or explicit)
                 IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add, // Using Add as "Close/Delete" styling if "Close" isn't standard, usually 'Delete' or 'Close'
                        contentDescription = "Sil",
                        tint = Color(0xFFFF4081), // Neon Pink
                        modifier = Modifier.rotate(45f).size(16.dp) // Rotate Add to make X
                    )
                }
            }
        }
    }
}
