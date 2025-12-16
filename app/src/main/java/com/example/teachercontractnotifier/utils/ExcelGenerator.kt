package com.example.teachercontractnotifier.utils

import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExcelGenerator {
    
    fun generateSampleTeachersExcel(outputStream: java.io.OutputStream) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Öğretmenler")
        
        // Create header style
        val headerStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            val font = workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 12
            }
            setFont(font)
        }
        
        // Create date style
        val dateStyle = workbook.createCellStyle().apply {
            dataFormat = workbook.createDataFormat().getFormat("dd.mm.yyyy")
        }
        
        // Create header row
        val headerRow = sheet.createRow(0)
        val headers = listOf("Ad Soyad", "Branş", "Okul", "Sözleşme Bitiş Tarihi")
        headers.forEachIndexed { index, header ->
            headerRow.createCell(index).apply {
                setCellValue(header)
                cellStyle = headerStyle
            }
        }
        
        // Sample data
        val teachers = listOf(
            // Anasınıfı
            listOf("Ayşe Yılmaz", "Okul Öncesi", "Anasınıfı", "15.06.2025"),
            listOf("Fatma Demir", "Okul Öncesi", "Anasınıfı", "01.09.2025"),
            listOf("Zeynep Kaya", "Okul Öncesi", "Anasınıfı", "31.12.2025"),
            listOf("Elif Şahin", "Okul Öncesi", "Anasınıfı", "15.03.2026"),
            listOf("Merve Çelik", "Okul Öncesi", "Anasınıfı", "30.06.2026"),
            // İlkokul
            listOf("Mehmet Arslan", "Sınıf Öğretmeni", "İlkokul", "20.07.2025"),
            listOf("Ali Öztürk", "Sınıf Öğretmeni", "İlkokul", "10.10.2025"),
            listOf("Ahmet Yıldız", "Beden Eğitimi", "İlkokul", "15.01.2026"),
            listOf("Mustafa Aydın", "Müzik", "İlkokul", "01.04.2026"),
            listOf("Hasan Koç", "İngilizce", "İlkokul", "15.07.2026"),
            // Ortaokul
            listOf("Emre Yılmaz", "Matematik", "Ortaokul", "25.08.2025"),
            listOf("Can Özdemir", "Fen Bilgisi", "Ortaokul", "05.11.2025"),
            listOf("Burak Şen", "Türkçe", "Ortaokul", "20.02.2026"),
            listOf("Serkan Akar", "Sosyal Bilgiler", "Ortaokul", "10.05.2026"),
            listOf("Oğuz Tekin", "İngilizce", "Ortaokul", "30.08.2026")
        )
        
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR"))
        
        // Add data rows
        teachers.forEachIndexed { index, teacher ->
            val row = sheet.createRow(index + 1)
            
            // Name
            row.createCell(0).setCellValue(teacher[0])
            
            // Branch
            row.createCell(1).setCellValue(teacher[1])
            
            // School
            row.createCell(2).setCellValue(teacher[2])
            
            // End Date
            val dateCell = row.createCell(3)
            try {
                val date = dateFormat.parse(teacher[3])
                dateCell.setCellValue(date)
                dateCell.cellStyle = dateStyle
            } catch (e: Exception) {
                dateCell.setCellValue(teacher[3])
            }
        }
        
        // Auto-size columns
        for (i in 0 until headers.size) {
            sheet.autoSizeColumn(i)
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000)
        }
        
        // Write to file
        // Write to stream
        try {
            workbook.write(outputStream)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try {
                outputStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
             workbook.close()
        }
        
    }
}
