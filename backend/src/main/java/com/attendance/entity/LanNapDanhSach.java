package com.attendance.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lan_nap_danh_sach")
public class LanNapDanhSach {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_truong") private String maTruong;
    @Column(name = "thoi_diem_nap", nullable = false) private LocalDateTime thoiDiemNap;
    @Column(name = "so_dong_thanh_cong") private Integer soDongThanhCong = 0;

    @ManyToOne @JoinColumn(name = "quan_tri_vien_id") private NguoiDung quanTriVien;

    @JsonIgnore
    @OneToMany(mappedBy = "lanNap", cascade = CascadeType.ALL)
    private List<DongDinhDanh> dongDinhDanhs = new ArrayList<>();

    public LanNapDanhSach() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaTruong() { return maTruong; }
    public void setMaTruong(String v) { this.maTruong = v; }
    public LocalDateTime getThoiDiemNap() { return thoiDiemNap; }
    public void setThoiDiemNap(LocalDateTime v) { this.thoiDiemNap = v; }
    public Integer getSoDongThanhCong() { return soDongThanhCong; }
    public void setSoDongThanhCong(Integer v) { this.soDongThanhCong = v; }
    public NguoiDung getQuanTriVien() { return quanTriVien; }
    public void setQuanTriVien(NguoiDung n) { this.quanTriVien = n; }
    public List<DongDinhDanh> getDongDinhDanhs() { return dongDinhDanhs; }
    public void setDongDinhDanhs(List<DongDinhDanh> l) { this.dongDinhDanhs = l; }
}
