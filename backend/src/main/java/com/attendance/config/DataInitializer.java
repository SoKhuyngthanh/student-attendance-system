package com.attendance.config;

import com.attendance.entity.CauHinhTruong;
import com.attendance.entity.LienKetKichHoat;
import com.attendance.entity.NguoiDung;
import com.attendance.entity.Truong;
import com.attendance.enums.TrangThaiTaiKhoan;
import com.attendance.enums.VaiTro;
import com.attendance.repository.CauHinhTruongRepository;
import com.attendance.repository.LienKetKichHoatRepository;
import com.attendance.repository.NguoiDungRepository;
import com.attendance.repository.TruongRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {
    private final NguoiDungRepository ndRepo;
    private final TruongRepository truongRepo;
    private final CauHinhTruongRepository cauHinhRepo;
    private final LienKetKichHoatRepository linkRepo;
    private final PasswordEncoder encoder;

    public DataInitializer(NguoiDungRepository ndRepo, TruongRepository truongRepo,
                           CauHinhTruongRepository cauHinhRepo, LienKetKichHoatRepository linkRepo,
                           PasswordEncoder encoder) {
        this.ndRepo = ndRepo;
        this.truongRepo = truongRepo;
        this.cauHinhRepo = cauHinhRepo;
        this.linkRepo = linkRepo;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        ndRepo.findByTenDangNhapAndMaTruong("sysadmin", null)
                .filter(u -> u.getVaiTro() == VaiTro.QUAN_TRI_HE_THONG)
                .ifPresentOrElse(u -> {
                    if ("$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy".equals(u.getMatKhau())) {
                        u.setMatKhau(encoder.encode("admin123"));
                        ndRepo.save(u);
                    }
                }, () -> {
                    NguoiDung sysadmin = new NguoiDung();
                    sysadmin.setTenDangNhap("sysadmin");
                    sysadmin.setMatKhau(encoder.encode("admin123"));
                    sysadmin.setHoTen("Quản trị hệ thống");
                    sysadmin.setEmail("sysadmin@system.local");
                    sysadmin.setVaiTro(VaiTro.QUAN_TRI_HE_THONG);
                    sysadmin.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.DANG_HOAT_DONG);
                    ndRepo.save(sysadmin);
                });

        seedSchoolIfMissing("UED", "Trường Đại học Sư phạm - Đại học Đà Nẵng", "admin@ued.udn.vn", "activate-ued", true);
        seedSchoolIfMissing("DTU", "Trường Đại học Duy Tân", "admin@dtu.edu.vn", "activate-dtu", false);
        seedSchoolIfMissing("NEU", "Trường Đại học Kinh tế", "admin@neu.edu.vn", "activate-neu", false);

        // Đảm bảo tài khoản Admin UED luôn sẵn sàng demo nếu đang ở trạng thái chưa kích hoạt
        ndRepo.findByTenDangNhapAndMaTruong("admin", "UED").ifPresent(u -> {
            if (u.getTrangThaiTaiKhoan() == TrangThaiTaiKhoan.CHUA_KICH_HOAT) {
                u.setMatKhau(encoder.encode("admin123"));
                u.setTrangThaiTaiKhoan(TrangThaiTaiKhoan.DANG_HOAT_DONG);
                ndRepo.save(u);
            }
        });
    }

    private void seedSchoolIfMissing(String maTruong, String tenTruong, String emailKhoiPhuc, String token, boolean preActivateDemo) {
        if (truongRepo.existsById(maTruong)) return;

        Truong truong = new Truong();
        truong.setMaTruong(maTruong);
        truong.setTenTruong(tenTruong);
        truongRepo.save(truong);

        CauHinhTruong ch = new CauHinhTruong();
        ch.setTruong(truong);
        cauHinhRepo.save(ch);

        NguoiDung admin = new NguoiDung();
        admin.setTenDangNhap("admin");
        admin.setMatKhau(encoder.encode(preActivateDemo ? "admin123" : UUID.randomUUID().toString()));
        admin.setHoTen("Quản trị viên " + maTruong);
        admin.setEmail(emailKhoiPhuc);
        admin.setEmailKhoiPhuc(emailKhoiPhuc);
        admin.setVaiTro(VaiTro.QUAN_TRI_VIEN);
        admin.setMaTruong(maTruong);
        admin.setTrangThaiTaiKhoan(preActivateDemo ? TrangThaiTaiKhoan.DANG_HOAT_DONG : TrangThaiTaiKhoan.CHUA_KICH_HOAT);
        ndRepo.save(admin);

        LienKetKichHoat link = new LienKetKichHoat();
        link.setTruong(truong);
        link.setGiaTriToken(token);
        link.setThoiDiemTao(LocalDateTime.now());
        link.setThoiDiemHetHan(LocalDateTime.now().plusHours(24));
        link.setDaSuDung(preActivateDemo);
        linkRepo.save(link);
    }
}
