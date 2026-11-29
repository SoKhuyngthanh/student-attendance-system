package com.attendance.service;

import com.attendance.dto.*;
import com.attendance.entity.*;
import com.attendance.enums.*;
import com.attendance.repository.*;
import com.attendance.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AuthService {
    private final NguoiDungRepository nguoiDungRepo;
    private final MaOTPRepository otpRepo;
    private final LienKetKichHoatRepository linkRepo;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;
    private final MailService mailService;

    public AuthService(NguoiDungRepository nguoiDungRepo, MaOTPRepository otpRepo,
                       LienKetKichHoatRepository linkRepo, JwtUtil jwtUtil,
                       PasswordEncoder encoder, MailService mailService) {
        this.nguoiDungRepo = nguoiDungRepo;
        this.otpRepo = otpRepo;
        this.linkRepo = linkRepo;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
        this.mailService = mailService;
    }

    public LoginResponse login(LoginRequest req) {
        if (req.getVaiTro() == null || req.getTenDangNhap() == null || req.getMatKhau() == null) {
            throw new RuntimeException("Vui lòng nhập đầy đủ thông tin đăng nhập");
        }
        VaiTro vaiTro = VaiTro.valueOf(req.getVaiTro());
        String identifier = req.getTenDangNhap().trim();
        NguoiDung user = switch (vaiTro) {
            case QUAN_TRI_HE_THONG -> nguoiDungRepo.findByTenDangNhapAndMaTruong(identifier, null)
                    .filter(u -> u.getVaiTro() == VaiTro.QUAN_TRI_HE_THONG)
                    .orElseThrow(() -> new RuntimeException("Tài khoản Quản trị hệ thống không tồn tại"));
            case QUAN_TRI_VIEN -> nguoiDungRepo.findByTenDangNhapAndMaTruong(identifier, req.getMaTruong())
                    .filter(u -> u.getVaiTro() == VaiTro.QUAN_TRI_VIEN)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản Quản trị viên của trường đã chọn"));
            case GIANG_VIEN -> nguoiDungRepo.findByEmailAndVaiTro(identifier, VaiTro.GIANG_VIEN)
                    .orElseThrow(() -> new RuntimeException("Email Giảng viên chưa được đăng ký"));
            case SINH_VIEN -> nguoiDungRepo.findByMaSoSinhVienAndMaTruong(identifier, req.getMaTruong())
                    .orElseThrow(() -> new RuntimeException("MSSV không tồn tại trong trường đã chọn"));
        };

        if (user.getTrangThaiTaiKhoan() == TrangThaiTaiKhoan.CHUA_KICH_HOAT) {
            throw new RuntimeException("Tài khoản chưa được kích hoạt");
        }
        if (user.getTrangThaiTaiKhoan() == TrangThaiTaiKhoan.BI_KHOA) {
            throw new RuntimeException("Tài khoản hiện đang bị khóa. Vui lòng liên hệ Quản trị viên trường");
        }
        if (!encoder.matches(req.getMatKhau(), user.getMatKhau())) {
            throw new RuntimeException("Mật khẩu không chính xác");
        }

        String subjectName = user.getTenDangNhap() != null ? user.getTenDangNhap() : user.getEmail();
        String token = jwtUtil.generateToken(user.getId(), subjectName, user.getVaiTro().name(), user.getMaTruong());
        return new LoginResponse(token, user.getVaiTro().name(), user.getHoTen(), user.getMaTruong(), user.getId(),
                user.getMaSoSinhVien(), user.getEmail(), user.getCoDungMatKhauMacDinh());
    }

    @Transactional
    public Map<String, Object> registerGiangVien(RegisterRequest req) {
        String email = req.getEmail() != null ? req.getEmail().trim().toLowerCase() : "";
        if (email.isEmpty() || req.getHoTen() == null || req.getHoTen().isBlank() || req.getMatKhau() == null || req.getMatKhau().length() < 6) {
            throw new RuntimeException("Vui lòng điền đầy đủ họ tên, email và mật khẩu từ 6 ký tự");
        }
        Optional<NguoiDung> existing = nguoiDungRepo.findByEmailAndVaiTro(email, VaiTro.GIANG_VIEN);
        NguoiDung gv;
        if (existing.isPresent()) {
            if (existing.get().getTrangThaiTaiKhoan() != TrangThaiTaiKhoan.CHUA_KICH_HOAT) {
                throw new RuntimeException("Email này đã được đăng ký tài khoản Giảng viên");
            }
            gv = existing.get();
            gv.setHoTen(req.getHoTen().trim());
            gv.setMatKhau(encoder.encode(req.getMatKhau()));
            gv.setGioiTinh(req.getGioiTinh());
        } else {
            gv = new NguoiDung();
            gv.setEmail(email);
            gv.setTenDangNhap(email);
            gv.setMatKhau(encoder.encode(req.getMatKhau()));
            gv.setHoTen(req.getHoTen().trim());
            gv.setGioiTinh(req.getGioiTinh());
            gv.setVaiTro(VaiTro.GIANG_VIEN);
            gv.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.CHUA_KICH_HOAT);
        }
        if (req.getNgaySinh() != null && !req.getNgaySinh().isBlank()) {
            gv.setNgaySinh(LocalDate.parse(req.getNgaySinh()));
        }
        nguoiDungRepo.save(gv);

        String otpValue = String.format("%06d", new Random().nextInt(1000000));
        MaOTP otp = new MaOTP();
        otp.setGiaTri(otpValue);
        otp.setMucDich(MucDichOTP.DANG_KY);
        otp.setThoiDiemTao(LocalDateTime.now());
        otp.setThoiDiemHetHan(LocalDateTime.now().plusMinutes(10));
        otp.setNguoiDung(gv);
        otpRepo.save(otp);

        boolean sent = mailService.send(email, "[AttendPro] Mã OTP kích hoạt tài khoản Giảng viên",
                "Xin chào " + gv.getHoTen() + ",\n\nMã OTP kích hoạt tài khoản của bạn là: " + otpValue + "\nMã có hiệu lực trong 10 phút.");

        Map<String, Object> res = new HashMap<>();
        res.put("email", email);
        res.put("mailSent", sent);
        if (!sent) res.put("demoOtp", otpValue);
        return res;
    }

    @Transactional
    public String verifyOTP(OTPVerifyRequest req) {
        String email = req.getEmail() != null ? req.getEmail().trim().toLowerCase() : "";
        NguoiDung user = nguoiDungRepo.findByEmailAndVaiTro(email, VaiTro.GIANG_VIEN)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản chờ kích hoạt"));
        List<MaOTP> otps = otpRepo.findByNguoiDungIdAndMucDichAndDaSuDungFalseOrderByThoiDiemTaoDesc(user.getId(), MucDichOTP.DANG_KY);
        if (otps.isEmpty()) throw new RuntimeException("Không tìm thấy mã OTP hợp lệ");
        MaOTP otp = otps.get(0);
        if (!otp.getGiaTri().equals(req.getOtp() != null ? req.getOtp().trim() : "")) {
            throw new RuntimeException("Mã OTP không chính xác");
        }
        if (otp.getThoiDiemHetHan().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã OTP đã hết hạn, vui lòng đăng ký lại để nhận mã mới");
        }
        otp.setDaSuDung(true);
        otpRepo.save(otp);
        user.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.DANG_HOAT_DONG);
        nguoiDungRepo.save(user);
        return "Tài khoản Giảng viên đã được kích hoạt thành công";
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        if (req.getMatKhauMoi() == null || req.getMatKhauMoi().length() < 6) {
            throw new RuntimeException("Mật khẩu mới phải từ 6 ký tự trở lên");
        }
        NguoiDung user = nguoiDungRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        if (!encoder.matches(req.getMatKhauCu(), user.getMatKhau())) {
            throw new RuntimeException("Mật khẩu hiện tại không chính xác");
        }
        user.setMatKhau(encoder.encode(req.getMatKhauMoi()));
        if (user.getVaiTro() == VaiTro.SINH_VIEN) user.setCoDungMatKhauMacDinh(false);
        nguoiDungRepo.save(user);
    }

    @Transactional
    public Map<String, Object> requestPasswordReset(String identifier, String maTruong, String vaiTroStr) {
        NguoiDung user = resolveResetTarget(identifier, maTruong, vaiTroStr);
        String otpValue = String.format("%06d", new Random().nextInt(1000000));
        MaOTP otp = new MaOTP();
        otp.setGiaTri(otpValue);
        otp.setMucDich(MucDichOTP.KHOI_PHUC_MAT_KHAU);
        otp.setThoiDiemTao(LocalDateTime.now());
        otp.setThoiDiemHetHan(LocalDateTime.now().plusMinutes(10));
        otp.setNguoiDung(user);
        otpRepo.save(otp);

        String targetMail = user.getVaiTro() == VaiTro.QUAN_TRI_VIEN && user.getEmailKhoiPhuc() != null
                ? user.getEmailKhoiPhuc() : user.getEmail();
        boolean sent = mailService.send(targetMail, "[AttendPro] Mã khôi phục mật khẩu",
                "Mã khôi phục mật khẩu của bạn là: " + otpValue + " (hiệu lực 10 phút).");

        Map<String, Object> res = new HashMap<>();
        res.put("mailSent", sent);
        res.put("targetEmail", targetMail);
        if (!sent) res.put("demoOtp", otpValue);
        return res;
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        if (req.getMatKhauMoi() == null || req.getMatKhauMoi().length() < 6) {
            throw new RuntimeException("Mật khẩu mới phải từ 6 ký tự trở lên");
        }
        NguoiDung user = resolveResetTarget(req.getEmail(), req.getMaTruong(), req.getVaiTro());
        List<MaOTP> otps = otpRepo.findByNguoiDungIdAndMucDichAndDaSuDungFalseOrderByThoiDiemTaoDesc(user.getId(), MucDichOTP.KHOI_PHUC_MAT_KHAU);
        if (otps.isEmpty()) throw new RuntimeException("Không có mã khôi phục hợp lệ");
        MaOTP otp = otps.get(0);
        if (!otp.getGiaTri().equals(req.getOtp() != null ? req.getOtp().trim() : "")) {
            throw new RuntimeException("Mã khôi phục không chính xác");
        }
        if (otp.getThoiDiemHetHan().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã khôi phục đã hết hạn");
        }
        otp.setDaSuDung(true);
        otpRepo.save(otp);
        user.setMatKhau(encoder.encode(req.getMatKhauMoi()));
        if (user.getVaiTro() == VaiTro.SINH_VIEN) user.setCoDungMatKhauMacDinh(false);
        nguoiDungRepo.save(user);
    }

    private NguoiDung resolveResetTarget(String identifier, String maTruong, String vaiTroStr) {
        String id = identifier != null ? identifier.trim() : "";
        if ("GIANG_VIEN".equals(vaiTroStr) || (maTruong == null || maTruong.isBlank())) {
            return nguoiDungRepo.findByEmailAndVaiTro(id.toLowerCase(), VaiTro.GIANG_VIEN)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản Giảng viên với email này"));
        }
        if ("QUAN_TRI_VIEN".equals(vaiTroStr)) {
            return nguoiDungRepo.findByTenDangNhapAndMaTruong("admin", maTruong)
                    .filter(u -> id.equalsIgnoreCase("admin") || id.equalsIgnoreCase(u.getEmailKhoiPhuc()))
                    .orElseThrow(() -> new RuntimeException("Thông tin Quản trị viên hoặc email khôi phục không khớp"));
        }
        return nguoiDungRepo.findByMaSoSinhVienAndMaTruong(id, maTruong)
                .or(() -> nguoiDungRepo.findByTenDangNhapAndMaTruong(id, maTruong))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản trong trường đã chọn"));
    }

    @Transactional
    public Map<String, String> activateAdmin(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("Mật khẩu phải từ 6 ký tự trở lên");
        }
        LienKetKichHoat link = linkRepo.findByGiaTriToken(token != null ? token.trim() : "")
                .orElseThrow(() -> new RuntimeException("Liên kết kích hoạt không tồn tại"));
        if (Boolean.TRUE.equals(link.getDaSuDung())) {
            throw new RuntimeException("Liên kết kích hoạt này đã được sử dụng");
        }
        if (link.getThoiDiemHetHan().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Liên kết kích hoạt đã hết hạn. Vui lòng liên hệ Quản trị hệ thống để cấp lại");
        }
        String maTruong = link.getTruong().getMaTruong();
        NguoiDung admin = nguoiDungRepo.findByTenDangNhapAndMaTruong("admin", maTruong)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản quản trị của trường"));
        admin.setMatKhau(encoder.encode(newPassword));
        admin.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.DANG_HOAT_DONG);
        nguoiDungRepo.save(admin);
        link.setDaSuDung(true);
        linkRepo.save(link);
        return Map.of("maTruong", maTruong, "tenDangNhap", "admin");
    }
}
