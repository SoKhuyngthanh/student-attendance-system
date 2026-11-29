package com.attendance.entity;

import com.attendance.enums.LoaiMa;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ma_xac_thuc_dong")
public class MaXacThucDong {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gia_tri", nullable = false) private String giaTri;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_ma", nullable = false) private LoaiMa loaiMa;

    @Column(name = "thoi_diem_tao", nullable = false) private LocalDateTime thoiDiemTao;
    @Column(name = "thoi_diem_het_han", nullable = false) private LocalDateTime thoiDiemHetHan;

    @ManyToOne @JoinColumn(name = "phien_id") private PhienDiemDanh phienDiemDanh;

    public MaXacThucDong() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getGiaTri() { return giaTri; }
    public void setGiaTri(String v) { this.giaTri = v; }
    public LoaiMa getLoaiMa() { return loaiMa; }
    public void setLoaiMa(LoaiMa v) { this.loaiMa = v; }
    public LocalDateTime getThoiDiemTao() { return thoiDiemTao; }
    public void setThoiDiemTao(LocalDateTime v) { this.thoiDiemTao = v; }
    public LocalDateTime getThoiDiemHetHan() { return thoiDiemHetHan; }
    public void setThoiDiemHetHan(LocalDateTime v) { this.thoiDiemHetHan = v; }
    public PhienDiemDanh getPhienDiemDanh() { return phienDiemDanh; }
    public void setPhienDiemDanh(PhienDiemDanh p) { this.phienDiemDanh = p; }
}
