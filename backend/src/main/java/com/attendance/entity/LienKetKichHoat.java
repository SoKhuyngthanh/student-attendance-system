package com.attendance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lien_ket_kich_hoat")
public class LienKetKichHoat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gia_tri_token", nullable = false, unique = true) private String giaTriToken;
    @Column(name = "thoi_diem_tao", nullable = false) private LocalDateTime thoiDiemTao;
    @Column(name = "thoi_diem_het_han", nullable = false) private LocalDateTime thoiDiemHetHan;
    @Column(name = "da_su_dung") private Boolean daSuDung = false;

    @ManyToOne @JoinColumn(name = "ma_truong") private Truong truong;

    public LienKetKichHoat() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getGiaTriToken() { return giaTriToken; }
    public void setGiaTriToken(String v) { this.giaTriToken = v; }
    public LocalDateTime getThoiDiemTao() { return thoiDiemTao; }
    public void setThoiDiemTao(LocalDateTime v) { this.thoiDiemTao = v; }
    public LocalDateTime getThoiDiemHetHan() { return thoiDiemHetHan; }
    public void setThoiDiemHetHan(LocalDateTime v) { this.thoiDiemHetHan = v; }
    public Boolean getDaSuDung() { return daSuDung; }
    public void setDaSuDung(Boolean v) { this.daSuDung = v; }
    public Truong getTruong() { return truong; }
    public void setTruong(Truong t) { this.truong = t; }
}
