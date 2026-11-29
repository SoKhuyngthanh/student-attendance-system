package com.attendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "truong")
public class Truong {
    @Id
    @Column(name = "ma_truong")
    private String maTruong;

    @Column(name = "ten_truong", nullable = false)
    private String tenTruong;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @JsonIgnore
    @OneToOne(mappedBy = "truong", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CauHinhTruong cauHinhTruong;

    @JsonIgnore
    @OneToMany(mappedBy = "truong", cascade = CascadeType.ALL)
    private List<DaiIPCongCong> daiIPCongCongs = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "truong", cascade = CascadeType.ALL)
    private List<LienKetKichHoat> lienKetKichHoats = new ArrayList<>();

    public Truong() {}

    public String getMaTruong() { return maTruong; }
    public void setMaTruong(String maTruong) { this.maTruong = maTruong; }
    public String getTenTruong() { return tenTruong; }
    public void setTenTruong(String tenTruong) { this.tenTruong = tenTruong; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public CauHinhTruong getCauHinhTruong() { return cauHinhTruong; }
    public void setCauHinhTruong(CauHinhTruong c) { this.cauHinhTruong = c; }
    public List<DaiIPCongCong> getDaiIPCongCongs() { return daiIPCongCongs; }
    public void setDaiIPCongCongs(List<DaiIPCongCong> l) { this.daiIPCongCongs = l; }
    public List<LienKetKichHoat> getLienKetKichHoats() { return lienKetKichHoats; }
    public void setLienKetKichHoats(List<LienKetKichHoat> l) { this.lienKetKichHoats = l; }
}
