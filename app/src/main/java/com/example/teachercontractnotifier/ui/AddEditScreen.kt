package com.example.teachercontractnotifier.ui

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.teachercontractnotifier.data.TeacherContract
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    teacherId: Int?,
    onSave: (String, String, Long, String) -> Unit,
    onBack: () -> Unit,
    getTeacher: suspend (Int) -> TeacherContract?
) {
    var name by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var school by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var isLoading by remember { mutableStateOf(teacherId != null && teacherId != 0) }
    var showSchoolDropdown by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    
    val schoolOptions = listOf("Anasınıfı", "İlkokul", "Ortaokul")
    
    LaunchedEffect(teacherId) {
        if (teacherId != null && teacherId != 0) {
            val teacher = getTeacher(teacherId)
            if (teacher != null) {
                name = teacher.name
                branch = teacher.branch
                school = teacher.school
                endDate = teacher.endDate
            }
            isLoading = false
        }
    }

    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            calendar.set(year, month, dayOfMonth)
            endDate = calendar.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (teacherId == 0 || teacherId == null) "Öğretmen Ekle" else "Düzenle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ad Soyad") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Branş") },
                    modifier = Modifier.fillMaxWidth()
                )

                // School dropdown
                ExposedDropdownMenuBox(
                    expanded = showSchoolDropdown,
                    onExpandedChange = { showSchoolDropdown = !showSchoolDropdown }
                ) {
                    OutlinedTextField(
                        value = school,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Okul") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showSchoolDropdown) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = showSchoolDropdown,
                        onDismissRequest = { showSchoolDropdown = false }
                    ) {
                        schoolOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    school = option
                                    showSchoolDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(endDate)),
                    onValueChange = {},
                    label = { Text("Sözleşme Bitiş Tarihi") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { datePickerDialog.show() }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Tarih Seç")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() }
                )

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(name, branch, endDate, school)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kaydet")
                }
            }
        }
    }
}
