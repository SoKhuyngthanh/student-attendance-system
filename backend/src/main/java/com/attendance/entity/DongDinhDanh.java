package com.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "dong_dinh_danh")
public class DongDinhDanh {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_so_sinh_vien", nullable = false) private String maSoSinhVien;
    @Column(name = "ho_ten", nullable = false) private String hoTen;
    @Column(name = "email_truong") private String emailTruong;

    @ManyToOne @JoinColumn(name = "lan_nap_id") private LanNapDanhSach lanNap;

    public DongDinhDanh() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaSoSinhVien() { return maSoSinhVien; }
    public void setMaSoSinhVien(String v) { this.maSoSinhVien = v; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String v) { this.hoTen = v; }
    public String getEmailTruong() { return emailTruong; }
    public void setEmailTruong(String v) { this.emailTruong = v; }
    public LanNapDanhSach getLanNap() { return lanNap; }
    public void setLanNap(LanNapDanhSach l) { this.lanNap = l; }
}
