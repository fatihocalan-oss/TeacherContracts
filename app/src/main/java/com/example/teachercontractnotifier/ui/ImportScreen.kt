package com.example.teachercontractnotifier.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.teachercontractnotifier.data.TeacherContract
import com.example.teachercontractnotifier.utils.ExcelImportHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    onBack: () -> Unit,
    onImportFinished: (List<TeacherContract>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isImporting by remember { mutableStateOf(false) }

    // Neon Colors
    val neonCyan = Color(0xFF00E5FF)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isImporting = true
            scope.launch {
                val helper = ExcelImportHelper(context)
                val teachers = helper.parseExcelFile(uri)
                if (teachers.isNotEmpty()) {
                    onImportFinished(teachers)
                    Toast.makeText(context, "${teachers.size} öğretmen eklendi.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Dosyadan veri okunamadı.", Toast.LENGTH_SHORT).show()
                }
                isImporting = false
            }
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val outputStream = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)
                    }
                    if (outputStream != null) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            com.example.teachercontractnotifier.utils.ExcelGenerator.generateSampleTeachersExcel(outputStream)
                        }
                         Toast.makeText(context, "Şablon kaydedildi.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                   e.printStackTrace()
                   Toast.makeText(context, "Şablon kaydedilemedi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Dark Premium Background Pattern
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
                            "Excel'den Yükle",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isImporting) {
                    CircularProgressIndicator(color = neonCyan)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("İçe aktarılıyor...", color = Color.White)
                } else {
                    Text(
                        "Lütfen .xlsx formatında bir dosya seçin.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Format: Ad Soyad (A), Branş (B), Okul (C), Bitiş Tarihi (D)",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Excel Preview Image
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.teachercontractnotifier.R.drawable.excel_sample),
                        contentDescription = "Excel Format Örneği",
                        contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = { launcher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = neonCyan,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Dosya Seç", fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    TextButton(onClick = { 
                        createDocumentLauncher.launch("Teachers_Template.xlsx")
                    }) {
                        Text("Şablonu İndir", color = neonCyan)
                    }
                }
            }
        }
    }
}
