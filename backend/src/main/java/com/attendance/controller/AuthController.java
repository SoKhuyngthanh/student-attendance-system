package com.attendance.controller;

import com.attendance.dto.*;
import com.attendance.service.AdminService;
import com.attendance.service.AuthService;
import com.attendance.service.UrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AdminService adminService;

    public AuthController(AuthService authService, AdminService adminService) {
        this.authService = authService;
        this.adminService = adminService;
    }

    @GetMapping("/truong")
    public ApiResponse getTruongList() {
        return ApiResponse.ok("Danh sách trường", adminService.layDanhSachTruong());
    }

    @GetMapping("/client-info")
    public ApiResponse getClientInfo(HttpServletRequest req) {
        return ApiResponse.ok("Thông tin kết nối", Map.of(
                "clientIp", UrlUtil.clientIp(req) != null ? UrlUtil.clientIp(req) : "127.0.0.1",
                "baseUrl", UrlUtil.baseUrl(req)
        ));
    }

    @PostMapping("/login")
    public ApiResponse login(@RequestBody LoginRequest req) {
        return ApiResponse.ok("Đăng nhập thành công", authService.login(req));
    }

    @PostMapping("/register")
    public ApiResponse register(@RequestBody RegisterRequest req) {
        Map<String, Object> data = authService.registerGiangVien(req);
        return ApiResponse.ok("Đã tạo mã OTP xác thực email", data);
    }

    @PostMapping("/verify-otp")
    public ApiResponse verifyOTP(@RequestBody OTPVerifyRequest req) {
        return ApiResponse.ok(authService.verifyOTP(req));
    }

    @PostMapping("/change-password")
    public ApiResponse changePassword(@RequestBody ChangePasswordRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) auth.getPrincipal();
        authService.changePassword(userId, req);
        return ApiResponse.ok("Đổi mật khẩu thành công");
    }

    @PostMapping("/request-reset")
    public ApiResponse requestReset(@RequestBody Map<String, String> body) {
        Map<String, Object> data = authService.requestPasswordReset(
                body.get("email"), body.get("maTruong"), body.get("vaiTro"));
        return ApiResponse.ok("Đã tạo mã khôi phục mật khẩu", data);
    }

    @PostMapping("/reset-password")
    public ApiResponse resetPassword(@RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ApiResponse.ok("Khôi phục mật khẩu thành công");
    }

    @PostMapping("/activate-admin")
    public ApiResponse activateAdmin(@RequestBody Map<String, String> body) {
        Map<String, String> data = authService.activateAdmin(body.get("token"), body.get("newPassword"));
        return ApiResponse.ok("Kích hoạt tài khoản quản trị thành công", data);
    }
}
