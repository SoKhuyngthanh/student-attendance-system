package com.attendance.dto;
public class DiemDanhRequest {
    private String maXacThuc; private String loaiMa; private String deviceFingerprint;
    private Double viDo; private Double kinhDo; private Double saiSoDinhVi; private String diaChiIP;
    private Boolean tuChoiViTri; private Boolean matGPS;
    public DiemDanhRequest() {}
    public String getMaXacThuc(){return maXacThuc;} public void setMaXacThuc(String v){this.maXacThuc=v;}
    public String getLoaiMa(){return loaiMa;} public void setLoaiMa(String v){this.loaiMa=v;}
    public String getDeviceFingerprint(){return deviceFingerprint;} public void setDeviceFingerprint(String v){this.deviceFingerprint=v;}
    public Double getViDo(){return viDo;} public void setViDo(Double v){this.viDo=v;}
    public Double getKinhDo(){return kinhDo;} public void setKinhDo(Double v){this.kinhDo=v;}
    public Double getSaiSoDinhVi(){return saiSoDinhVi;} public void setSaiSoDinhVi(Double v){this.saiSoDinhVi=v;}
    public String getDiaChiIP(){return diaChiIP;} public void setDiaChiIP(String v){this.diaChiIP=v;}
    public Boolean getTuChoiViTri(){return tuChoiViTri;} public void setTuChoiViTri(Boolean v){this.tuChoiViTri=v;}
    public Boolean getMatGPS(){return matGPS;} public void setMatGPS(Boolean v){this.matGPS=v;}
}
