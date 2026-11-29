package com.attendance.service;

import com.attendance.entity.CauHinhTruong;
import com.attendance.entity.PhienDiemDanh;
import com.attendance.enums.TrangThaiPhien;
import com.attendance.repository.CauHinhTruongRepository;
import com.attendance.repository.PhienDiemDanhRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SessionScheduler {
    private final PhienDiemDanhRepository phienRepo;
    private final CauHinhTruongRepository cauHinhRepo;
    private final PhienDiemDanhService phienService;

    public SessionScheduler(PhienDiemDanhRepository phienRepo, CauHinhTruongRepository cauHinhRepo,
                            PhienDiemDanhService phienService) {
        this.phienRepo = phienRepo;
        this.cauHinhRepo = cauHinhRepo;
        this.phienService = phienService;
    }

    @Scheduled(fixedDelay = 10000)
    public void checkExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();

        // 1. Tự động đóng phiên hết thời gian đếm ngược
        List<PhienDiemDanh> openSessions = phienRepo.findByTrangThai(TrangThaiPhien.DANG_MO);
        for (PhienDiemDanh p : openSessions) {
            if (p.getThoiDiemMo().plusSeconds(p.getThoiGianDemNguoc()).isBefore(now)) {
                try {
                    phienService.dongPhien(p.getId());
                } catch (Exception ignored) {}
            }
        }

        // 2. Tự động chốt kết quả phiên quá hạn đối soát
        List<PhienDiemDanh> reviewSessions = phienRepo.findByTrangThai(TrangThaiPhien.DANG_DOI_SOAT);
        for (PhienDiemDanh p : reviewSessions) {
            if (p.getThoiDiemDong() == null) continue;
            CauHinhTruong ch = cauHinhRepo.findByTruongMaTruong(p.getLopHocPhan().getMaTruong()).orElse(null);
            int thoiHanHours = ch != null ? ch.getThoiHanDoiSoat() : 24;
            if (p.getThoiDiemDong().plusHours(thoiHanHours).isBefore(now)) {
                try {
                    phienService.chotKetQua(p.getId());
                } catch (Exception ignored) {}
            }
        }
    }
}
