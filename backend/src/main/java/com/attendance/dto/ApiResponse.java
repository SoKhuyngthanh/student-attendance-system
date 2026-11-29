package com.attendance.dto;

public class ApiResponse {
    private boolean success;
    private String message;
    private Object data;

    public ApiResponse() {}
    public ApiResponse(boolean success, String message) { this.success = success; this.message = message; }
    public ApiResponse(boolean success, String message, Object data) { this.success = success; this.message = message; this.data = data; }

    public static ApiResponse ok(String msg) { return new ApiResponse(true, msg); }
    public static ApiResponse ok(String msg, Object data) { return new ApiResponse(true, msg, data); }
    public static ApiResponse error(String msg) { return new ApiResponse(false, msg); }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean s) { this.success = s; }
    public String getMessage() { return message; }
    public void setMessage(String m) { this.message = m; }
    public Object getData() { return data; }
    public void setData(Object d) { this.data = d; }
}
