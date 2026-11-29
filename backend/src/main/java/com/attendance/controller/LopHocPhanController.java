package com.attendance.controller;

import com.attendance.dto.ApiResponse;
import com.attendance.dto.TaoLopRequest;
import com.attendance.entity.LopHocPhan;
import com.attendance.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.poi.ss.usermodel.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/lop")
public class LopHocPhanController {
    private final LopHocPhanService lopService;
    private final BaoCaoService baoCaoService;
    private final PhienDiemDanhService phienService;

    public LopHocPhanController(LopHocPhanService lopService, BaoCaoService baoCaoService,
                                PhienDiemDanhService phienService) {
        this.lopService = lopService;
        this.baoCaoService = baoCaoService;
        this.phienService = phienService;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Map<String, Object>) auth.getDetails();
    }

    @GetMapping("/mau-excel-whitelist")
    public ResponseEntity<byte[]> downloadWhitelistTemplate() {
        byte[] bytes = ExcelUtil.buildSheet("DanhSachLop",
                new String[]{"MSSV", "Họ tên (tham khảo)"},
                new String[][]{
                        {"3110102001", "Nguyễn Văn An"},
                        {"3110102002", "Trần Thị Bình"},
                        {"3110102003", "Lê Hoàng Cường"},
                        {"3110102004", "Phạm Minh Dung"}
                });
        return ExcelUtil.download(bytes, "Mau_Whitelist_Lop.xlsx");
    }

    @PostMapping("/tao")
    public ApiResponse taoLop(@RequestParam String tenLop,
                              @RequestParam String maLop,
                              @RequestParam String maTruong,
                              @RequestParam String hocKy,
                              @RequestParam String nienKhoa,
                              @RequestParam(value = "file", required = false) MultipartFile file,
                              @RequestParam(value = "mssvText", required = false) String mssvText,
                              HttpServletRequest httpReq) {
        if (!"GIANG_VIEN".equals(getAuth().get("role"))) {
            return ApiResponse.error("Chỉ Giảng viên mới được tạo lớp học phần");
        }
        if (tenLop.isBlank() || maLop.isBlank() || maTruong.isBlank() || hocKy.isBlank() || nienKhoa.isBlank()) {
            return ApiResponse.error("Vui lòng nhập đầy đủ thông tin bắt buộc");
        }

        List<String> mssvList = new ArrayList<>();
        if (file != null && !file.isEmpty()) {
            DataFormatter fmt = new DataFormatter();
            try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
                Sheet sheet = wb.getSheetAt(0);
                int mssvCol = -1;
                int startRow = 0;
                Row header = sheet.getRow(0);
                if (header != null) {
                    for (int c = 0; c < header.getLastCellNum(); c++) {
                        String val = fmt.formatCellValue(header.getCell(c)).trim().toLowerCase();
                        if (val.contains("mssv") || val.contains("mã số") || val.contains("ma_so") || val.contains("mã sv")) {
                            mssvCol = c;
                            startRow = 1;
                            break;
                        }
                    }
                }
                if (mssvCol == -1) mssvCol = 0;
                for (int r = startRow; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    String val = fmt.formatCellValue(row.getCell(mssvCol)).trim();
                    if (!val.isEmpty()) mssvList.add(val);
                }
            } catch (Exception ex) {
                return ApiResponse.error("Định dạng file Excel không hợp lệ hoặc không đọc được cột MSSV");
            }
        } else if (mssvText != null && !mssvText.isBlank()) {
            for (String s : mssvText.split("[,;\\s\\r\\n]+")) {
                if (!s.isBlank()) mssvList.add(s.trim());
            }
        } else {
            return ApiResponse.error("Vui lòng tải lên file Excel chứa danh sách MSSV");
        }

        if (mssvList.isEmpty()) {
            return ApiResponse.error("Không trích xuất được MSSV nào trong danh sách");
        }

        TaoLopRequest req = new TaoLopRequest();
        req.setTenLop(tenLop.trim());
        req.setMaLop(maLop.trim());
        req.setMaTruong(maTruong.trim());
        req.setHocKy(hocKy.trim());
        req.setNienKhoa(nienKhoa.trim());

        Long gvId = (Long) getAuth().get("userId");
        LopHocPhan lop = lopService.taoLopHocPhan(gvId, req, mssvList);
        String qrUrl = UrlUtil.baseUrl(httpReq) + "/pages/student.html?joinClass=" + UrlUtil.enc(lop.getMaQRTinh());
        Map<String, Object> data = new HashMap<>();
        data.put("lop", lop);
        data.put("qrUrl", qrUrl);
        data.put("qrBase64", QrCodeUtil.generateQrBase64(qrUrl, 260, 260));
        return ApiResponse.ok("Tạo lớp học phần thành công", data);
    }

    @GetMapping("/danh-sach")
    public ApiResponse danhSachLop() {
        Long gvId = (Long) getAuth().get("userId");
        List<Map<String, Object>> result = new ArrayList<>();
        for (LopHocPhan c : lopService.layDanhSachLop(gvId)) {
            Map<String, Object> item = new HashMap<>();
            item.put("lop", c);
            item.put("whitelistCount", lopService.layWhitelist(c.getId()).size());
            item.put("sessionCount", phienService.layPhienTheoLop(c.getId()).size());
            result.add(item);
        }
        return ApiResponse.ok("Danh sách lớp", result);
    }

    @GetMapping("/{lopId}")
    public ApiResponse chiTietLop(@PathVariable Long lopId, HttpServletRequest httpReq) {
        LopHocPhan lop = lopService.layLopById(lopId);
        String qrUrl = UrlUtil.baseUrl(httpReq) + "/pages/student.html?joinClass=" + UrlUtil.enc(lop.getMaQRTinh());
        Map<String, Object> data = new HashMap<>();
        data.put("lop", lop);
        data.put("qrUrl", qrUrl);
        data.put("qrBase64", QrCodeUtil.generateQrBase64(qrUrl, 260, 260));
        data.put("whitelistCount", lopService.layWhitelist(lopId).size());
        return ApiResponse.ok("Chi tiết lớp", data);
    }

    @GetMapping("/{lopId}/whitelist")
    public ApiResponse getWhitelist(@PathVariable Long lopId) {
        return ApiResponse.ok("Danh sách Whitelist", lopService.layWhitelist(lopId));
    }

    @PostMapping("/{lopId}/truy-cap")
    public ApiResponse truyCapLop(@PathVariable Long lopId) {
        Long svId = (Long) getAuth().get("userId");
        return ApiResponse.ok("Truy cập lớp thành công", lopService.truyCapLop(svId, lopId));
    }

    @PostMapping("/truy-cap-qr")
    public ApiResponse truyCapBangQR(@RequestBody Map<String, String> body) {
        Long svId = (Long) getAuth().get("userId");
        return ApiResponse.ok("Truy cập lớp thành công", lopService.truyCapBangMaQR(svId, body.get("maQRTinh")));
    }

    @GetMapping("/sinh-vien/ban-ghi-danh")
    public ApiResponse layBanGhiDanhSV() {
        Long svId = (Long) getAuth().get("userId");
        return ApiResponse.ok("Danh sách lớp đã tham gia", lopService.layBanGhiDanh(svId));
    }

    @GetMapping("/mau-bao-cao")
    public ApiResponse layMauBaoCao() {
        Long gvId = (Long) getAuth().get("userId");
        return ApiResponse.ok("Danh sách mẫu báo cáo", baoCaoService.layDanhSachMau(gvId));
    }

    @GetMapping("/{lopId}/lich-su-bao-cao")
    public ApiResponse layLichSuBaoCao(@PathVariable Long lopId) {
        return ApiResponse.ok("Lịch sử xuất báo cáo", baoCaoService.layLichSuXuat(lopId));
    }

    @PostMapping("/{lopId}/xuat-bao-cao")
    public ResponseEntity<byte[]> xuatBaoCao(@PathVariable Long lopId,
                                             @RequestParam(required = false) String tenMau,
                                             @RequestParam(defaultValue = "2") Integer dongBatDauDuLieu,
                                             @RequestParam(defaultValue = "A") String cotMSSV,
                                             @RequestParam(defaultValue = "C") String cotDiemDanhDauTien,
                                             @RequestParam(defaultValue = "X") String kyHieuCoMat,
                                             @RequestParam(value = "file", required = false) MultipartFile file) throws Exception {
        Long gvId = (Long) getAuth().get("userId");
        byte[] bytes = baoCaoService.xuatBaoCaoTheoMau(
                gvId, lopId, tenMau, dongBatDauDuLieu, cotMSSV, cotDiemDanhDauTien, kyHieuCoMat, file);
        return ExcelUtil.download(bytes, "BaoCaoDiemDanh_" + lopId + ".xlsx");
    }
}
