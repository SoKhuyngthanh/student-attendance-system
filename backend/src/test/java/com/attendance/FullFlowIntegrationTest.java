package com.attendance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
class FullFlowIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper mapper;

    private HttpHeaders bearer(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set("X-App-Origin", "https://demo-class.ngrok-free.app");
        return h;
    }

    @Test
    void testEndToEndRealDemoFlow() throws Exception {
        // 1. QT Hệ thống đăng nhập & kiểm tra 3 trường khởi tạo sẵn (UED, DTU, NEU)
        JsonNode sysLogin = postJson("/api/auth/login", Map.of(
                "vaiTro", "QUAN_TRI_HE_THONG", "tenDangNhap", "sysadmin", "matKhau", "admin123"), null);
        assertTrue(sysLogin.get("success").asBoolean());
        String sysToken = sysLogin.at("/data/token").asText();

        JsonNode schools = getJson("/api/admin/truong", sysToken);
        assertTrue(schools.get("data").size() >= 3);

        // 2. Kiểm tra kích hoạt Admin một lần trên DTU (activate-dtu), còn Admin UED đã kích hoạt sẵn (admin123)
        JsonNode actRes = postJson("/api/auth/activate-admin", Map.of(
                "token", "activate-dtu", "newPassword", "dtuadmin123"), null);
        assertTrue(actRes.get("success").asBoolean());

        // 3. Admin UED đăng nhập sẵn bằng admin / admin123, thêm dải IP và cấp tài khoản hàng loạt cho 4 Sinh viên
        JsonNode adminLogin = postJson("/api/auth/login", Map.of(
                "vaiTro", "QUAN_TRI_VIEN", "maTruong", "UED", "tenDangNhap", "admin", "matKhau", "admin123"), null);
        assertTrue(adminLogin.get("success").asBoolean());
        String adminToken = adminLogin.at("/data/token").asText();

        assertTrue(postJson("/api/admin/dai-ip/UED", Map.of(
                "diaChiIPBatDau", "113.160.0.1", "diaChiIPKetThuc", "113.160.255.255"), adminToken).get("success").asBoolean());

        JsonNode batchRes = postJson("/api/admin/cap-tai-khoan-json/UED", List.of(
                Map.of("mssv", "3110102001", "hoTen", "Nguyễn Văn An", "email", "an@ued.udn.vn"),
                Map.of("mssv", "3110102002", "hoTen", "Trần Thị Bình", "email", "binh@ued.udn.vn"),
                Map.of("mssv", "3110102003", "hoTen", "Lê Hoàng Cường", "email", "cuong@ued.udn.vn"),
                Map.of("mssv", "3110102004", "hoTen", "Phạm Minh Dung", "email", "dung@ued.udn.vn")
        ), adminToken);
        assertEquals(4, batchRes.at("/data/thanhCong").asInt());

        // 4. Giảng viên đăng ký, kích hoạt OTP, đăng nhập & tạo lớp học phần
        JsonNode regGv = postJson("/api/auth/register", Map.of(
                "hoTen", "TS. Trần Văn Khoa", "gioiTinh", "Nam", "ngaySinh", "1985-05-15",
                "email", "khoa.tv@gmail.com", "matKhau", "gv123456"), null);
        assertTrue(regGv.get("success").asBoolean());
        String otp = regGv.at("/data/demoOtp").asText();

        assertTrue(postJson("/api/auth/verify-otp", Map.of("email", "khoa.tv@gmail.com", "otp", otp), null).get("success").asBoolean());

        JsonNode gvLogin = postJson("/api/auth/login", Map.of(
                "vaiTro", "GIANG_VIEN", "tenDangNhap", "khoa.tv@gmail.com", "matKhau", "gv123456"), null);
        String gvToken = gvLogin.at("/data/token").asText();

        HttpHeaders formHeaders = new HttpHeaders();
        formHeaders.setBearerAuth(gvToken);
        formHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        formHeaders.set("X-App-Origin", "https://demo-class.ngrok-free.app");
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("maLop", "COMP1303_01");
        form.add("tenLop", "Công nghệ Phần mềm");
        form.add("maTruong", "UED");
        form.add("hocKy", "HK1");
        form.add("nienKhoa", "2026-2027");
        form.add("mssvText", "3110102001, 3110102002, 3110102003, 3110102004");

        ResponseEntity<String> createClassResp = rest.postForEntity("/api/lop/tao", new HttpEntity<>(form, formHeaders), String.class);
        JsonNode classJson = mapper.readTree(createClassResp.getBody());
        assertTrue(classJson.get("success").asBoolean());
        long lopId = classJson.at("/data/lop/id").asLong();
        String staticQrUrl = classJson.at("/data/qrUrl").asText();
        assertTrue(staticQrUrl.startsWith("https://demo-class.ngrok-free.app/pages/student.html?joinClass="));

        // 5. Mở phiên điểm danh với nguồn BAN_DO_SO
        JsonNode openSession = postJson("/api/phien/mo/" + lopId, Map.of(
                "thoiGianDemNguoc", 300,
                "tamDiemViDo", 16.060000,
                "tamDiemKinhDo", 108.159800,
                "nguonTamDiem", "BAN_DO_SO",
                "banKinh", 50.0,
                "nguongSaiSo", 30.0
        ), gvToken);
        assertTrue(openSession.get("success").asBoolean());
        long phienId = openSession.at("/data/phien/id").asLong();
        String dynamicQrUrl = openSession.at("/data/codes/qrUrl").asText();
        String pin = openSession.at("/data/codes/pin").asText();
        assertTrue(dynamicQrUrl.contains("checkinQr="));
        assertEquals(6, pin.length());

        // 6. Sinh viên 1 quét URL Dynamic QR ngay trong bán kính -> Có mặt
        String sv1Token = loginStudent("3110102001");
        assertTrue(postJson("/api/lop/truy-cap-qr", Map.of("maQRTinh", staticQrUrl), sv1Token).get("success").asBoolean());

        JsonNode att1 = postJson("/api/phien/diem-danh", Map.of(
                "maXacThuc", dynamicQrUrl, "loaiMa", "QR_CODE", "deviceFingerprint", "FP-SV1",
                "viDo", 16.060050, "kinhDo", 108.159820, "saiSoDinhVi", 15.0, "diaChiIP", "113.160.10.20"
        ), sv1Token);
        assertEquals("Thành công", att1.at("/data/ketQua").asText());

        // 7. Sinh viên 2, 3, 4 nhập mã PIN ở cụm chặt cách tâm ~90m -> Chờ đối chiếu, đóng phiên tự dịch tâm điểm -> Có mặt
        double[][] clusterCoords = {
                {16.060800, 108.159810},
                {16.060820, 108.159800},
                {16.060810, 108.159820}
        };
        String[] mssvs = {"3110102002", "3110102003", "3110102004"};
        for (int i = 0; i < 3; i++) {
            String svTok = loginStudent(mssvs[i]);
            JsonNode att = postJson("/api/phien/diem-danh", Map.of(
                    "maXacThuc", pin, "loaiMa", "PIN", "deviceFingerprint", "FP-SV-" + (i + 2),
                    "viDo", clusterCoords[i][0], "kinhDo", clusterCoords[i][1], "saiSoDinhVi", 12.0, "diaChiIP", "113.160.10.25"
            ), svTok);
            assertEquals("Đã ghi nhận – chờ đối chiếu", att.at("/data/ketQua").asText());
        }

        // 8. Đóng phiên -> Chốt kết quả -> cả 4 SV đều Có mặt
        assertTrue(postJson("/api/phien/dong/" + phienId, Map.of(), gvToken).get("success").asBoolean());
        JsonNode finalizeRes = postJson("/api/phien/chot/" + phienId, Map.of(), gvToken);
        assertEquals(4, finalizeRes.at("/data/coMat").asInt());
        assertEquals(0, finalizeRes.at("/data/vangMat").asInt());

        // 9. Xuất báo cáo Excel
        MultiValueMap<String, Object> expForm = new LinkedMultiValueMap<>();
        expForm.add("tenMau", "Mẫu chuẩn UED");
        expForm.add("dongBatDauDuLieu", "2");
        expForm.add("cotMSSV", "A");
        expForm.add("cotDiemDanhDauTien", "C");
        expForm.add("kyHieuCoMat", "X");
        ResponseEntity<byte[]> excelResp = rest.postForEntity("/api/lop/" + lopId + "/xuat-bao-cao",
                new HttpEntity<>(expForm, formHeaders), byte[].class);
        assertEquals(HttpStatus.OK, excelResp.getStatusCode());
        assertNotNull(excelResp.getBody());
        assertTrue(excelResp.getBody().length > 1000);
    }

    private String loginStudent(String mssv) throws Exception {
        JsonNode login = postJson("/api/auth/login", Map.of(
                "vaiTro", "SINH_VIEN", "maTruong", "UED", "tenDangNhap", mssv, "matKhau", "123456"), null);
        assertTrue(login.get("success").asBoolean());
        return login.at("/data/token").asText();
    }

    private JsonNode postJson(String url, Object body, String token) throws Exception {
        HttpHeaders h = token != null ? bearer(token) : new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set("X-App-Origin", "https://demo-class.ngrok-free.app");
        ResponseEntity<String> r = rest.postForEntity(url, new HttpEntity<>(body, h), String.class);
        return mapper.readTree(r.getBody());
    }

    private JsonNode getJson(String url, String token) throws Exception {
        ResponseEntity<String> r = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(bearer(token)), String.class);
        return mapper.readTree(r.getBody());
    }
}
