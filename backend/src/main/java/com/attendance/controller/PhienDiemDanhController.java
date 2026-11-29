package com.attendance.controller;

import com.attendance.dto.*;
import com.attendance.entity.PhienDiemDanh;
import com.attendance.enums.TrangThaiPhien;
import com.attendance.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/phien")
public class PhienDiemDanhController {
    private final PhienDiemDanhService phienService;
    private final DiemDanhService diemDanhService;
    private final Map<String, Map<String, Object>> mobileCenterCoords = new ConcurrentHashMap<>();

    public PhienDiemDanhController(PhienDiemDanhService phienService, DiemDanhService diemDanhService) {
        this.phienService = phienService;
        this.diemDanhService = diemDanhService;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Map<String, Object>) auth.getDetails();
    }

    @PostMapping("/tao-token-tam-diem")
    public ApiResponse taoTokenTamDiem(HttpServletRequest httpReq) {
        String token = UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        String mobileUrl = UrlUtil.baseUrl(httpReq) + "/pages/lecturer-gps.html?token=" + token;
        String qrBase64 = QrCodeUtil.generateQrBase64(mobileUrl, 240, 240);
        return ApiResponse.ok("Token chốt tâm điểm", Map.of(
                "token", token,
                "mobileUrl", mobileUrl,
                "qrBase64", qrBase64
        ));
    }

    @PostMapping("/chot-tam-diem-mobile/{token}")
    public ApiResponse chotTamDiemMobile(@PathVariable String token, @RequestBody Map<String, Double> coords) {
        if (coords.get("lat") == null || coords.get("lng") == null) {
            return ApiResponse.error("Thiếu tọa độ GPS");
        }
        Map<String, Object> payload = new HashMap<>();
        payload.put("lat", coords.get("lat"));
        payload.put("lng", coords.get("lng"));
        payload.put("accuracy", coords.get("accuracy"));
        payload.put("timestamp", LocalDateTime.now().toString());
        mobileCenterCoords.put(token, payload);
        return ApiResponse.ok("Đã gửi tọa độ GPS điện thoại về màn hình Giảng viên", payload);
    }

    @GetMapping("/lay-tam-diem-mobile/{token}")
    public ApiResponse layTamDiemMobile(@PathVariable String token) {
        Map<String, Object> coords = mobileCenterCoords.get(token);
        return ApiResponse.ok("Trạng thái tọa độ", coords != null ? coords : Map.of());
    }

    @PostMapping("/mo/{lopId}")
    public ApiResponse moPhien(@PathVariable Long lopId, @RequestBody MoPhienRequest req, HttpServletRequest httpReq) {
        Long gvId = (Long) getAuth().get("userId");
        Map<String, Object> res = phienService.moPhien(lopId, gvId, req);
        @SuppressWarnings("unchecked")
        Map<String, String> codes = (Map<String, String>) res.get("codes");
        enrichQrCodes(codes, httpReq);
        return ApiResponse.ok("Mở phiên điểm danh thành công", res);
    }

    @PostMapping("/dong/{phienId}")
    public ApiResponse dongPhien(@PathVariable Long phienId) {
        return ApiResponse.ok("Đã đóng phiên và chuyển sang bước đối soát", phienService.dongPhien(phienId));
    }

    @PostMapping("/chot/{phienId}")
    public ApiResponse chotKetQua(@PathVariable Long phienId) {
        return ApiResponse.ok("Đã chốt kết quả buổi học", phienService.chotKetQua(phienId));
    }

    @GetMapping("/{phienId}")
    public ApiResponse chiTietPhien(@PathVariable Long phienId) {
        PhienDiemDanh p = phienService.layPhienById(phienId);
        long remainingSeconds = 0;
        if (p.getTrangThai() == TrangThaiPhien.DANG_MO) {
            LocalDateTime end = p.getThoiDiemMo().plusSeconds(p.getThoiGianDemNguoc());
            remainingSeconds = Math.max(0, Duration.between(LocalDateTime.now(), end).getSeconds());
        }
        Map<String, Object> data = new HashMap<>();
        data.put("phien", p);
        data.put("remainingSeconds", remainingSeconds);
        return ApiResponse.ok("Chi tiết phiên", data);
    }

    @GetMapping("/lop/{lopId}")
    public ApiResponse layPhienTheoLop(@PathVariable Long lopId) {
        return ApiResponse.ok("Danh sách phiên", phienService.layPhienTheoLop(lopId));
    }

    @GetMapping("/{phienId}/ma-moi")
    public ApiResponse maMoi(@PathVariable Long phienId, HttpServletRequest httpReq) {
        Map<String, String> codes = phienService.generateNewCodes(phienId);
        enrichQrCodes(codes, httpReq);
        return ApiResponse.ok("Mã mới", codes);
    }

    private void enrichQrCodes(Map<String, String> codes, HttpServletRequest httpReq) {
        String qrUrl = UrlUtil.baseUrl(httpReq) + "/pages/student.html?checkinQr=" + UrlUtil.enc(codes.get("qrCode"));
        codes.put("qrUrl", qrUrl);
        codes.put("qrBase64", QrCodeUtil.generateQrBase64(qrUrl, 320, 320));
    }

    @GetMapping("/{phienId}/danh-sach-xu-ly")
    public ApiResponse danhSachXuLy(@PathVariable Long phienId) {
        return ApiResponse.ok("Danh sách cần xử lý", phienService.layDanhSachCanXuLy(phienId));
    }

    @PostMapping("/diem-danh")
    public ApiResponse diemDanh(@RequestBody DiemDanhRequest req, HttpServletRequest httpReq) {
        Long svId = (Long) getAuth().get("userId");
        // Cho phép quét cả URL đầy đủ lẫn chuỗi mã QR thô
        if (req.getMaXacThuc() != null) {
            String raw = req.getMaXacThuc().trim();
            int idx = raw.indexOf("checkinQr=");
            if (idx >= 0) {
                raw = URLDecoder.decode(raw.substring(idx + 10).split("&")[0], StandardCharsets.UTF_8);
                req.setLoaiMa("QR_CODE");
            } else if (raw.contains("|")) {
                req.setLoaiMa("QR_CODE");
            }
            req.setMaXacThuc(raw);
        }
        if (req.getDiaChiIP() == null || req.getDiaChiIP().isBlank()) {
            req.setDiaChiIP(UrlUtil.clientIp(httpReq));
        }
        return ApiResponse.ok("Xử lý điểm danh", diemDanhService.diemDanh(svId, req));
    }

    @PostMapping("/duyet")
    public ApiResponse duyet(@RequestBody DuyetRequest req) {
        String nguoiDuyet = "GV#" + getAuth().get("userId");
        return ApiResponse.ok("Đã cập nhật kết quả duyệt",
                diemDanhService.duyetDiemDanh(req.getBanGhiId(), Boolean.TRUE.equals(req.getPheDuyet()), nguoiDuyet));
    }

    @PostMapping("/thu-cong/{phienId}/{sinhVienId}")
    public ApiResponse thuCong(@PathVariable Long phienId, @PathVariable Long sinhVienId) {
        String nguoiDuyet = "GV#" + getAuth().get("userId");
        return ApiResponse.ok("Đã điểm danh thủ công", diemDanhService.diemDanhThuCong(phienId, sinhVienId, nguoiDuyet));
    }

    @PostMapping("/chinh-sua")
    public ApiResponse chinhSua(@RequestBody ChinhSuaRequest req) {
        String nguoiSua = "GV#" + getAuth().get("userId");
        return ApiResponse.ok("Đã chỉnh sửa kết quả", diemDanhService.chinhSuaKetQua(req.getBanGhiId(), req.getTrangThaiMoi(), nguoiSua));
    }

    @GetMapping("/{phienId}/ket-qua")
    public ApiResponse ketQuaPhien(@PathVariable Long phienId) {
        return ApiResponse.ok("Kết quả phiên", diemDanhService.xemKetQuaPhien(phienId));
    }

    @GetMapping("/lich-su/{lopId}")
    public ApiResponse lichSuSinhVien(@PathVariable Long lopId) {
        Long svId = (Long) getAuth().get("userId");
        return ApiResponse.ok("Lịch sử điểm danh", diemDanhService.xemLichSuSinhVien(svId, lopId));
    }
}
