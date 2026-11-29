package com.attendance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "thiet_bi")
public class ThietBi {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_fingerprint", nullable = false) private String deviceFingerprint;
    @Column(name = "thoi_diem_gan", nullable = false) private LocalDateTime thoiDiemGan;

    @OneToOne @JoinColumn(name = "nguoi_dung_id") private NguoiDung nguoiDung;

    public ThietBi() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDeviceFingerprint() { return deviceFingerprint; }
    public void setDeviceFingerprint(String v) { this.deviceFingerprint = v; }
    public LocalDateTime getThoiDiemGan() { return thoiDiemGan; }
    public void setThoiDiemGan(LocalDateTime v) { this.thoiDiemGan = v; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung n) { this.nguoiDung = n; }
}
