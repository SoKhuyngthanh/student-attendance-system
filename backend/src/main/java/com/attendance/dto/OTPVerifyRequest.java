package com.attendance.dto;
public class OTPVerifyRequest {
    private String email; private String otp;
    public OTPVerifyRequest() {}
    public String getEmail() { return email; } public void setEmail(String v) { this.email=v; }
    public String getOtp() { return otp; } public void setOtp(String v) { this.otp=v; }
}
