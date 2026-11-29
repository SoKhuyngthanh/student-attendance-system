package com.attendance.dto;

public class ResetPasswordRequest {
    /** MSSV (sinh viên), email (giảng viên) hoặc tên đăng nhập (admin trường). */
    private String email;
    private String otp;
    private String matKhauMoi;
    private String maTruong;
    private String vaiTro;

    public ResetPasswordRequest() {}
    public String getEmail() { return email; } public void setEmail(String v) { this.email = v; }
    public String getOtp() { return otp; } public void setOtp(String v) { this.otp = v; }
    public String getMatKhauMoi() { return matKhauMoi; } public void setMatKhauMoi(String v) { this.matKhauMoi = v; }
    public String getMaTruong() { return maTruong; } public void setMaTruong(String v) { this.maTruong = v; }
    public String getVaiTro() { return vaiTro; } public void setVaiTro(String v) { this.vaiTro = v; }
}
