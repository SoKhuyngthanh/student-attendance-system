package com.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "dong_whitelist")
public class DongWhitelist {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_so_sinh_vien", nullable = false) private String maSoSinhVien;

    @ManyToOne @JoinColumn(name = "lop_hoc_phan_id") private LopHocPhan lopHocPhan;

    public DongWhitelist() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaSoSinhVien() { return maSoSinhVien; }
    public void setMaSoSinhVien(String v) { this.maSoSinhVien = v; }
    public LopHocPhan getLopHocPhan() { return lopHocPhan; }
    public void setLopHocPhan(LopHocPhan l) { this.lopHocPhan = l; }
}
