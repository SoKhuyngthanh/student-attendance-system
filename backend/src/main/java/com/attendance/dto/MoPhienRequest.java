package com.attendance.dto;
public class MoPhienRequest {
    private Integer thoiGianDemNguoc; private Double tamDiemViDo; private Double tamDiemKinhDo;
    private String nguonTamDiem; private Double banKinh; private Double nguongSaiSo;
    public MoPhienRequest() {}
    public Integer getThoiGianDemNguoc(){return thoiGianDemNguoc;} public void setThoiGianDemNguoc(Integer v){this.thoiGianDemNguoc=v;}
    public Double getTamDiemViDo(){return tamDiemViDo;} public void setTamDiemViDo(Double v){this.tamDiemViDo=v;}
    public Double getTamDiemKinhDo(){return tamDiemKinhDo;} public void setTamDiemKinhDo(Double v){this.tamDiemKinhDo=v;}
    public String getNguonTamDiem(){return nguonTamDiem;} public void setNguonTamDiem(String v){this.nguonTamDiem=v;}
    public Double getBanKinh(){return banKinh;} public void setBanKinh(Double v){this.banKinh=v;}
    public Double getNguongSaiSo(){return nguongSaiSo;} public void setNguongSaiSo(Double v){this.nguongSaiSo=v;}
}
