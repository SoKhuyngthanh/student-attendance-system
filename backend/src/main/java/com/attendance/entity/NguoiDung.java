package com.attendance.entity;

import com.attendance.enums.TrangThaiTaiKhoan;
import com.attendance.enums.VaiTro;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "nguoi_dung")
public class NguoiDung {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_dang_nhap")
    private String tenDangNhap;

    @JsonIgnore
    @Column(name = "mat_khau", nullable = false)
    private String matKhau;

    @Column(name = "ho_ten", nullable = false)
    private String hoTen;

    @Column(name = "email")
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_tai_khoan")
    private TrangThaiTaiKhoan trangThaiTaiKhoan = TrangThaiTaiKhoan.CHUA_KICH_HOAT;

    @Enumerated(EnumType.STRING)
    @Column(name = "vai_tro", nullable = false)
    private VaiTro vaiTro;

    @Column(name = "ma_truong")
    private String maTruong;

    @Column(name = "email_khoi_phuc")
    private String emailKhoiPhuc;

    @Column(name = "gioi_tinh")
    private String gioiTinh;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    @Column(name = "ma_so_sinh_vien")
    private String maSoSinhVien;

    @Column(name = "co_dung_mat_khau_mac_dinh")
    private Boolean coDungMatKhauMacDinh = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @JsonIgnore
    @OneToMany(mappedBy = "nguoiDung", cascade = CascadeType.ALL)
    private List<MaOTP> maOTPs = new ArrayList<>();

    @JsonIgnore
    @OneToOne(mappedBy = "nguoiDung", cascade = CascadeType.ALL)
    private ThietBi thietBi;

    public NguoiDung() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public TrangThaiTaiKhoan getTrangThaiTaiKhoan() { return trangThaiTaiKhoan; }
    public void setTrangThaiTaiKhoan(TrangThaiTaiKhoan t) { this.trangThaiTaiKhoan = t; }
    public VaiTro getVaiTro() { return vaiTro; }
    public void setVaiTro(VaiTro vaiTro) { this.vaiTro = vaiTro; }
    public String getMaTruong() { return maTruong; }
    public void setMaTruong(String maTruong) { this.maTruong = maTruong; }
    public String getEmailKhoiPhuc() { return emailKhoiPhuc; }
    public void setEmailKhoiPhuc(String emailKhoiPhuc) { this.emailKhoiPhuc = emailKhoiPhuc; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getMaSoSinhVien() { return maSoSinhVien; }
    public void setMaSoSinhVien(String maSoSinhVien) { this.maSoSinhVien = maSoSinhVien; }
    public Boolean getCoDungMatKhauMacDinh() { return coDungMatKhauMacDinh; }
    public void setCoDungMatKhauMacDinh(Boolean b) { this.coDungMatKhauMacDinh = b; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<MaOTP> getMaOTPs() { return maOTPs; }
    public void setMaOTPs(List<MaOTP> maOTPs) { this.maOTPs = maOTPs; }
    public ThietBi getThietBi() { return thietBi; }
    public void setThietBi(ThietBi thietBi) { this.thietBi = thietBi; }
}
