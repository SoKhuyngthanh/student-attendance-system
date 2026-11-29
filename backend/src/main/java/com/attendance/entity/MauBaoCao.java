package com.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "mau_bao_cao")
public class MauBaoCao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_mau", nullable = false) private String tenMau;
    @Column(name = "dong_bat_dau_du_lieu", nullable = false) private Integer dongBatDauDuLieu;
    @Column(name = "cot_mssv", nullable = false) private String cotMSSV;
    @Column(name = "cot_diem_danh_dau_tien", nullable = false) private String cotDiemDanhDauTien;
    @Column(name = "ky_hieu_co_mat", nullable = false) private String kyHieuCoMat;

    @ManyToOne @JoinColumn(name = "giang_vien_id") private NguoiDung giangVien;

    public MauBaoCao() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenMau() { return tenMau; }
    public void setTenMau(String v) { this.tenMau = v; }
    public Integer getDongBatDauDuLieu() { return dongBatDauDuLieu; }
    public void setDongBatDauDuLieu(Integer v) { this.dongBatDauDuLieu = v; }
    public String getCotMSSV() { return cotMSSV; }
    public void setCotMSSV(String v) { this.cotMSSV = v; }
    public String getCotDiemDanhDauTien() { return cotDiemDanhDauTien; }
    public void setCotDiemDanhDauTien(String v) { this.cotDiemDanhDauTien = v; }
    public String getKyHieuCoMat() { return kyHieuCoMat; }
    public void setKyHieuCoMat(String v) { this.kyHieuCoMat = v; }
    public NguoiDung getGiangVien() { return giangVien; }
    public void setGiangVien(NguoiDung g) { this.giangVien = g; }
}
