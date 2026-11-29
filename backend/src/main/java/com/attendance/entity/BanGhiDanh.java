package com.attendance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ban_ghi_danh")
public class BanGhiDanh {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "thoi_diem_lien_ket", nullable = false) private LocalDateTime thoiDiemLienKet;

    @ManyToOne @JoinColumn(name = "sinh_vien_id") private NguoiDung sinhVien;
    @ManyToOne @JoinColumn(name = "lop_hoc_phan_id") private LopHocPhan lopHocPhan;

    public BanGhiDanh() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getThoiDiemLienKet() { return thoiDiemLienKet; }
    public void setThoiDiemLienKet(LocalDateTime v) { this.thoiDiemLienKet = v; }
    public NguoiDung getSinhVien() { return sinhVien; }
    public void setSinhVien(NguoiDung s) { this.sinhVien = s; }
    public LopHocPhan getLopHocPhan() { return lopHocPhan; }
    public void setLopHocPhan(LopHocPhan l) { this.lopHocPhan = l; }
}
