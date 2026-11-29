package com.attendance.service;

import com.attendance.dto.*;
import com.attendance.entity.*;
import com.attendance.enums.*;
import com.attendance.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AdminService {
    private final TruongRepository truongRepo;
    private final CauHinhTruongRepository cauHinhRepo;
    private final DaiIPCongCongRepository daiIPRepo;
    private final NguoiDungRepository nguoiDungRepo;
    private final LanNapDanhSachRepository lanNapRepo;
    private final LienKetKichHoatRepository linkRepo;
    private final LopHocPhanRepository lopRepo;
    private final PasswordEncoder encoder;
    private final MailService mailService;

    public AdminService(TruongRepository truongRepo, CauHinhTruongRepository cauHinhRepo,
                        DaiIPCongCongRepository daiIPRepo, NguoiDungRepository nguoiDungRepo,
                        LanNapDanhSachRepository lanNapRepo, LienKetKichHoatRepository linkRepo,
                        LopHocPhanRepository lopRepo, PasswordEncoder encoder, MailService mailService) {
        this.truongRepo = truongRepo;
        this.cauHinhRepo = cauHinhRepo;
        this.daiIPRepo = daiIPRepo;
        this.nguoiDungRepo = nguoiDungRepo;
        this.lanNapRepo = lanNapRepo;
        this.linkRepo = linkRepo;
        this.lopRepo = lopRepo;
        this.encoder = encoder;
        this.mailService = mailService;
    }

    @Transactional
    public Map<String, Object> khoiTaoTruong(KhoiTaoTruongRequest req, String baseUrl) {
        String ma = req.getMaTruong() != null ? req.getMaTruong().trim().toUpperCase() : "";
        if (ma.isEmpty() || req.getTenTruong() == null || req.getTenTruong().isBlank()
                || req.getEmailKhoiPhuc() == null || req.getEmailKhoiPhuc().isBlank()) {
            throw new RuntimeException("Vui lòng nhập đầy đủ Mã trường, Tên trường và Email khôi phục");
        }
        if (truongRepo.existsById(ma)) throw new RuntimeException("Mã trường " + ma + " đã tồn tại trong hệ thống");

        Truong truong = new Truong();
        truong.setMaTruong(ma);
        truong.setTenTruong(req.getTenTruong().trim());
        truongRepo.save(truong);

        CauHinhTruong cauHinh = new CauHinhTruong();
        cauHinh.setTruong(truong);
        cauHinhRepo.save(cauHinh);

        NguoiDung admin = new NguoiDung();
        admin.setTenDangNhap("admin");
        admin.setMatKhau(encoder.encode(UUID.randomUUID().toString()));
        admin.setHoTen("Quản trị viên " + truong.getTenTruong());
        admin.setEmail(req.getEmailKhoiPhuc().trim());
        admin.setEmailKhoiPhuc(req.getEmailKhoiPhuc().trim());
        admin.setVaiTro(VaiTro.QUAN_TRI_VIEN);
        admin.setMaTruong(ma);
        admin.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.CHUA_KICH_HOAT);
        nguoiDungRepo.save(admin);

        String token = UUID.randomUUID().toString();
        LienKetKichHoat link = new LienKetKichHoat();
        link.setGiaTriToken(token);
        link.setTruong(truong);
        link.setThoiDiemTao(LocalDateTime.now());
        link.setThoiDiemHetHan(LocalDateTime.now().plusHours(24));
        linkRepo.save(link);

        String fullLink = baseUrl + "/pages/activate.html?token=" + token;
        boolean sent = mailService.send(admin.getEmailKhoiPhuc(), "[AttendPro] Liên kết kích hoạt Quản trị trường " + ma,
                "Liên kết kích hoạt dùng một lần (24 giờ): " + fullLink);

        Map<String, Object> result = new HashMap<>();
        result.put("maTruong", ma);
        result.put("activationToken", token);
        result.put("activationLink", fullLink);
        result.put("mailSent", sent);
        return result;
    }

    @Transactional
    public Map<String, Object> capLaiTaiKhoanQuanTri(String maTruong, String baseUrl) {
        Truong truong = truongRepo.findById(maTruong).orElseThrow(() -> new RuntimeException("Không tìm thấy trường"));
        NguoiDung admin = nguoiDungRepo.findByTenDangNhapAndMaTruong("admin", maTruong)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản quản trị"));
        admin.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.CHUA_KICH_HOAT);
        nguoiDungRepo.save(admin);

        for (LienKetKichHoat old : linkRepo.findByTruongMaTruongAndDaSuDungFalse(maTruong)) {
            old.setDaSuDung(true);
            linkRepo.save(old);
        }

        String token = UUID.randomUUID().toString();
        LienKetKichHoat link = new LienKetKichHoat();
        link.setGiaTriToken(token);
        link.setTruong(truong);
        link.setThoiDiemTao(LocalDateTime.now());
        link.setThoiDiemHetHan(LocalDateTime.now().plusHours(24));
        linkRepo.save(link);

        String fullLink = baseUrl + "/pages/activate.html?token=" + token;
        boolean sent = mailService.send(admin.getEmailKhoiPhuc(), "[AttendPro] Cấp lại tài khoản Quản trị trường " + maTruong,
                "Liên kết kích hoạt mới (hiệu lực 24 giờ): " + fullLink);

        Map<String, Object> result = new HashMap<>();
        result.put("maTruong", maTruong);
        result.put("emailKhoiPhuc", admin.getEmailKhoiPhuc());
        result.put("activationToken", token);
        result.put("activationLink", fullLink);
        result.put("mailSent", sent);
        return result;
    }

    public List<Map<String, Object>> layDanhSachTruongChiTiet(String baseUrl) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Truong t : truongRepo.findAll()) {
            Map<String, Object> item = new HashMap<>();
            item.put("maTruong", t.getMaTruong());
            item.put("tenTruong", t.getTenTruong());
            item.put("createdAt", t.getCreatedAt());
            nguoiDungRepo.findByTenDangNhapAndMaTruong("admin", t.getMaTruong()).ifPresent(admin -> {
                item.put("emailKhoiPhuc", admin.getEmailKhoiPhuc());
                item.put("trangThaiAdmin", admin.getTrangThaiTaiKhoan().name());
            });
            linkRepo.findByTruongMaTruongAndDaSuDungFalse(t.getMaTruong()).stream()
                    .filter(l -> l.getThoiDiemHetHan().isAfter(LocalDateTime.now()))
                    .findFirst()
                    .ifPresent(l -> {
                        item.put("pendingToken", l.getGiaTriToken());
                        item.put("pendingLink", baseUrl + "/pages/activate.html?token=" + l.getGiaTriToken());
                    });
            list.add(item);
        }
        return list;
    }

    public Map<String, Object> thongKeTruong(String maTruong) {
        Map<String, Object> res = new HashMap<>();
        Truong t = truongRepo.findById(maTruong).orElse(null);
        res.put("tenTruong", t != null ? t.getTenTruong() : maTruong);
        res.put("tongSinhVien", nguoiDungRepo.countByVaiTroAndMaTruong(VaiTro.SINH_VIEN, maTruong));
        res.put("svMatKhauMacDinh", nguoiDungRepo.countByVaiTroAndMaTruongAndCoDungMatKhauMacDinhTrue(VaiTro.SINH_VIEN, maTruong));
        res.put("tongLopHocPhan", lopRepo.countByMaTruong(maTruong));
        res.put("soDaiIP", daiIPRepo.findByTruongMaTruong(maTruong).size());
        res.put("lichSuNap", lanNapRepo.findByMaTruongOrderByThoiDiemNapDesc(maTruong));
        return res;
    }

    @Transactional
    public void capNhatCauHinh(String maTruong, CauHinhTruongDTO dto) {
        CauHinhTruong ch = cauHinhRepo.findByTruongMaTruong(maTruong)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cấu hình"));
        if (dto.getBanKinhHopLeMacDinh() != null) ch.setBanKinhHopLeMacDinh(dto.getBanKinhHopLeMacDinh());
        if (dto.getBienBanKinhChoPhep() != null) ch.setBienBanKinhChoPhep(dto.getBienBanKinhChoPhep());
        if (dto.getNguongSaiSoDinhViMacDinh() != null) ch.setNguongSaiSoDinhViMacDinh(dto.getNguongSaiSoDinhViMacDinh());
        if (dto.getBienNguongSaiSoChoPhep() != null) ch.setBienNguongSaiSoChoPhep(dto.getBienNguongSaiSoChoPhep());
        if (dto.getNguongLechToiDa() != null) ch.setNguongLechToiDa(dto.getNguongLechToiDa());
        if (dto.getNguongPhanTan() != null) ch.setNguongPhanTan(dto.getNguongPhanTan());
        if (dto.getNguongSoBanGhiToiThieu() != null) ch.setNguongSoBanGhiToiThieu(dto.getNguongSoBanGhiToiThieu());
        if (dto.getThoiHanDoiSoat() != null) ch.setThoiHanDoiSoat(dto.getThoiHanDoiSoat());
        if (dto.getThoiLuongPhienMacDinh() != null) ch.setThoiLuongPhienMacDinh(dto.getThoiLuongPhienMacDinh());
        if (dto.getChuKyLamMoiMa() != null) ch.setChuKyLamMoiMa(dto.getChuKyLamMoiMa());
        cauHinhRepo.save(ch);
    }

    public CauHinhTruong layCauHinh(String maTruong) {
        return cauHinhRepo.findByTruongMaTruong(maTruong)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cấu hình"));
    }

    @Transactional
    public void themDaiIP(String maTruong, DaiIPCongCong dai) {
        if (!IpUtil.isValid(dai.getDiaChiIPBatDau()) || !IpUtil.isValid(dai.getDiaChiIPKetThuc())) {
            throw new RuntimeException("Địa chỉ IPv4 không hợp lệ (ví dụ: 113.160.0.1)");
        }
        if (IpUtil.toLong(dai.getDiaChiIPBatDau()) > IpUtil.toLong(dai.getDiaChiIPKetThuc())) {
            throw new RuntimeException("IP bắt đầu phải nhỏ hơn hoặc bằng IP kết thúc");
        }
        Truong truong = truongRepo.findById(maTruong).orElseThrow(() -> new RuntimeException("Không tìm thấy trường"));
        dai.setDiaChiIPBatDau(dai.getDiaChiIPBatDau().trim());
        dai.setDiaChiIPKetThuc(dai.getDiaChiIPKetThuc().trim());
        dai.setTruong(truong);
        daiIPRepo.save(dai);
    }

    public void xoaDaiIP(Long id) { daiIPRepo.deleteById(id); }
    public List<DaiIPCongCong> layDaiIP(String maTruong) { return daiIPRepo.findByTruongMaTruong(maTruong); }

    @Transactional
    public Map<String, Object> capTaiKhoanHangLoat(Long adminId, String maTruong, List<Map<String, String>> danhSach) {
        NguoiDung admin = nguoiDungRepo.findById(adminId).orElseThrow(() -> new RuntimeException("Không tìm thấy admin"));
        LanNapDanhSach lanNap = new LanNapDanhSach();
        lanNap.setQuanTriVien(admin);
        lanNap.setMaTruong(maTruong);
        lanNap.setThoiDiemNap(LocalDateTime.now());
        lanNapRepo.save(lanNap);

        int success = 0;
        int skip = 0;
        for (Map<String, String> dong : danhSach) {
            String mssv = dong.get("mssv") != null ? dong.get("mssv").trim() : "";
            String hoTen = dong.get("hoTen") != null ? dong.get("hoTen").trim() : "";
            String emailTruong = dong.get("email") != null ? dong.get("email").trim() : "";
            if (mssv.isEmpty() || hoTen.isEmpty()) continue;

            DongDinhDanh dd = new DongDinhDanh();
            dd.setMaSoSinhVien(mssv);
            dd.setHoTen(hoTen);
            dd.setEmailTruong(emailTruong);
            dd.setLanNap(lanNap);
            lanNap.getDongDinhDanhs().add(dd);

            if (!nguoiDungRepo.existsByMaSoSinhVienAndMaTruong(mssv, maTruong)) {
                NguoiDung sv = new NguoiDung();
                sv.setTenDangNhap(mssv);
                sv.setMaSoSinhVien(mssv);
                sv.setMatKhau(encoder.encode("123456"));
                sv.setHoTen(hoTen);
                sv.setEmail(emailTruong.isEmpty() ? null : emailTruong);
                sv.setVaiTro(VaiTro.SINH_VIEN);
                sv.setMaTruong(maTruong);
                sv.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.DANG_HOAT_DONG);
                sv.setCoDungMatKhauMacDinh(true);
                nguoiDungRepo.save(sv);
                success++;
            } else {
                skip++;
            }
        }
        lanNap.setSoDongThanhCong(success);
        lanNapRepo.save(lanNap);
        Map<String, Object> result = new HashMap<>();
        result.put("thanhCong", success);
        result.put("boQua", skip);
        result.put("tongCong", danhSach.size());
        return result;
    }

    public List<NguoiDung> traCuuNguoiDung(String maTruong, String keyword) {
        if (keyword == null || keyword.isBlank()) return nguoiDungRepo.findByMaTruong(maTruong);
        return nguoiDungRepo.searchByKeyword(maTruong, keyword.trim());
    }

    @Transactional
    public void khoaTaiKhoan(Long userId) {
        NguoiDung u = nguoiDungRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        u.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.BI_KHOA);
        nguoiDungRepo.save(u);
    }

    @Transactional
    public void moKhoaTaiKhoan(Long userId) {
        NguoiDung u = nguoiDungRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        u.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.DANG_HOAT_DONG);
        nguoiDungRepo.save(u);
    }

    @Transactional
    public String capLaiMatKhau(Long userId) {
        NguoiDung u = nguoiDungRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        String newPass = String.format("%08d", new Random().nextInt(100000000));
        u.setMatKhau(encoder.encode(newPass));
        if (u.getVaiTro() == VaiTro.SINH_VIEN) u.setCoDungMatKhauMacDinh(true);
        nguoiDungRepo.save(u);
        return newPass;
    }

    public List<Truong> layDanhSachTruong() { return truongRepo.findAll(); }
}
