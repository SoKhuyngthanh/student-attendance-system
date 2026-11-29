package com.attendance.dto;
public class LoginRequest {
    private String tenDangNhap; private String matKhau; private String maTruong; private String vaiTro;
    public LoginRequest() {}
    public String getTenDangNhap() { return tenDangNhap; } public void setTenDangNhap(String v) { this.tenDangNhap = v; }
    public String getMatKhau() { return matKhau; } public void setMatKhau(String v) { this.matKhau = v; }
    public String getMaTruong() { return maTruong; } public void setMaTruong(String v) { this.maTruong = v; }
    public String getVaiTro() { return vaiTro; } public void setVaiTro(String v) { this.vaiTro = v; }
}
