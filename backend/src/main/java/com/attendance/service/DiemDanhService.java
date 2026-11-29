package com.attendance.service;

import com.attendance.dto.DiemDanhRequest;
import com.attendance.entity.*;
import com.attendance.enums.*;
import com.attendance.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class DiemDanhService {
    private final BanGhiDiemDanhRepository banGhiRepo;
    private final PhienDiemDanhRepository phienRepo;
    private final MaXacThucDongRepository maRepo;
    private final DongWhitelistRepository wlRepo;
    private final NguoiDungRepository ndRepo;
    private final ThietBiRepository tbRepo;
    private final DaiIPCongCongRepository ipRepo;
    private final CauHinhTruongRepository chRepo;
    private final LopHocPhanService lopService;

    public DiemDanhService(BanGhiDiemDanhRepository banGhiRepo, PhienDiemDanhRepository phienRepo,
                           MaXacThucDongRepository maRepo, DongWhitelistRepository wlRepo,
                           NguoiDungRepository ndRepo, ThietBiRepository tbRepo,
                           DaiIPCongCongRepository ipRepo, CauHinhTruongRepository chRepo,
                           LopHocPhanService lopService) {
        this.banGhiRepo = banGhiRepo; this.phienRepo = phienRepo; this.maRepo = maRepo;
        this.wlRepo = wlRepo; this.ndRepo = ndRepo; this.tbRepo = tbRepo;
        this.ipRepo = ipRepo; this.chRepo = chRepo; this.lopService = lopService;
    }

    @Transactional
    public Map<String, Object> diemDanh(Long sinhVienId, DiemDanhRequest req) {
        Map<String, Object> res = new HashMap<>();
        LoaiMa loaiMa = LoaiMa.valueOf(req.getLoaiMa());

        // Bước 2 (tìm phiên qua mã xác thực trước để biết phienId)
        MaXacThucDong ma = maRepo.findFirstByGiaTriAndLoaiMaOrderByThoiDiemTaoDesc(req.getMaXacThuc(), loaiMa).orElse(null);
        if (ma == null || ma.getThoiDiemHetHan().isBefore(LocalDateTime.now())) {
            res.put("ketQua", "Không thành công");
            res.put("lyDo", "Mã xác thực không đúng hoặc đã hết hạn");
            return res;
        }
        PhienDiemDanh phien = ma.getPhienDiemDanh();
        if (phien.getTrangThai() != TrangThaiPhien.DANG_MO) {
            res.put("ketQua", "Không thành công");
            res.put("lyDo", "Phiên điểm danh đã đóng");
            return res;
        }

        // Bước 1: Sinh viên đã có bản ghi trong phiên chưa?
        if (banGhiRepo.existsByPhienDiemDanhIdAndSinhVienId(phien.getId(), sinhVienId)) {
            res.put("ketQua", "Đã ghi nhận trước đó");
            res.put("lyDo", "Mỗi sinh viên chỉ được ghi nhận một lần trong một phiên");
            return res;
        }

        NguoiDung sv = ndRepo.findById(sinhVienId).orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));
        LopHocPhan lop = phien.getLopHocPhan();

        // Bước 3: Kiểm tra trường & Whitelist
        if (!lop.getMaTruong().equals(sv.getMaTruong()) || !wlRepo.existsByLopHocPhanIdAndMaSoSinhVien(lop.getId(), sv.getMaSoSinhVien())) {
            res.put("ketQua", "Không thành công");
            res.put("lyDo", "MSSV không thuộc danh sách lớp");
            return res;
        }

        // Tự động tạo Enrollment
        lopService.taoHoacLayBanGhiDanh(sinhVienId, lop.getId());

        // Bước 4: Kiểm tra thiết bị
        String fp = req.getDeviceFingerprint();
        Optional<ThietBi> existingDevice = tbRepo.findByNguoiDungId(sinhVienId);
        List<ThietBi> usedByOthers = tbRepo.findByDeviceFingerprint(fp).stream()
                .filter(t -> !t.getNguoiDung().getId().equals(sinhVienId)).toList();
        boolean usedInRecordsByOther = banGhiRepo.findByDeviceFingerprint(fp).stream()
                .anyMatch(b -> !b.getSinhVien().getId().equals(sinhVienId));

        if (!usedByOthers.isEmpty() || usedInRecordsByOther) {
            BanGhiDiemDanh bg = buildBaseRecord(phien, sv, req, TrangThaiBanGhi.CHO_DUYET, true, "Nghi vấn gian lận thiết bị");
            banGhiRepo.save(bg);
            res.put("ketQua", "Chờ duyệt"); res.put("canhBao", "Nghi vấn gian lận thiết bị");
            return res;
        }
        if (existingDevice.isPresent() && !existingDevice.get().getDeviceFingerprint().equals(fp)) {
            BanGhiDiemDanh bg = buildBaseRecord(phien, sv, req, TrangThaiBanGhi.CHO_DUYET, true, "Thiết bị mới");
            banGhiRepo.save(bg);
            res.put("ketQua", "Chờ duyệt"); res.put("canhBao", "Thiết bị mới");
            return res;
        }
        if (existingDevice.isEmpty()) {
            ThietBi tb = new ThietBi();
            tb.setNguoiDung(sv); tb.setDeviceFingerprint(fp); tb.setThoiDiemGan(LocalDateTime.now());
            tbRepo.save(tb);
        }

        // Bước 5: Kiểm tra vị trí
        if (Boolean.TRUE.equals(req.getTuChoiViTri())) {
            banGhiRepo.save(buildBaseRecord(phien, sv, req, TrangThaiBanGhi.CHO_DUYET, true, "Từ chối quyền vị trí"));
            res.put("ketQua", "Chờ duyệt"); res.put("canhBao", "Từ chối quyền vị trí");
            return res;
        }
        if (Boolean.TRUE.equals(req.getMatGPS()) || req.getViDo() == null || req.getKinhDo() == null) {
            banGhiRepo.save(buildBaseRecord(phien, sv, req, TrangThaiBanGhi.CHO_DUYET, true, "Mất GPS"));
            res.put("ketQua", "Chờ duyệt"); res.put("canhBao", "Mất GPS");
            return res;
        }

        double dist = PhienDiemDanhService.haversine(req.getViDo(), req.getKinhDo(), phien.getTamDiemViDo(), phien.getTamDiemKinhDo());
        CauHinhTruong ch = chRepo.findByTruongMaTruong(lop.getMaTruong()).orElse(null);
        double maxDev = ch != null ? ch.getNguongLechToiDa() : 500.0;
        if (dist > maxDev) {
            res.put("ketQua", "Không thành công");
            res.put("lyDo", "Vị trí vượt quá ngưỡng lệch tối đa cho phép (" + Math.round(dist) + "m > " + Math.round(maxDev) + "m)");
            return res;
        }

        boolean ipInSchool = kiemTraIPThuocDai(req.getDiaChiIP(), lop.getMaTruong());
        if (dist <= phien.getBanKinh()) {
            if (ipInSchool || req.getSaiSoDinhVi() == null || req.getSaiSoDinhVi() <= phien.getNguongSaiSo()) {
                banGhiRepo.save(buildBaseRecord(phien, sv, req, TrangThaiBanGhi.CO_MAT, false, null));
                res.put("ketQua", "Thành công");
            } else {
                banGhiRepo.save(buildBaseRecord(phien, sv, req, TrangThaiBanGhi.CHO_DUYET, true, "Sai số định vị lớn"));
                res.put("ketQua", "Chờ duyệt"); res.put("canhBao", "Sai số định vị lớn");
            }
        } else {
            banGhiRepo.save(buildBaseRecord(phien, sv, req, TrangThaiBanGhi.CHO_DOI_CHIEU, true, "GPS lệch nhẹ"));
            res.put("ketQua", "Đã ghi nhận – chờ đối chiếu");
        }
        return res;
    }

    private BanGhiDiemDanh buildBaseRecord(PhienDiemDanh phien, NguoiDung sv, DiemDanhRequest req,
                                           TrangThaiBanGhi tt, boolean coCanhBao, String loaiCanhBao) {
        BanGhiDiemDanh bg = new BanGhiDiemDanh();
        bg.setPhienDiemDanh(phien); bg.setSinhVien(sv); bg.setTrangThai(tt);
        bg.setCoCanhBao(coCanhBao); bg.setLoaiCanhBao(loaiCanhBao);
        bg.setToaDoViDo(req.getViDo()); bg.setToaDoKinhDo(req.getKinhDo());
        bg.setSaiSoDinhVi(req.getSaiSoDinhVi()); bg.setDiaChiIP(req.getDiaChiIP());
        bg.setDeviceFingerprint(req.getDeviceFingerprint()); bg.setThoiDiemQuet(LocalDateTime.now());
        return bg;
    }

    @Transactional
    public BanGhiDiemDanh duyetDiemDanh(Long banGhiId, boolean pheDuyet, String nguoiDuyet) {
        BanGhiDiemDanh bg = banGhiRepo.findById(banGhiId).orElseThrow(() -> new RuntimeException("Không tìm thấy bản ghi"));
        if (bg.getPhienDiemDanh().getTrangThai() == TrangThaiPhien.DA_CHOT) {
            throw new RuntimeException("Phiên đã chốt, không thể duyệt bằng chức năng này");
        }
        bg.setTrangThai(pheDuyet ? TrangThaiBanGhi.CO_MAT : TrangThaiBanGhi.VANG_MAT);
        bg.setNguoiChinhSua(nguoiDuyet); bg.setThoiDiemChinhSua(LocalDateTime.now());
        if (pheDuyet && bg.getDeviceFingerprint() != null) {
            ThietBi tb = tbRepo.findByNguoiDungId(bg.getSinhVien().getId()).orElse(new ThietBi());
            tb.setNguoiDung(bg.getSinhVien());
            tb.setDeviceFingerprint(bg.getDeviceFingerprint());
            tb.setThoiDiemGan(LocalDateTime.now());
            tbRepo.save(tb);
        }
        return banGhiRepo.save(bg);
    }

    @Transactional
    public BanGhiDiemDanh diemDanhThuCong(Long phienId, Long sinhVienId, String nguoiDuyet) {
        if (banGhiRepo.existsByPhienDiemDanhIdAndSinhVienId(phienId, sinhVienId)) {
            throw new RuntimeException("Sinh viên đã có bản ghi trong phiên này");
        }
        PhienDiemDanh phien = phienRepo.findById(phienId).orElseThrow(() -> new RuntimeException("Không tìm thấy phiên"));
        NguoiDung sv = ndRepo.findById(sinhVienId).orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));
        BanGhiDiemDanh bg = new BanGhiDiemDanh();
        bg.setPhienDiemDanh(phien); bg.setSinhVien(sv); bg.setTrangThai(TrangThaiBanGhi.CO_MAT);
        bg.setThoiDiemQuet(LocalDateTime.now()); bg.setNguoiChinhSua(nguoiDuyet);
        bg.setThoiDiemChinhSua(LocalDateTime.now()); bg.setDauHieu("Điểm danh thủ công");
        return banGhiRepo.save(bg);
    }

    @Transactional
    public BanGhiDiemDanh chinhSuaKetQua(Long banGhiId, String trangThaiMoi, String nguoiChinhSua) {
        BanGhiDiemDanh bg = banGhiRepo.findById(banGhiId).orElseThrow(() -> new RuntimeException("Không tìm thấy bản ghi"));
        if (bg.getPhienDiemDanh().getTrangThai() != TrangThaiPhien.DA_CHOT) {
            throw new RuntimeException("Chỉ chỉnh sửa được bản ghi của phiên đã chốt");
        }
        bg.setTrangThai(TrangThaiBanGhi.valueOf(trangThaiMoi));
        bg.setNguoiChinhSua(nguoiChinhSua); bg.setThoiDiemChinhSua(LocalDateTime.now());
        return banGhiRepo.save(bg);
    }

    public List<BanGhiDiemDanh> xemKetQuaPhien(Long phienId) { return banGhiRepo.findByPhienDiemDanhId(phienId); }

    public List<BanGhiDiemDanh> xemLichSuSinhVien(Long sinhVienId, Long lopId) {
        return banGhiRepo.findBySinhVienId(sinhVienId).stream()
                .filter(b -> b.getPhienDiemDanh().getLopHocPhan().getId().equals(lopId))
                .toList();
    }

    private boolean kiemTraIPThuocDai(String ip, String maTruong) {
        if (ip == null || ip.isEmpty()) return false;
        List<DaiIPCongCong> ranges = ipRepo.findByTruongMaTruong(maTruong);
        long ipVal = ipToLong(ip);
        if (ipVal < 0) return false;
        for (DaiIPCongCong r : ranges) {
            long start = ipToLong(r.getDiaChiIPBatDau());
            long end = ipToLong(r.getDiaChiIPKetThuc());
            if (ipVal >= start && ipVal <= end) return true;
        }
        return false;
    }

    private long ipToLong(String ip) {
        try {
            String[] parts = ip.trim().split("\\.");
            if (parts.length != 4) return -1;
            long res = 0;
            for (String p : parts) res = (res << 8) | Integer.parseInt(p);
            return res;
        } catch (Exception e) { return -1; }
    }
}
