package com.attendance.entity;

import com.attendance.enums.TrangThaiLop;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lop_hoc_phan")
public class LopHocPhan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_lop", nullable = false) private String maLop;
    @Column(name = "ten_lop", nullable = false) private String tenLop;
    @Column(name = "hoc_ky", nullable = false) private String hocKy;
    @Column(name = "nien_khoa", nullable = false) private String nienKhoa;
    @Column(name = "ma_qr_tinh", columnDefinition = "TEXT") private String maQRTinh;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai") private TrangThaiLop trangThai = TrangThaiLop.DANG_HOAT_DONG;

    @Column(name = "ma_truong", nullable = false) private String maTruong;
    @Column(name = "created_at") private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne @JoinColumn(name = "giang_vien_id") private NguoiDung giangVien;

    @JsonIgnore
    @OneToMany(mappedBy = "lopHocPhan", cascade = CascadeType.ALL)
    private List<DongWhitelist> dongWhitelists = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "lopHocPhan") private List<PhienDiemDanh> phienDiemDanhs = new ArrayList<>();
    @JsonIgnore
    @OneToMany(mappedBy = "lopHocPhan") private List<BanGhiDanh> banGhiDanhs = new ArrayList<>();

    public LopHocPhan() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaLop() { return maLop; }
    public void setMaLop(String v) { this.maLop = v; }
    public String getTenLop() { return tenLop; }
    public void setTenLop(String v) { this.tenLop = v; }
    public String getHocKy() { return hocKy; }
    public void setHocKy(String v) { this.hocKy = v; }
    public String getNienKhoa() { return nienKhoa; }
    public void setNienKhoa(String v) { this.nienKhoa = v; }
    public String getMaQRTinh() { return maQRTinh; }
    public void setMaQRTinh(String v) { this.maQRTinh = v; }
    public TrangThaiLop getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiLop v) { this.trangThai = v; }
    public String getMaTruong() { return maTruong; }
    public void setMaTruong(String v) { this.maTruong = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }
    public NguoiDung getGiangVien() { return giangVien; }
    public void setGiangVien(NguoiDung v) { this.giangVien = v; }
    public List<DongWhitelist> getDongWhitelists() { return dongWhitelists; }
    public void setDongWhitelists(List<DongWhitelist> l) { this.dongWhitelists = l; }
    public List<PhienDiemDanh> getPhienDiemDanhs() { return phienDiemDanhs; }
    public void setPhienDiemDanhs(List<PhienDiemDanh> l) { this.phienDiemDanhs = l; }
    public List<BanGhiDanh> getBanGhiDanhs() { return banGhiDanhs; }
    public void setBanGhiDanhs(List<BanGhiDanh> l) { this.banGhiDanhs = l; }
}
