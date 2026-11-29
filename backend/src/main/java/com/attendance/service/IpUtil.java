package com.attendance.service;

public final class IpUtil {
    private IpUtil() {}

    /** Chuyển IPv4 thành số; trả về -1 nếu không hợp lệ. */
    public static long toLong(String ip) {
        if (ip == null) return -1;
        String[] parts = ip.trim().split("\\.");
        if (parts.length != 4) return -1;
        long res = 0;
        try {
            for (String p : parts) {
                int v = Integer.parseInt(p);
                if (v < 0 || v > 255) return -1;
                res = (res << 8) | v;
            }
        } catch (NumberFormatException e) {
            return -1;
        }
        return res;
    }

    public static boolean isValid(String ip) {
        return toLong(ip) >= 0;
    }
}
