package com.attendance.service;

import com.attendance.entity.*;
import com.attendance.enums.TrangThaiBanGhi;
import com.attendance.enums.TrangThaiPhien;
import com.attendance.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class BaoCaoService {
    private final MauBaoCaoRepository mauRepo;
    private final BaoCaoXuatRepository xuatRepo;
    private final LopHocPhanRepository lopRepo;
    private final PhienDiemDanhRepository phienRepo;
    private final BanGhiDiemDanhRepository banGhiRepo;
    private final DongWhitelistRepository wlRepo;
    private final NguoiDungRepository ndRepo;

    public BaoCaoService(MauBaoCaoRepository mauRepo, BaoCaoXuatRepository xuatRepo,
                         LopHocPhanRepository lopRepo, PhienDiemDanhRepository phienRepo,
                         BanGhiDiemDanhRepository banGhiRepo, DongWhitelistRepository wlRepo,
                         NguoiDungRepository ndRepo) {
        this.mauRepo = mauRepo;
        this.xuatRepo = xuatRepo;
        this.lopRepo = lopRepo;
        this.phienRepo = phienRepo;
        this.banGhiRepo = banGhiRepo;
        this.wlRepo = wlRepo;
        this.ndRepo = ndRepo;
    }

    public List<MauBaoCao> layDanhSachMau(Long giangVienId) {
        return mauRepo.findByGiangVienId(giangVienId);
    }

    public List<BaoCaoXuat> layLichSuXuat(Long lopId) {
        return xuatRepo.findByLopHocPhanId(lopId);
    }

    @Transactional
    public byte[] xuatBaoCaoTheoMau(Long giangVienId, Long lopId, String tenMau,
                                    Integer dongBatDauDuLieu, String cotMSSV,
                                    String cotDiemDanhDauTien, String kyHieuCoMat,
                                    MultipartFile templateFile) throws IOException {
        LopHocPhan lop = lopRepo.findById(lopId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học phần"));
        if (!lop.getGiangVien().getId().equals(giangVienId)) {
            throw new RuntimeException("Không có quyền xuất báo cáo lớp này");
        }

        NguoiDung gv = ndRepo.findById(giangVienId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giảng viên"));

        int startRow = (dongBatDauDuLieu != null && dongBatDauDuLieu >= 1) ? dongBatDauDuLieu : 2;
        String mssvColLetter = (cotMSSV != null && !cotMSSV.isBlank()) ? cotMSSV.trim().toUpperCase() : "A";
        String firstAttColLetter = (cotDiemDanhDauTien != null && !cotDiemDanhDauTien.isBlank())
                ? cotDiemDanhDauTien.trim().toUpperCase() : "C";
        String presentSymbol = (kyHieuCoMat != null && !kyHieuCoMat.isBlank()) ? kyHieuCoMat.trim() : "X";
        String templateName = (tenMau != null && !tenMau.isBlank()) ? tenMau.trim() : "Mẫu mặc định";

        MauBaoCao mau = new MauBaoCao();
        mau.setGiangVien(gv);
        mau.setTenMau(templateName);
        mau.setDongBatDauDuLieu(startRow);
        mau.setCotMSSV(mssvColLetter);
        mau.setCotDiemDanhDauTien(firstAttColLetter);
        mau.setKyHieuCoMat(presentSymbol);
        mauRepo.save(mau);

        // Lấy tất cả phiên Đã chốt theo thứ tự thời gian
        List<PhienDiemDanh> finalizedSessions = phienRepo.findByLopHocPhanId(lopId).stream()
                .filter(p -> p.getTrangThai() == TrangThaiPhien.DA_CHOT)
                .sorted(Comparator.comparing(PhienDiemDanh::getThoiDiemMo))
                .toList();

        // Map<phienId, Set<mssv có mặt>>
        Map<Long, Set<String>> presentMap = new HashMap<>();
        for (PhienDiemDanh p : finalizedSessions) {
            Set<String> presentMssv = new HashSet<>();
            for (BanGhiDiemDanh bg : banGhiRepo.findByPhienDiemDanhId(p.getId())) {
                if (bg.getTrangThai() == TrangThaiBanGhi.CO_MAT && bg.getSinhVien() != null) {
                    presentMssv.add(bg.getSinhVien().getMaSoSinhVien());
                }
            }
            presentMap.put(p.getId(), presentMssv);
        }

        int mssvColIdx = CellReference.convertColStringToIndex(mssvColLetter);
        int firstAttColIdx = CellReference.convertColStringToIndex(firstAttColLetter);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM HH:mm");

        Workbook wb;
        if (templateFile != null && !templateFile.isEmpty()) {
            wb = WorkbookFactory.create(templateFile.getInputStream());
        } else {
            wb = new XSSFWorkbook();
            Sheet sheet = wb.createSheet("DiemDanh");
            Row header = sheet.createRow(startRow - 2 >= 0 ? startRow - 2 : 0);
            header.createCell(mssvColIdx).setCellValue("MSSV");
            if (mssvColIdx + 1 < firstAttColIdx) {
                header.createCell(mssvColIdx + 1).setCellValue("Họ và tên");
            }
            List<DongWhitelist> wl = wlRepo.findByLopHocPhanId(lopId);
            int rIdx = startRow - 1;
            for (DongWhitelist dw : wl) {
                Row row = sheet.createRow(rIdx++);
                row.createCell(mssvColIdx).setCellValue(dw.getMaSoSinhVien());
                if (mssvColIdx + 1 < firstAttColIdx) {
                    ndRepo.findByMaSoSinhVienAndMaTruong(dw.getMaSoSinhVien(), lop.getMaTruong())
                            .ifPresent(sv -> row.createCell(mssvColIdx + 1).setCellValue(sv.getHoTen()));
                }
            }
        }

        Sheet sheet = wb.getSheetAt(0);
        int headerRowIdx = Math.max(0, startRow - 2);
        Row headerRow = sheet.getRow(headerRowIdx);
        if (headerRow == null) headerRow = sheet.createRow(headerRowIdx);
        for (int i = 0; i < finalizedSessions.size(); i++) {
            PhienDiemDanh p = finalizedSessions.get(i);
            Cell hc = headerRow.getCell(firstAttColIdx + i);
            if (hc == null) hc = headerRow.createCell(firstAttColIdx + i);
            hc.setCellValue("Buổi " + (i + 1) + " (" + p.getThoiDiemMo().format(fmt) + ")");
        }

        DataFormatter dataFormatter = new DataFormatter();
        for (int r = startRow - 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            Cell mssvCell = row.getCell(mssvColIdx);
            if (mssvCell == null) continue;
            String mssv = dataFormatter.formatCellValue(mssvCell).trim();
            if (mssv.isEmpty()) continue;

            for (int i = 0; i < finalizedSessions.size(); i++) {
                PhienDiemDanh p = finalizedSessions.get(i);
                Cell attCell = row.getCell(firstAttColIdx + i);
                if (attCell == null) attCell = row.createCell(firstAttColIdx + i);
                if (presentMap.get(p.getId()).contains(mssv)) {
                    attCell.setCellValue(presentSymbol);
                } else {
                    attCell.setCellValue("");
                }
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        wb.write(out);
        wb.close();
        byte[] bytes = out.toByteArray();

        String fileName = "BaoCao_" + lop.getMaLop() + "_" + System.currentTimeMillis() + ".xlsx";
        try {
            Path dir = Paths.get("exports");
            Files.createDirectories(dir);
            Files.write(dir.resolve(fileName), bytes);
        } catch (Exception ignored) {}

        BaoCaoXuat xuat = new BaoCaoXuat();
        xuat.setMauBaoCao(mau);
        xuat.setLopHocPhan(lop);
        xuat.setThoiDiemXuat(LocalDateTime.now());
        xuat.setDuongDanFile("exports/" + fileName);
        xuatRepo.save(xuat);

        return bytes;
    }
}
