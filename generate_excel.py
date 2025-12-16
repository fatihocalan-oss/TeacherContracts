import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment
from datetime import datetime

# Create workbook
wb = openpyxl.Workbook()
ws = wb.active
ws.title = "Öğretmenler"

# Header style
header_fill = PatternFill(start_color="D3D3D3", end_color="D3D3D3", fill_type="solid")
header_font = Font(bold=True, size=12)
header_alignment = Alignment(horizontal="center")

# Headers
headers = ["Ad Soyad", "Branş", "Okul", "Sözleşme Bitiş Tarihi"]
for col, header in enumerate(headers, 1):
    cell = ws.cell(row=1, column=col, value=header)
    cell.fill = header_fill
    cell.font = header_font
    cell.alignment = header_alignment

# Sample data
teachers = [
    # Anasınıfı
    ["Ayşe Yılmaz", "Okul Öncesi", "Anasınıfı", "15.06.2025"],
    ["Fatma Demir", "Okul Öncesi", "Anasınıfı", "01.09.2025"],
    ["Zeynep Kaya", "Okul Öncesi", "Anasınıfı", "31.12.2025"],
    ["Elif Şahin", "Okul Öncesi", "Anasınıfı", "15.03.2026"],
    ["Merve Çelik", "Okul Öncesi", "Anasınıfı", "30.06.2026"],
    # İlkokul
    ["Mehmet Arslan", "Sınıf Öğretmeni", "İlkokul", "20.07.2025"],
    ["Ali Öztürk", "Sınıf Öğretmeni", "İlkokul", "10.10.2025"],
    ["Ahmet Yıldız", "Beden Eğitimi", "İlkokul", "15.01.2026"],
    ["Mustafa Aydın", "Müzik", "İlkokul", "01.04.2026"],
    ["Hasan Koç", "İngilizce", "İlkokul", "15.07.2026"],
    # Ortaokul
    ["Emre Yılmaz", "Matematik", "Ortaokul", "25.08.2025"],
    ["Can Özdemir", "Fen Bilgisi", "Ortaokul", "05.11.2025"],
    ["Burak Şen", "Türkçe", "Ortaokul", "20.02.2026"],
    ["Serkan Akar", "Sosyal Bilgiler", "Ortaokul", "10.05.2026"],
    ["Oğuz Tekin", "İngilizce", "Ortaokul", "30.08.2026"]
]

# Add data
for row_idx, teacher in enumerate(teachers, 2):
    ws.cell(row=row_idx, column=1, value=teacher[0])
    ws.cell(row=row_idx, column=2, value=teacher[1])
    ws.cell(row=row_idx, column=3, value=teacher[2])
    
    # Parse and format date
    date_str = teacher[3]
    try:
        date_obj = datetime.strptime(date_str, "%d.%m.%Y")
        cell = ws.cell(row=row_idx, column=4, value=date_obj)
        cell.number_format = 'DD.MM.YYYY'
    except:
        ws.cell(row=row_idx, column=4, value=date_str)

# Auto-adjust column widths
for column in ws.columns:
    max_length = 0
    column_letter = column[0].column_letter
    for cell in column:
        try:
            if len(str(cell.value)) > max_length:
                max_length = len(str(cell.value))
        except:
            pass
    adjusted_width = (max_length + 2) * 1.2
    ws.column_dimensions[column_letter].width = adjusted_width

# Save file
output_path = r"C:\Users\Library\Projeler\TeacherContractNotifier\sample_teachers.xlsx"
wb.save(output_path)
print(f"Excel file created successfully at: {output_path}")
