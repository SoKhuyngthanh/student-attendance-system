package com.attendance.dto;

public class LoginResponse {
    private String token;
    private String vaiTro;
    private String hoTen;
    private String maTruong;
    private Long userId;
    private String maSoSinhVien;
    private String email;
    private Boolean coDungMatKhauMacDinh;

    public LoginResponse() {}

    public LoginResponse(String token, String vaiTro, String hoTen, String maTruong, Long userId) {
        this.token = token; this.vaiTro = vaiTro; this.hoTen = hoTen; this.maTruong = maTruong; this.userId = userId;
    }

    public LoginResponse(String token, String vaiTro, String hoTen, String maTruong, Long userId,
                         String maSoSinhVien, String email, Boolean coDungMatKhauMacDinh) {
        this.token = token; this.vaiTro = vaiTro; this.hoTen = hoTen; this.maTruong = maTruong;
        this.userId = userId; this.maSoSinhVien = maSoSinhVien; this.email = email;
        this.coDungMatKhauMacDinh = coDungMatKhauMacDinh;
    }

    public String getToken() { return token; }
    public void setToken(String v) { this.token = v; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String v) { this.vaiTro = v; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String v) { this.hoTen = v; }
    public String getMaTruong() { return maTruong; }
    public void setMaTruong(String v) { this.maTruong = v; }
    public Long getUserId() { return userId; }
    public void setUserId(Long v) { this.userId = v; }
    public String getMaSoSinhVien() { return maSoSinhVien; }
    public void setMaSoSinhVien(String v) { this.maSoSinhVien = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public Boolean getCoDungMatKhauMacDinh() { return coDungMatKhauMacDinh; }
    public void setCoDungMatKhauMacDinh(Boolean v) { this.coDungMatKhauMacDinh = v; }
}
