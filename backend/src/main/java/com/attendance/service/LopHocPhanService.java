package com.attendance.service;

import com.attendance.dto.TaoLopRequest;
import com.attendance.entity.*;
import com.attendance.enums.TrangThaiLop;
import com.attendance.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class LopHocPhanService {
    private final LopHocPhanRepository lopRepo;
    private final DongWhitelistRepository wlRepo;
    private final BanGhiDanhRepository bghRepo;
    private final NguoiDungRepository ndRepo;

    public LopHocPhanService(LopHocPhanRepository lopRepo, DongWhitelistRepository wlRepo,
                             BanGhiDanhRepository bghRepo, NguoiDungRepository ndRepo) {
        this.lopRepo=lopRepo; this.wlRepo=wlRepo; this.bghRepo=bghRepo; this.ndRepo=ndRepo;
    }

    @Transactional
    public LopHocPhan taoLopHocPhan(Long giangVienId, TaoLopRequest req, List<String> danhSachMSSV) {
        NguoiDung gv = ndRepo.findById(giangVienId).orElseThrow(() -> new RuntimeException("Không tìm thấy giảng viên"));
        LopHocPhan lop = new LopHocPhan();
        lop.setMaLop(req.getMaLop()); lop.setTenLop(req.getTenLop());
        lop.setHocKy(req.getHocKy()); lop.setNienKhoa(req.getNienKhoa());
        lop.setMaTruong(req.getMaTruong()); lop.setGiangVien(gv);
        lop.setTrangThai(TrangThaiLop.DANG_HOAT_DONG);
        lop.setMaQRTinh("/class/" + UUID.randomUUID().toString());
        lopRepo.save(lop);

        Set<String> uniqueMSSV = new LinkedHashSet<>(danhSachMSSV);
        for (String mssv : uniqueMSSV) {
            if (mssv == null || mssv.trim().isEmpty()) continue;
            DongWhitelist dw = new DongWhitelist();
            dw.setMaSoSinhVien(mssv.trim()); dw.setLopHocPhan(lop);
            lop.getDongWhitelists().add(dw);
        }
        lopRepo.save(lop);
        return lop;
    }

    public List<LopHocPhan> layDanhSachLop(Long giangVienId) { return lopRepo.findByGiangVienId(giangVienId); }
    public LopHocPhan layLopById(Long lopId) { return lopRepo.findById(lopId).orElseThrow(() -> new RuntimeException("Không tìm thấy lớp")); }
    public List<DongWhitelist> layWhitelist(Long lopId) { return wlRepo.findByLopHocPhanId(lopId); }
    public boolean kiemTraWhitelist(Long lopId, String mssv) { return wlRepo.existsByLopHocPhanIdAndMaSoSinhVien(lopId, mssv); }

    @Transactional
    public BanGhiDanh taoHoacLayBanGhiDanh(Long sinhVienId, Long lopId) {
        return bghRepo.findBySinhVienIdAndLopHocPhanId(sinhVienId, lopId).orElseGet(() -> {
            NguoiDung sv = ndRepo.findById(sinhVienId).orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));
            LopHocPhan lop = lopRepo.findById(lopId).orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
            BanGhiDanh bgd = new BanGhiDanh();
            bgd.setSinhVien(sv); bgd.setLopHocPhan(lop); bgd.setThoiDiemLienKet(LocalDateTime.now());
            return bghRepo.save(bgd);
        });
    }

    public List<BanGhiDanh> layBanGhiDanh(Long sinhVienId) { return bghRepo.findBySinhVienId(sinhVienId); }

    public Map<String, Object> truyCapBangMaQR(Long sinhVienId, String rawInput) {
        String code = rawInput != null ? rawInput.trim() : "";
        int idx = code.indexOf("joinClass=");
        if (idx >= 0) {
            code = java.net.URLDecoder.decode(code.substring(idx + 10).split("&")[0], java.nio.charset.StandardCharsets.UTF_8);
        }
        LopHocPhan lop = lopRepo.findByMaQRTinh(code)
                .orElseThrow(() -> new RuntimeException("Mã QR lớp học phần không tồn tại"));
        return truyCapLop(sinhVienId, lop.getId());
    }

    public Map<String, Object> truyCapLop(Long sinhVienId, Long lopId) {
        LopHocPhan lop = layLopById(lopId);
        if (lop.getTrangThai() != TrangThaiLop.DANG_HOAT_DONG) throw new RuntimeException("Lớp không còn hoạt động");
        NguoiDung sv = ndRepo.findById(sinhVienId).orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));
        if (!lop.getMaTruong().equals(sv.getMaTruong())) throw new RuntimeException("Lớp không thuộc trường của sinh viên");
        if (!kiemTraWhitelist(lopId, sv.getMaSoSinhVien())) throw new RuntimeException("Sinh viên không thuộc danh sách lớp");
        taoHoacLayBanGhiDanh(sinhVienId, lopId);
        Map<String, Object> result = new HashMap<>();
        result.put("lop", lop); result.put("message", "Truy cập lớp thành công");
        return result;
    }
}
