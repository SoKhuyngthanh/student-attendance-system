package com.attendance.entity;

import com.attendance.enums.TrangThaiBanGhi;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ban_ghi_diem_danh")
public class BanGhiDiemDanh {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false) private TrangThaiBanGhi trangThai;

    @Column(name = "co_canh_bao") private Boolean coCanhBao = false;
    @Column(name = "loai_canh_bao") private String loaiCanhBao;
    @Column(name = "toa_do_vi_do") private Double toaDoViDo;
    @Column(name = "toa_do_kinh_do") private Double toaDoKinhDo;
    @Column(name = "sai_so_dinh_vi") private Double saiSoDinhVi;
    @Column(name = "dia_chi_ip") private String diaChiIP;
    @Column(name = "device_fingerprint") private String deviceFingerprint;
    @Column(name = "thoi_diem_quet", nullable = false) private LocalDateTime thoiDiemQuet;
    @Column(name = "nguoi_chinh_sua") private String nguoiChinhSua;
    @Column(name = "thoi_diem_chinh_sua") private LocalDateTime thoiDiemChinhSua;
    @Column(name = "dau_hieu") private String dauHieu;

    @ManyToOne @JoinColumn(name = "phien_id") private PhienDiemDanh phienDiemDanh;
    @ManyToOne @JoinColumn(name = "sinh_vien_id") private NguoiDung sinhVien;

    public BanGhiDiemDanh() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TrangThaiBanGhi getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiBanGhi v) { this.trangThai = v; }
    public Boolean getCoCanhBao() { return coCanhBao; }
    public void setCoCanhBao(Boolean v) { this.coCanhBao = v; }
    public String getLoaiCanhBao() { return loaiCanhBao; }
    public void setLoaiCanhBao(String v) { this.loaiCanhBao = v; }
    public Double getToaDoViDo() { return toaDoViDo; }
    public void setToaDoViDo(Double v) { this.toaDoViDo = v; }
    public Double getToaDoKinhDo() { return toaDoKinhDo; }
    public void setToaDoKinhDo(Double v) { this.toaDoKinhDo = v; }
    public Double getSaiSoDinhVi() { return saiSoDinhVi; }
    public void setSaiSoDinhVi(Double v) { this.saiSoDinhVi = v; }
    public String getDiaChiIP() { return diaChiIP; }
    public void setDiaChiIP(String v) { this.diaChiIP = v; }
    public String getDeviceFingerprint() { return deviceFingerprint; }
    public void setDeviceFingerprint(String v) { this.deviceFingerprint = v; }
    public LocalDateTime getThoiDiemQuet() { return thoiDiemQuet; }
    public void setThoiDiemQuet(LocalDateTime v) { this.thoiDiemQuet = v; }
    public String getNguoiChinhSua() { return nguoiChinhSua; }
    public void setNguoiChinhSua(String v) { this.nguoiChinhSua = v; }
    public LocalDateTime getThoiDiemChinhSua() { return thoiDiemChinhSua; }
    public void setThoiDiemChinhSua(LocalDateTime v) { this.thoiDiemChinhSua = v; }
    public String getDauHieu() { return dauHieu; }
    public void setDauHieu(String v) { this.dauHieu = v; }
    public PhienDiemDanh getPhienDiemDanh() { return phienDiemDanh; }
    public void setPhienDiemDanh(PhienDiemDanh p) { this.phienDiemDanh = p; }
    public NguoiDung getSinhVien() { return sinhVien; }
    public void setSinhVien(NguoiDung s) { this.sinhVien = s; }
}
