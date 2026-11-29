package com.attendance.dto;
public class KhoiTaoTruongRequest {
    private String maTruong; private String tenTruong; private String emailKhoiPhuc;
    public KhoiTaoTruongRequest() {}
    public String getMaTruong() { return maTruong; } public void setMaTruong(String v) { this.maTruong=v; }
    public String getTenTruong() { return tenTruong; } public void setTenTruong(String v) { this.tenTruong=v; }
    public String getEmailKhoiPhuc() { return emailKhoiPhuc; } public void setEmailKhoiPhuc(String v) { this.emailKhoiPhuc=v; }
}
