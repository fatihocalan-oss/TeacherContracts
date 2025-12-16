package com.example.teachercontractnotifier.utils

import android.content.Context
import android.net.Uri
import com.example.teachercontractnotifier.data.TeacherContract
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Locale

class ExcelImportHelper(private val context: Context) {

    fun parseExcelFile(uri: Uri): List<TeacherContract> {
        val teachers = mutableListOf<TeacherContract>()
        var inputStream: InputStream? = null
        try {
            inputStream = context.contentResolver.openInputStream(uri)
            val workbook = WorkbookFactory.create(inputStream)
            val sheet = workbook.getSheetAt(0) // Assume data is in the first sheet

            val rowIterator = sheet.rowIterator()
            // Skip header if exists (simple check: assume first row is header if it contains string "Name" or similar, 
            // but for now let's assume user provides data starting from row 1 or we skip row 0)
            if (rowIterator.hasNext()) rowIterator.next() // Skip header row

            while (rowIterator.hasNext()) {
                val row = rowIterator.next()
                // Column 0: Name, Column 1: Branch, Column 2: School, Column 3: Date
                val nameCell = row.getCell(0)
                val branchCell = row.getCell(1)
                val schoolCell = row.getCell(2)
                val dateCell = row.getCell(3)

                if (nameCell != null && dateCell != null) {
                    val name = nameCell.toString()
                    val branch = branchCell?.toString() ?: ""
                    val school = schoolCell?.toString() ?: ""
                    
                    val date = try {
                         dateCell.dateCellValue?.time ?: 0L
                    } catch (e: Exception) {
                        // Try parsing string if not a date cell
                        parseDateString(dateCell.toString())
                    }

                    if (name.isNotBlank() && date > 0) {
                        teachers.add(TeacherContract(name = name, branch = branch, school = school, endDate = date))
                    }
                }
            }
            workbook.close()
        } catch (e: Exception) {
            e.printStackTrace()
            // In a real app, we should propagate error
        } finally {
            inputStream?.close()
        }
        return teachers
    }

    private fun parseDateString(dateString: String): Long {
        return try {
            val format = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            format.parse(dateString)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }
}
