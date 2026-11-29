package com.attendance;

import com.attendance.service.PhienDiemDanhService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceLogicTest {

    @Test
    void testHaversineSamePointIsZero() {
        double d = PhienDiemDanhService.haversine(21.028511, 105.804817, 21.028511, 105.804817);
        assertEquals(0.0, d, 0.001);
    }

    @Test
    void testHaversineKnownDistance() {
        // Khoảng 111m cho 0.001 độ vĩ độ
        double d = PhienDiemDanhService.haversine(21.028511, 105.804817, 21.029511, 105.804817);
        assertTrue(d > 100 && d < 125, "Khoảng cách dự kiến ~111m, thực tế: " + d);
    }
}
