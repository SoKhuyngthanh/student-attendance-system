package com.attendance.dto;
public class RegisterRequest {
    private String hoTen; private String email; private String matKhau; private String gioiTinh; private String ngaySinh;
    public RegisterRequest() {}
    public String getHoTen() { return hoTen; } public void setHoTen(String v) { this.hoTen=v; }
    public String getEmail() { return email; } public void setEmail(String v) { this.email=v; }
    public String getMatKhau() { return matKhau; } public void setMatKhau(String v) { this.matKhau=v; }
    public String getGioiTinh() { return gioiTinh; } public void setGioiTinh(String v) { this.gioiTinh=v; }
    public String getNgaySinh() { return ngaySinh; } public void setNgaySinh(String v) { this.ngaySinh=v; }
}
