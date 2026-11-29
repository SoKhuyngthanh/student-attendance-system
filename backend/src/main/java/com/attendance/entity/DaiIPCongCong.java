package com.attendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "dai_ip_cong_cong")
public class DaiIPCongCong {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dia_chi_ip_bat_dau", nullable = false) private String diaChiIPBatDau;
    @Column(name = "dia_chi_ip_ket_thuc", nullable = false) private String diaChiIPKetThuc;

    @JsonIgnore
    @ManyToOne @JoinColumn(name = "ma_truong") private Truong truong;

    public DaiIPCongCong() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDiaChiIPBatDau() { return diaChiIPBatDau; }
    public void setDiaChiIPBatDau(String v) { this.diaChiIPBatDau = v; }
    public String getDiaChiIPKetThuc() { return diaChiIPKetThuc; }
    public void setDiaChiIPKetThuc(String v) { this.diaChiIPKetThuc = v; }
    public Truong getTruong() { return truong; }
    public void setTruong(Truong t) { this.truong = t; }
}
