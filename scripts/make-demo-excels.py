from openpyxl import Workbook
from openpyxl.styles import Font, PatternFill, Alignment
import os

out = os.path.join('demo-files')
os.makedirs(out, exist_ok=True)

head_fill = PatternFill('solid', fgColor='1A73E8')
head_font = Font(color='FFFFFF', bold=True)

# 1. Danh sach sinh vien de Admin truong cap tai khoan hang loat
wb = Workbook()
ws = wb.active
ws.title = 'SinhVien'
ws.append(['MSSV', 'Họ tên', 'Email'])
rows = [
    ('102210001', 'Nguyễn Văn An', 'an.102210001@ued.udn.vn'),
    ('102210002', 'Trần Thị Bình', 'binh.102210002@ued.udn.vn'),
    ('102210003', 'Lê Hoàng Cường', 'cuong.102210003@ued.udn.vn'),
    ('102210004', 'Phạm Mỹ Duyên', 'duyen.102210004@ued.udn.vn'),
    ('102210005', 'Hoàng Văn Em', 'em.102210005@ued.udn.vn'),
    ('102210006', 'Đỗ Thị Phượng', 'phuong.102210006@ued.udn.vn'),
    ('102210007', 'Vũ Minh Giang', 'giang.102210007@ued.udn.vn'),
    ('102210008', 'Bùi Thanh Hà', 'ha.102210008@ued.udn.vn'),
]
for r in rows:
    ws.append(r)
for c in ws[1]:
    c.fill = head_fill
    c.font = head_font
    c.alignment = Alignment(horizontal='center')
widths = [14, 26, 34]
for i, w in enumerate(widths, start=1):
    ws.column_dimensions[chr(64 + i)].width = w
wb.save(os.path.join(out, '01-danh-sach-sinh-vien.xlsx'))

# 2. Danh sach MSSV de Giang vien tao lop hoc phan
wb2 = Workbook()
ws2 = wb2.active
ws2.title = 'MSSV'
ws2.append(['MSSV'])
for r in rows:
    ws2.append([r[0]])
for c in ws2[1]:
    c.fill = head_fill
    c.font = head_font
ws2.column_dimensions['A'].width = 14
wb2.save(os.path.join(out, '02-danh-sach-mssv-lop.xlsx'))

print('created:', os.listdir(out))
