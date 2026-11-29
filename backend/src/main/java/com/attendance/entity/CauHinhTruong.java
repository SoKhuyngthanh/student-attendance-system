package com.attendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "cau_hinh_truong")
public class CauHinhTruong {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ban_kinh_hop_le_mac_dinh") private Double banKinhHopLeMacDinh = 50.0;
    @Column(name = "bien_ban_kinh_cho_phep") private Double bienBanKinhChoPhep = 20.0;
    @Column(name = "nguong_sai_so_dinh_vi_mac_dinh") private Double nguongSaiSoDinhViMacDinh = 30.0;
    @Column(name = "bien_nguong_sai_so_cho_phep") private Double bienNguongSaiSoChoPhep = 15.0;
    @Column(name = "nguong_lech_toi_da") private Double nguongLechToiDa = 500.0;
    @Column(name = "nguong_phan_tan") private Double nguongPhanTan = 25.0;
    @Column(name = "nguong_so_ban_ghi_toi_thieu") private Integer nguongSoBanGhiToiThieu = 3;
    @Column(name = "thoi_han_doi_soat") private Integer thoiHanDoiSoat = 24;
    @Column(name = "thoi_luong_phien_mac_dinh") private Integer thoiLuongPhienMacDinh = 5;
    @Column(name = "chu_ky_lam_moi_ma") private Integer chuKyLamMoiMa = 15;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "ma_truong")
    private Truong truong;

    public CauHinhTruong() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Double getBanKinhHopLeMacDinh() { return banKinhHopLeMacDinh; }
    public void setBanKinhHopLeMacDinh(Double v) { this.banKinhHopLeMacDinh = v; }
    public Double getBienBanKinhChoPhep() { return bienBanKinhChoPhep; }
    public void setBienBanKinhChoPhep(Double v) { this.bienBanKinhChoPhep = v; }
    public Double getNguongSaiSoDinhViMacDinh() { return nguongSaiSoDinhViMacDinh; }
    public void setNguongSaiSoDinhViMacDinh(Double v) { this.nguongSaiSoDinhViMacDinh = v; }
    public Double getBienNguongSaiSoChoPhep() { return bienNguongSaiSoChoPhep; }
    public void setBienNguongSaiSoChoPhep(Double v) { this.bienNguongSaiSoChoPhep = v; }
    public Double getNguongLechToiDa() { return nguongLechToiDa; }
    public void setNguongLechToiDa(Double v) { this.nguongLechToiDa = v; }
    public Double getNguongPhanTan() { return nguongPhanTan; }
    public void setNguongPhanTan(Double v) { this.nguongPhanTan = v; }
    public Integer getNguongSoBanGhiToiThieu() { return nguongSoBanGhiToiThieu; }
    public void setNguongSoBanGhiToiThieu(Integer v) { this.nguongSoBanGhiToiThieu = v; }
    public Integer getThoiHanDoiSoat() { return thoiHanDoiSoat; }
    public void setThoiHanDoiSoat(Integer v) { this.thoiHanDoiSoat = v; }
    public Integer getThoiLuongPhienMacDinh() { return thoiLuongPhienMacDinh; }
    public void setThoiLuongPhienMacDinh(Integer v) { this.thoiLuongPhienMacDinh = v; }
    public Integer getChuKyLamMoiMa() { return chuKyLamMoiMa; }
    public void setChuKyLamMoiMa(Integer v) { this.chuKyLamMoiMa = v; }
    public Truong getTruong() { return truong; }
    public void setTruong(Truong truong) { this.truong = truong; }
}
