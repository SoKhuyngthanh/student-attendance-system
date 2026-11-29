package com.attendance.service;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Tiện ích xác định địa chỉ gốc (hỗ trợ ngrok / reverse proxy) và IP thật của client. */
public final class UrlUtil {
    private UrlUtil() {}

    public static String baseUrl(HttpServletRequest req) {
        String origin = req.getHeader("X-App-Origin");
        if (origin != null && origin.matches("^https?://[^\\s/]+$")) return origin;
        String proto = first(req.getHeader("X-Forwarded-Proto"));
        String host = first(req.getHeader("X-Forwarded-Host"));
        if (host == null) host = req.getHeader("Host");
        if (proto == null) proto = req.getScheme();
        if (host == null) host = req.getServerName() + ":" + req.getServerPort();
        return proto + "://" + host;
    }

    public static String clientIp(HttpServletRequest req) {
        String ip = first(req.getHeader("X-Forwarded-For"));
        if (ip == null) ip = req.getRemoteAddr();
        if (ip == null) return null;
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) return "127.0.0.1";
        if (ip.startsWith("::ffff:")) return ip.substring(7);
        return ip;
    }

    public static String enc(String s) {
        return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
    }

    private static String first(String v) {
        if (v == null || v.isBlank()) return null;
        return v.split(",")[0].trim();
    }
}
