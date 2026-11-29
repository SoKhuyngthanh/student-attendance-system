package com.attendance.entity;

import com.attendance.enums.MucDichOTP;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ma_otp")
public class MaOTP {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gia_tri", nullable = false) private String giaTri;

    @Enumerated(EnumType.STRING)
    @Column(name = "muc_dich", nullable = false) private MucDichOTP mucDich;

    @Column(name = "thoi_diem_tao", nullable = false) private LocalDateTime thoiDiemTao;
    @Column(name = "thoi_diem_het_han", nullable = false) private LocalDateTime thoiDiemHetHan;
    @Column(name = "da_su_dung") private Boolean daSuDung = false;

    @ManyToOne @JoinColumn(name = "nguoi_dung_id") private NguoiDung nguoiDung;

    public MaOTP() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getGiaTri() { return giaTri; }
    public void setGiaTri(String v) { this.giaTri = v; }
    public MucDichOTP getMucDich() { return mucDich; }
    public void setMucDich(MucDichOTP v) { this.mucDich = v; }
    public LocalDateTime getThoiDiemTao() { return thoiDiemTao; }
    public void setThoiDiemTao(LocalDateTime v) { this.thoiDiemTao = v; }
    public LocalDateTime getThoiDiemHetHan() { return thoiDiemHetHan; }
    public void setThoiDiemHetHan(LocalDateTime v) { this.thoiDiemHetHan = v; }
    public Boolean getDaSuDung() { return daSuDung; }
    public void setDaSuDung(Boolean v) { this.daSuDung = v; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung n) { this.nguoiDung = n; }
}
