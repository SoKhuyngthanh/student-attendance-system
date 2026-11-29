package com.attendance.entity;

import com.attendance.enums.NguonTamDiem;
import com.attendance.enums.TrangThaiPhien;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "phien_diem_danh")
public class PhienDiemDanh {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_phien", nullable = false, unique = true) private String maPhien;
    @Column(name = "thoi_gian_dem_nguoc", nullable = false) private Integer thoiGianDemNguoc;
    @Column(name = "tam_diem_vi_do") private Double tamDiemViDo;
    @Column(name = "tam_diem_kinh_do") private Double tamDiemKinhDo;

    @Enumerated(EnumType.STRING)
    @Column(name = "nguon_tam_diem") private NguonTamDiem nguonTamDiem;

    @Column(name = "ban_kinh") private Double banKinh;
    @Column(name = "nguong_sai_so") private Double nguongSaiSo;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai") private TrangThaiPhien trangThai = TrangThaiPhien.DANG_MO;

    @Column(name = "thoi_diem_mo", nullable = false) private LocalDateTime thoiDiemMo;
    @Column(name = "thoi_diem_dong") private LocalDateTime thoiDiemDong;
    @Column(name = "thoi_diem_chot") private LocalDateTime thoiDiemChot;

    @ManyToOne @JoinColumn(name = "lop_hoc_phan_id") private LopHocPhan lopHocPhan;

    @JsonIgnore
    @OneToMany(mappedBy = "phienDiemDanh", cascade = CascadeType.ALL)
    private List<MaXacThucDong> maXacThucDongs = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "phienDiemDanh")
    private List<BanGhiDiemDanh> banGhiDiemDanhs = new ArrayList<>();

    public PhienDiemDanh() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaPhien() { return maPhien; }
    public void setMaPhien(String v) { this.maPhien = v; }
    public Integer getThoiGianDemNguoc() { return thoiGianDemNguoc; }
    public void setThoiGianDemNguoc(Integer v) { this.thoiGianDemNguoc = v; }
    public Double getTamDiemViDo() { return tamDiemViDo; }
    public void setTamDiemViDo(Double v) { this.tamDiemViDo = v; }
    public Double getTamDiemKinhDo() { return tamDiemKinhDo; }
    public void setTamDiemKinhDo(Double v) { this.tamDiemKinhDo = v; }
    public NguonTamDiem getNguonTamDiem() { return nguonTamDiem; }
    public void setNguonTamDiem(NguonTamDiem v) { this.nguonTamDiem = v; }
    public Double getBanKinh() { return banKinh; }
    public void setBanKinh(Double v) { this.banKinh = v; }
    public Double getNguongSaiSo() { return nguongSaiSo; }
    public void setNguongSaiSo(Double v) { this.nguongSaiSo = v; }
    public TrangThaiPhien getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiPhien v) { this.trangThai = v; }
    public LocalDateTime getThoiDiemMo() { return thoiDiemMo; }
    public void setThoiDiemMo(LocalDateTime v) { this.thoiDiemMo = v; }
    public LocalDateTime getThoiDiemDong() { return thoiDiemDong; }
    public void setThoiDiemDong(LocalDateTime v) { this.thoiDiemDong = v; }
    public LocalDateTime getThoiDiemChot() { return thoiDiemChot; }
    public void setThoiDiemChot(LocalDateTime v) { this.thoiDiemChot = v; }
    public LopHocPhan getLopHocPhan() { return lopHocPhan; }
    public void setLopHocPhan(LopHocPhan l) { this.lopHocPhan = l; }
    public List<MaXacThucDong> getMaXacThucDongs() { return maXacThucDongs; }
    public void setMaXacThucDongs(List<MaXacThucDong> l) { this.maXacThucDongs = l; }
    public List<BanGhiDiemDanh> getBanGhiDiemDanhs() { return banGhiDiemDanhs; }
    public void setBanGhiDiemDanhs(List<BanGhiDiemDanh> l) { this.banGhiDiemDanhs = l; }
}
