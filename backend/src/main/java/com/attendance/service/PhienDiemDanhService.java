package com.attendance.service;

import com.attendance.dto.MoPhienRequest;
import com.attendance.entity.*;
import com.attendance.enums.*;
import com.attendance.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PhienDiemDanhService {
    private final PhienDiemDanhRepository phienRepo;
    private final MaXacThucDongRepository maRepo;
    private final BanGhiDiemDanhRepository banGhiRepo;
    private final LopHocPhanRepository lopRepo;
    private final DongWhitelistRepository wlRepo;
    private final NguoiDungRepository ndRepo;
    private final CauHinhTruongRepository cauHinhRepo;

    public PhienDiemDanhService(PhienDiemDanhRepository phienRepo, MaXacThucDongRepository maRepo,
                                BanGhiDiemDanhRepository banGhiRepo, LopHocPhanRepository lopRepo,
                                DongWhitelistRepository wlRepo, NguoiDungRepository ndRepo,
                                CauHinhTruongRepository cauHinhRepo) {
        this.phienRepo = phienRepo;
        this.maRepo = maRepo;
        this.banGhiRepo = banGhiRepo;
        this.lopRepo = lopRepo;
        this.wlRepo = wlRepo;
        this.ndRepo = ndRepo;
        this.cauHinhRepo = cauHinhRepo;
    }

    @Transactional
    public Map<String, Object> moPhien(Long lopId, Long giangVienId, MoPhienRequest req) {
        LopHocPhan lop = lopRepo.findById(lopId).orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học phần"));
        if (!lop.getGiangVien().getId().equals(giangVienId)) {
            throw new RuntimeException("Bạn không có quyền mở phiên cho lớp này");
        }
        if (req.getTamDiemViDo() == null || req.getTamDiemKinhDo() == null) {
            throw new RuntimeException("Không xác định được tâm điểm, phiên không được mở");
        }

        CauHinhTruong ch = cauHinhRepo.findByTruongMaTruong(lop.getMaTruong())
                .orElseThrow(() -> new RuntimeException("Chưa có cấu hình cho trường"));

        double banKinh = req.getBanKinh() != null ? req.getBanKinh() : ch.getBanKinhHopLeMacDinh();
        if (Math.abs(banKinh - ch.getBanKinhHopLeMacDinh()) > ch.getBienBanKinhChoPhep()) {
            throw new RuntimeException("Bán kính điều chỉnh vượt quá biên cho phép của trường");
        }
        double nguongSaiSo = req.getNguongSaiSo() != null ? req.getNguongSaiSo() : ch.getNguongSaiSoDinhViMacDinh();
        if (Math.abs(nguongSaiSo - ch.getNguongSaiSoDinhViMacDinh()) > ch.getBienNguongSaiSoChoPhep()) {
            throw new RuntimeException("Ngưỡng sai số điều chỉnh vượt quá biên cho phép của trường");
        }

        int demNguoc = req.getThoiGianDemNguoc() != null ? req.getThoiGianDemNguoc() : ch.getThoiLuongPhienMacDinh() * 60;

        PhienDiemDanh phien = new PhienDiemDanh();
        phien.setMaPhien("PH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        phien.setLopHocPhan(lop);
        phien.setThoiGianDemNguoc(demNguoc);
        phien.setTamDiemViDo(req.getTamDiemViDo());
        phien.setTamDiemKinhDo(req.getTamDiemKinhDo());
        phien.setNguonTamDiem(NguonTamDiem.valueOf(req.getNguonTamDiem()));
        phien.setBanKinh(banKinh);
        phien.setNguongSaiSo(nguongSaiSo);
        phien.setTrangThai(TrangThaiPhien.DANG_MO);
        phien.setThoiDiemMo(LocalDateTime.now());
        phienRepo.save(phien);

        Map<String, String> codes = generateNewCodes(phien.getId());
        Map<String, Object> res = new HashMap<>();
        res.put("phien", phien);
        res.put("codes", codes);
        return res;
    }

    @Transactional
    public Map<String, String> generateNewCodes(Long phienId) {
        PhienDiemDanh phien = phienRepo.findById(phienId).orElseThrow(() -> new RuntimeException("Không tìm thấy phiên"));
        if (phien.getTrangThai() != TrangThaiPhien.DANG_MO) {
            throw new RuntimeException("Phiên không còn mở");
        }
        CauHinhTruong ch = cauHinhRepo.findByTruongMaTruong(phien.getLopHocPhan().getMaTruong()).orElse(null);
        int chuKy = ch != null ? ch.getChuKyLamMoiMa() : 15;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime exp = now.plusSeconds(chuKy + 5);

        String qrVal = phien.getMaPhien() + "|" + UUID.randomUUID().toString().substring(0, 12);
        MaXacThucDong qr = new MaXacThucDong();
        qr.setPhienDiemDanh(phien); qr.setGiaTri(qrVal); qr.setLoaiMa(LoaiMa.QR_CODE);
        qr.setThoiDiemTao(now); qr.setThoiDiemHetHan(exp);
        maRepo.save(qr);

        String pinVal = String.format("%06d", new Random().nextInt(1000000));
        MaXacThucDong pin = new MaXacThucDong();
        pin.setPhienDiemDanh(phien); pin.setGiaTri(pinVal); pin.setLoaiMa(LoaiMa.PIN);
        pin.setThoiDiemTao(now); pin.setThoiDiemHetHan(exp);
        maRepo.save(pin);

        Map<String, String> res = new HashMap<>();
        res.put("qrCode", qrVal);
        res.put("pin", pinVal);
        return res;
    }

    @Transactional
    public Map<String, Object> dongPhien(Long phienId) {
        PhienDiemDanh phien = phienRepo.findById(phienId).orElseThrow(() -> new RuntimeException("Không tìm thấy phiên"));
        if (phien.getTrangThai() == TrangThaiPhien.DANG_MO) {
            phien.setTrangThai(TrangThaiPhien.DANG_DOI_SOAT);
            phien.setThoiDiemDong(LocalDateTime.now());
            phienRepo.save(phien);
            phanTichTuongQuan(phien);
        }
        return layDanhSachCanXuLy(phienId);
    }

    @Transactional
    public void phanTichTuongQuan(PhienDiemDanh phien) {
        List<BanGhiDiemDanh> pending = banGhiRepo.findByPhienDiemDanhIdAndTrangThai(phien.getId(), TrangThaiBanGhi.CHO_DOI_CHIEU);
        if (pending.isEmpty()) return;

        CauHinhTruong ch = cauHinhRepo.findByTruongMaTruong(phien.getLopHocPhan().getMaTruong()).orElse(null);
        int minRecords = ch != null ? ch.getNguongSoBanGhiToiThieu() : 3;
        double nguongPhanTan = ch != null ? ch.getNguongPhanTan() : 25.0;

        if (pending.size() < minRecords) {
            for (BanGhiDiemDanh b : pending) {
                b.setTrangThai(TrangThaiBanGhi.CHO_DUYET);
                banGhiRepo.save(b);
            }
            return;
        }

        List<Double> lats = pending.stream().map(BanGhiDiemDanh::getToaDoViDo).filter(Objects::nonNull).sorted().collect(Collectors.toList());
        List<Double> lons = pending.stream().map(BanGhiDiemDanh::getToaDoKinhDo).filter(Objects::nonNull).sorted().collect(Collectors.toList());
        double medLat = median(lats);
        double medLon = median(lons);

        List<Double> distsToCluster = new ArrayList<>();
        for (BanGhiDiemDanh b : pending) {
            distsToCluster.add(haversine(b.getToaDoViDo(), b.getToaDoKinhDo(), medLat, medLon));
        }
        List<Double> sortedDists = new ArrayList<>(distsToCluster);
        Collections.sort(sortedDists);
        double mad = median(sortedDists);

        if (mad >= nguongPhanTan) {
            for (BanGhiDiemDanh b : pending) {
                b.setTrangThai(TrangThaiBanGhi.CHO_DUYET);
                banGhiRepo.save(b);
            }
            return;
        }

        // Cụm chặt
        List<BanGhiDiemDanh> inCluster = new ArrayList<>();
        for (int i = 0; i < pending.size(); i++) {
            BanGhiDiemDanh b = pending.get(i);
            if (distsToCluster.get(i) > nguongPhanTan) {
                b.setTrangThai(TrangThaiBanGhi.CHO_DUYET);
                b.setCoCanhBao(true);
                b.setLoaiCanhBao("Vị trí xa so với lớp");
                banGhiRepo.save(b);
            } else {
                inCluster.add(b);
            }
        }

        double clusterToCenter = haversine(medLat, medLon, phien.getTamDiemViDo(), phien.getTamDiemKinhDo());
        if (clusterToCenter <= phien.getBanKinh()) {
            for (BanGhiDiemDanh b : inCluster) {
                b.setTrangThai(TrangThaiBanGhi.CO_MAT);
                banGhiRepo.save(b);
            }
        } else if (phien.getNguonTamDiem() == NguonTamDiem.BAN_DO_SO) {
            phien.setTamDiemViDo(medLat);
            phien.setTamDiemKinhDo(medLon);
            phienRepo.save(phien);
            for (BanGhiDiemDanh b : inCluster) {
                b.setTrangThai(TrangThaiBanGhi.CO_MAT);
                b.setDauHieu("Tâm điểm đã được hệ thống dịch");
                banGhiRepo.save(b);
            }
        } else {
            for (BanGhiDiemDanh b : inCluster) {
                b.setTrangThai(TrangThaiBanGhi.CHO_DUYET);
                b.setCoCanhBao(true);
                b.setLoaiCanhBao("Nghi vấn tâm điểm lệch");
                banGhiRepo.save(b);
            }
        }
    }

    @Transactional
    public Map<String, Object> chotKetQua(Long phienId) {
        PhienDiemDanh phien = phienRepo.findById(phienId).orElseThrow(() -> new RuntimeException("Không tìm thấy phiên"));
        if (phien.getTrangThai() == TrangThaiPhien.DANG_MO) {
            dongPhien(phienId);
            phien = phienRepo.findById(phienId).get();
        }
        if (phien.getTrangThai() == TrangThaiPhien.DA_CHOT) {
            throw new RuntimeException("Phiên đã được chốt trước đó");
        }

        Set<String> rejectFlags = Set.of("Nghi vấn gian lận thiết bị", "Từ chối quyền vị trí", "Nghi vấn tâm điểm lệch", "Vị trí xa so với lớp");
        List<BanGhiDiemDanh> choDuyet = banGhiRepo.findByPhienDiemDanhIdAndTrangThai(phienId, TrangThaiBanGhi.CHO_DUYET);
        for (BanGhiDiemDanh b : choDuyet) {
            if (b.getLoaiCanhBao() != null && rejectFlags.contains(b.getLoaiCanhBao())) {
                b.setTrangThai(TrangThaiBanGhi.VANG_MAT);
                b.setDauHieu("quá hạn đối soát");
            } else {
                b.setTrangThai(TrangThaiBanGhi.CO_MAT);
                b.setDauHieu("tự động ghi nhận do chưa được duyệt");
            }
            banGhiRepo.save(b);
        }

        List<BanGhiDiemDanh> allRecords = banGhiRepo.findByPhienDiemDanhId(phienId);
        Set<String> recordedMssv = allRecords.stream()
                .map(r -> r.getSinhVien().getMaSoSinhVien())
                .collect(Collectors.toSet());

        List<DongWhitelist> whitelist = wlRepo.findByLopHocPhanId(phien.getLopHocPhan().getId());
        String maTruong = phien.getLopHocPhan().getMaTruong();
        for (DongWhitelist dw : whitelist) {
            if (!recordedMssv.contains(dw.getMaSoSinhVien())) {
                ndRepo.findByMaSoSinhVienAndMaTruong(dw.getMaSoSinhVien(), maTruong).ifPresent(sv -> {
                    BanGhiDiemDanh absent = new BanGhiDiemDanh();
                    absent.setPhienDiemDanh(phienRepo.getReferenceById(phienId));
                    absent.setSinhVien(sv);
                    absent.setTrangThai(TrangThaiBanGhi.VANG_MAT);
                    absent.setThoiDiemQuet(LocalDateTime.now());
                    banGhiRepo.save(absent);
                });
            }
        }

        phien.setTrangThai(TrangThaiPhien.DA_CHOT);
        phien.setThoiDiemChot(LocalDateTime.now());
        phienRepo.save(phien);

        List<BanGhiDiemDanh> finalRecords = banGhiRepo.findByPhienDiemDanhId(phienId);
        long coMat = finalRecords.stream().filter(r -> r.getTrangThai() == TrangThaiBanGhi.CO_MAT).count();
        long vangMat = finalRecords.stream().filter(r -> r.getTrangThai() == TrangThaiBanGhi.VANG_MAT).count();
        Map<String, Object> res = new HashMap<>();
        res.put("trangThai", "DA_CHOT");
        res.put("coMat", coMat);
        res.put("vangMat", vangMat);
        return res;
    }

    public Map<String, Object> layDanhSachCanXuLy(Long phienId) {
        PhienDiemDanh phien = phienRepo.findById(phienId).orElseThrow(() -> new RuntimeException("Không tìm thấy phiên"));
        List<BanGhiDiemDanh> choDuyet = banGhiRepo.findByPhienDiemDanhIdAndTrangThai(phienId, TrangThaiBanGhi.CHO_DUYET);
        choDuyet.sort((a, b) -> {
            double da = (a.getToaDoViDo() != null && phien.getTamDiemViDo() != null) ? haversine(a.getToaDoViDo(), a.getToaDoKinhDo(), phien.getTamDiemViDo(), phien.getTamDiemKinhDo()) : -1;
            double db = (b.getToaDoViDo() != null && phien.getTamDiemViDo() != null) ? haversine(b.getToaDoViDo(), b.getToaDoKinhDo(), phien.getTamDiemViDo(), phien.getTamDiemKinhDo()) : -1;
            return Double.compare(db, da);
        });

        List<BanGhiDiemDanh> allRecords = banGhiRepo.findByPhienDiemDanhId(phienId);
        Set<String> recordedMssv = allRecords.stream().map(r -> r.getSinhVien().getMaSoSinhVien()).collect(Collectors.toSet());
        List<DongWhitelist> wl = wlRepo.findByLopHocPhanId(phien.getLopHocPhan().getId());
        String maTruong = phien.getLopHocPhan().getMaTruong();
        List<Map<String, Object>> chuaCoBanGhi = new ArrayList<>();
        for (DongWhitelist dw : wl) {
            if (!recordedMssv.contains(dw.getMaSoSinhVien())) {
                Map<String, Object> item = new HashMap<>();
                item.put("mssv", dw.getMaSoSinhVien());
                ndRepo.findByMaSoSinhVienAndMaTruong(dw.getMaSoSinhVien(), maTruong).ifPresent(sv -> {
                    item.put("sinhVienId", sv.getId());
                    item.put("hoTen", sv.getHoTen());
                });
                chuaCoBanGhi.add(item);
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("choDuyet", choDuyet);
        res.put("chuaCoBanGhi", chuaCoBanGhi);
        return res;
    }

    public List<PhienDiemDanh> layPhienTheoLop(Long lopId) { return phienRepo.findByLopHocPhanId(lopId); }
    public PhienDiemDanh layPhienById(Long phienId) { return phienRepo.findById(phienId).orElseThrow(() -> new RuntimeException("Không tìm thấy phiên")); }

    private double median(List<Double> vals) {
        if (vals.isEmpty()) return 0;
        int n = vals.size();
        return (n % 2 == 1) ? vals.get(n / 2) : (vals.get(n / 2 - 1) + vals.get(n / 2)) / 2.0;
    }

    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
