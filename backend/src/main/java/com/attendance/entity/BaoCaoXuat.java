package com.attendance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bao_cao_xuat")
public class BaoCaoXuat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "thoi_diem_xuat", nullable = false) private LocalDateTime thoiDiemXuat;
    @Column(name = "duong_dan_file") private String duongDanFile;

    @ManyToOne @JoinColumn(name = "mau_bao_cao_id") private MauBaoCao mauBaoCao;
    @ManyToOne @JoinColumn(name = "lop_hoc_phan_id") private LopHocPhan lopHocPhan;

    public BaoCaoXuat() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getThoiDiemXuat() { return thoiDiemXuat; }
    public void setThoiDiemXuat(LocalDateTime v) { this.thoiDiemXuat = v; }
    public String getDuongDanFile() { return duongDanFile; }
    public void setDuongDanFile(String v) { this.duongDanFile = v; }
    public MauBaoCao getMauBaoCao() { return mauBaoCao; }
    public void setMauBaoCao(MauBaoCao m) { this.mauBaoCao = m; }
    public LopHocPhan getLopHocPhan() { return lopHocPhan; }
    public void setLopHocPhan(LopHocPhan l) { this.lopHocPhan = l; }
}
