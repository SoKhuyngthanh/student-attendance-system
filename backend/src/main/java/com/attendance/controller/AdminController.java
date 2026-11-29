package com.attendance.controller;

import com.attendance.dto.*;
import com.attendance.entity.DaiIPCongCong;
import com.attendance.entity.NguoiDung;
import com.attendance.enums.VaiTro;
import com.attendance.repository.NguoiDungRepository;
import com.attendance.service.AdminService;
import com.attendance.service.ExcelUtil;
import com.attendance.service.UrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.poi.ss.usermodel.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    private final NguoiDungRepository ndRepo;

    public AdminController(AdminService adminService, NguoiDungRepository ndRepo) {
        this.adminService = adminService;
        this.ndRepo = ndRepo;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getCurrentAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Map<String, Object>) auth.getDetails();
    }

    private void requireRole(String expected) {
        String role = (String) getCurrentAuth().get("role");
        if (!expected.equals(role)) throw new RuntimeException("Không có quyền thực hiện chức năng này");
    }

    private void requireSchoolAccess(String maTruong) {
        requireRole("QUAN_TRI_VIEN");
        String mySchool = (String) getCurrentAuth().get("maTruong");
        if (!maTruong.equals(mySchool)) throw new RuntimeException("Không có quyền truy cập dữ liệu trường khác");
    }

    @PostMapping("/khoi-tao-truong")
    public ApiResponse khoiTaoTruong(@RequestBody KhoiTaoTruongRequest req, HttpServletRequest httpReq) {
        requireRole("QUAN_TRI_HE_THONG");
        return ApiResponse.ok("Khởi tạo trường thành công", adminService.khoiTaoTruong(req, UrlUtil.baseUrl(httpReq)));
    }

    @PostMapping("/cap-lai-quan-tri/{maTruong}")
    public ApiResponse capLaiQuanTri(@PathVariable String maTruong, HttpServletRequest httpReq) {
        requireRole("QUAN_TRI_HE_THONG");
        return ApiResponse.ok("Cấp lại liên kết kích hoạt thành công",
                adminService.capLaiTaiKhoanQuanTri(maTruong, UrlUtil.baseUrl(httpReq)));
    }

    @GetMapping("/truong")
    public ApiResponse getTruongs(HttpServletRequest httpReq) {
        String role = (String) getCurrentAuth().get("role");
        if ("QUAN_TRI_HE_THONG".equals(role)) {
            return ApiResponse.ok("Danh sách trường", adminService.layDanhSachTruongChiTiet(UrlUtil.baseUrl(httpReq)));
        }
        return ApiResponse.ok("Danh sách trường", adminService.layDanhSachTruong());
    }

    @GetMapping("/thong-ke/{maTruong}")
    public ApiResponse getThongKe(@PathVariable String maTruong) {
        requireSchoolAccess(maTruong);
        return ApiResponse.ok("Thống kê trường", adminService.thongKeTruong(maTruong));
    }

    @GetMapping("/mau-excel-sv")
    public ResponseEntity<byte[]> downloadStudentTemplate() {
        byte[] bytes = ExcelUtil.buildSheet("DanhSachSinhVien",
                new String[]{"MSSV", "Họ và tên", "Email trường"},
                new String[][]{
                        {"3110102001", "Nguyễn Văn An", "an.nv@ued.udn.vn"},
                        {"3110102002", "Trần Thị Bình", "binh.tt@ued.udn.vn"},
                        {"3110102003", "Lê Hoàng Cường", "cuong.lh@ued.udn.vn"},
                        {"3110102004", "Phạm Minh Dung", "dung.pm@ued.udn.vn"}
                });
        return ExcelUtil.download(bytes, "Mau_Nap_Sinh_Vien.xlsx");
    }

    @GetMapping("/cau-hinh/{maTruong}")
    public ApiResponse getCauHinh(@PathVariable String maTruong) {
        return ApiResponse.ok("Cấu hình trường", adminService.layCauHinh(maTruong));
    }

    @PutMapping("/cau-hinh/{maTruong}")
    public ApiResponse updateCauHinh(@PathVariable String maTruong, @RequestBody CauHinhTruongDTO dto) {
        requireSchoolAccess(maTruong);
        adminService.capNhatCauHinh(maTruong, dto);
        return ApiResponse.ok("Cập nhật cấu hình thành công");
    }

    @GetMapping("/dai-ip/{maTruong}")
    public ApiResponse getDaiIP(@PathVariable String maTruong) {
        requireSchoolAccess(maTruong);
        return ApiResponse.ok("Danh sách dải IP", adminService.layDaiIP(maTruong));
    }

    @PostMapping("/dai-ip/{maTruong}")
    public ApiResponse addDaiIP(@PathVariable String maTruong, @RequestBody DaiIPCongCong dai) {
        requireSchoolAccess(maTruong);
        adminService.themDaiIP(maTruong, dai);
        return ApiResponse.ok("Thêm dải IP thành công");
    }

    @DeleteMapping("/dai-ip/{id}")
    public ApiResponse deleteDaiIP(@PathVariable Long id) {
        requireRole("QUAN_TRI_VIEN");
        adminService.xoaDaiIP(id);
        return ApiResponse.ok("Xóa dải IP thành công");
    }

    @PostMapping("/cap-tai-khoan-hang-loat/{maTruong}")
    public ApiResponse batchCreateStudents(@PathVariable String maTruong, @RequestParam("file") MultipartFile file) throws Exception {
        requireSchoolAccess(maTruong);
        Long adminId = (Long) getCurrentAuth().get("userId");
        List<Map<String, String>> list = new ArrayList<>();
        DataFormatter fmt = new DataFormatter();
        try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            int startRow = 0;
            Row first = sheet.getRow(0);
            if (first != null && fmt.formatCellValue(first.getCell(0)).toLowerCase().contains("mssv")) {
                startRow = 1;
            }
            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row r = sheet.getRow(i);
                if (r == null) continue;
                String mssv = fmt.formatCellValue(r.getCell(0)).trim();
                String hoTen = fmt.formatCellValue(r.getCell(1)).trim();
                String email = fmt.formatCellValue(r.getCell(2)).trim();
                if (!mssv.isEmpty() && !hoTen.isEmpty()) {
                    Map<String, String> rowMap = new HashMap<>();
                    rowMap.put("mssv", mssv);
                    rowMap.put("hoTen", hoTen);
                    rowMap.put("email", email);
                    list.add(rowMap);
                }
            }
        }
        if (list.isEmpty()) return ApiResponse.error("File không có dữ liệu sinh viên hợp lệ (cột: MSSV, Họ tên, Email)");
        return ApiResponse.ok("Cấp tài khoản hoàn tất", adminService.capTaiKhoanHangLoat(adminId, maTruong, list));
    }

    @PostMapping("/cap-tai-khoan-json/{maTruong}")
    public ApiResponse batchCreateStudentsJson(@PathVariable String maTruong, @RequestBody List<Map<String, String>> list) {
        requireSchoolAccess(maTruong);
        Long adminId = (Long) getCurrentAuth().get("userId");
        return ApiResponse.ok("Cấp tài khoản hoàn tất", adminService.capTaiKhoanHangLoat(adminId, maTruong, list));
    }

    @GetMapping("/tra-cuu/{maTruong}")
    public ApiResponse searchUsers(@PathVariable String maTruong, @RequestParam(required = false) String keyword) {
        requireSchoolAccess(maTruong);
        List<NguoiDung> users = adminService.traCuuNguoiDung(maTruong, keyword).stream()
                .filter(u -> u.getVaiTro() != VaiTro.QUAN_TRI_HE_THONG)
                .toList();
        return ApiResponse.ok("Kết quả tra cứu", users);
    }

    @PostMapping("/khoa-tai-khoan/{userId}")
    public ApiResponse lockUser(@PathVariable Long userId) {
        NguoiDung target = ndRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy"));
        if (target.getVaiTro() == VaiTro.QUAN_TRI_HE_THONG) throw new RuntimeException("Không được thao tác với QTHT");
        if (target.getVaiTro() == VaiTro.QUAN_TRI_VIEN) throw new RuntimeException("Không thể tự khóa tài khoản Quản trị viên");
        requireSchoolAccess(target.getMaTruong());
        adminService.khoaTaiKhoan(userId);
        return ApiResponse.ok("Đã khóa tài khoản");
    }

    @PostMapping("/mo-khoa-tai-khoan/{userId}")
    public ApiResponse unlockUser(@PathVariable Long userId) {
        NguoiDung target = ndRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy"));
        requireSchoolAccess(target.getMaTruong());
        adminService.moKhoaTaiKhoan(userId);
        return ApiResponse.ok("Đã mở khóa tài khoản");
    }

    @PostMapping("/cap-lai-mat-khau/{userId}")
    public ApiResponse resetUserPassword(@PathVariable Long userId) {
        NguoiDung target = ndRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy"));
        requireSchoolAccess(target.getMaTruong());
        String newPass = adminService.capLaiMatKhau(userId);
        return ApiResponse.ok("Đã cấp lại mật khẩu mới", Map.of("newPassword", newPass, "username", target.getTenDangNhap()));
    }
}
