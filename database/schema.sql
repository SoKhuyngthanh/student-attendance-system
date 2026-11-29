-- ========================================================
-- HỆ THỐNG ĐIỂM DANH SINH VIÊN - DATABASE SCHEMA
-- MySQL 8.0+
-- ========================================================

DROP DATABASE IF EXISTS attendance_system;
CREATE DATABASE attendance_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE attendance_system;

-- 1. Trường
CREATE TABLE truong (
    ma_truong VARCHAR(20) PRIMARY KEY,
    ten_truong VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Cấu hình trường
CREATE TABLE cau_hinh_truong (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_truong VARCHAR(20) NOT NULL UNIQUE,
    ban_kinh_hop_le_mac_dinh DOUBLE DEFAULT 50.0,
    bien_ban_kinh_cho_phep DOUBLE DEFAULT 20.0,
    nguong_sai_so_dinh_vi_mac_dinh DOUBLE DEFAULT 30.0,
    bien_nguong_sai_so_cho_phep DOUBLE DEFAULT 15.0,
    nguong_lech_toi_da DOUBLE DEFAULT 500.0,
    nguong_phan_tan DOUBLE DEFAULT 25.0,
    nguong_so_ban_ghi_toi_thieu INT DEFAULT 3,
    thoi_han_doi_soat INT DEFAULT 24 COMMENT 'hours',
    thoi_luong_phien_mac_dinh INT DEFAULT 5 COMMENT 'minutes',
    chu_ky_lam_moi_ma INT DEFAULT 15 COMMENT 'seconds',
    FOREIGN KEY (ma_truong) REFERENCES truong(ma_truong)
) ENGINE=InnoDB;

-- 3. Dải IP công cộng
CREATE TABLE dai_ip_cong_cong (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_truong VARCHAR(20) NOT NULL,
    dia_chi_ip_bat_dau VARCHAR(45) NOT NULL,
    dia_chi_ip_ket_thuc VARCHAR(45) NOT NULL,
    FOREIGN KEY (ma_truong) REFERENCES truong(ma_truong)
) ENGINE=InnoDB;

-- 4. Liên kết kích hoạt
CREATE TABLE lien_ket_kich_hoat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_truong VARCHAR(20) NOT NULL,
    gia_tri_token VARCHAR(255) NOT NULL UNIQUE,
    thoi_diem_tao DATETIME NOT NULL,
    thoi_diem_het_han DATETIME NOT NULL,
    da_su_dung BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (ma_truong) REFERENCES truong(ma_truong)
) ENGINE=InnoDB;

-- 5. Người dùng (tất cả vai trò)
CREATE TABLE nguoi_dung (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(100),
    mat_khau VARCHAR(255) NOT NULL,
    ho_ten VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    trang_thai_tai_khoan ENUM('CHUA_KICH_HOAT','DANG_HOAT_DONG','BI_KHOA') DEFAULT 'CHUA_KICH_HOAT',
    vai_tro ENUM('QUAN_TRI_HE_THONG','QUAN_TRI_VIEN','GIANG_VIEN','SINH_VIEN') NOT NULL,
    ma_truong VARCHAR(20),
    email_khoi_phuc VARCHAR(255),
    gioi_tinh VARCHAR(10),
    ngay_sinh DATE,
    ma_so_sinh_vien VARCHAR(50),
    co_dung_mat_khau_mac_dinh BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ma_truong) REFERENCES truong(ma_truong),
    UNIQUE KEY uk_login_school (ten_dang_nhap, ma_truong),
    UNIQUE KEY uk_gv_email (email, vai_tro)
) ENGINE=InnoDB;

CREATE INDEX idx_nguoi_dung_vai_tro ON nguoi_dung(vai_tro);
CREATE INDEX idx_nguoi_dung_truong ON nguoi_dung(ma_truong);
CREATE INDEX idx_nguoi_dung_mssv ON nguoi_dung(ma_so_sinh_vien, ma_truong);

-- 6. Thiết bị
CREATE TABLE thiet_bi (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_fingerprint VARCHAR(500) NOT NULL,
    nguoi_dung_id BIGINT NOT NULL,
    thoi_diem_gan DATETIME NOT NULL,
    FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung(id)
) ENGINE=InnoDB;

CREATE INDEX idx_thiet_bi_fp ON thiet_bi(device_fingerprint);

-- 7. Mã OTP
CREATE TABLE ma_otp (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nguoi_dung_id BIGINT NOT NULL,
    gia_tri VARCHAR(10) NOT NULL,
    muc_dich ENUM('DANG_KY','KHOI_PHUC_MAT_KHAU') NOT NULL,
    thoi_diem_tao DATETIME NOT NULL,
    thoi_diem_het_han DATETIME NOT NULL,
    da_su_dung BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung(id)
) ENGINE=InnoDB;

-- 8. Lần nạp danh sách
CREATE TABLE lan_nap_danh_sach (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quan_tri_vien_id BIGINT NOT NULL,
    ma_truong VARCHAR(20) NOT NULL,
    thoi_diem_nap DATETIME NOT NULL,
    so_dong_thanh_cong INT DEFAULT 0,
    FOREIGN KEY (quan_tri_vien_id) REFERENCES nguoi_dung(id),
    FOREIGN KEY (ma_truong) REFERENCES truong(ma_truong)
) ENGINE=InnoDB;

-- 9. Dòng định danh
CREATE TABLE dong_dinh_danh (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lan_nap_id BIGINT NOT NULL,
    ma_so_sinh_vien VARCHAR(50) NOT NULL,
    ho_ten VARCHAR(255) NOT NULL,
    email_truong VARCHAR(255),
    FOREIGN KEY (lan_nap_id) REFERENCES lan_nap_danh_sach(id)
) ENGINE=InnoDB;

-- 10. Lớp học phần
CREATE TABLE lop_hoc_phan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_lop VARCHAR(50) NOT NULL,
    ten_lop VARCHAR(255) NOT NULL,
    hoc_ky VARCHAR(20) NOT NULL,
    nien_khoa VARCHAR(20) NOT NULL,
    ma_qr_tinh TEXT,
    trang_thai ENUM('DANG_HOAT_DONG','DA_DONG') DEFAULT 'DANG_HOAT_DONG',
    giang_vien_id BIGINT NOT NULL,
    ma_truong VARCHAR(20) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (giang_vien_id) REFERENCES nguoi_dung(id),
    FOREIGN KEY (ma_truong) REFERENCES truong(ma_truong)
) ENGINE=InnoDB;

CREATE INDEX idx_lop_gv ON lop_hoc_phan(giang_vien_id);
CREATE INDEX idx_lop_truong ON lop_hoc_phan(ma_truong);

-- 11. Dòng Whitelist
CREATE TABLE dong_whitelist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lop_hoc_phan_id BIGINT NOT NULL,
    ma_so_sinh_vien VARCHAR(50) NOT NULL,
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan(id),
    UNIQUE KEY uk_whitelist (lop_hoc_phan_id, ma_so_sinh_vien)
) ENGINE=InnoDB;

-- 12. Bản ghi danh (Enrollment)
CREATE TABLE ban_ghi_danh (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sinh_vien_id BIGINT NOT NULL,
    lop_hoc_phan_id BIGINT NOT NULL,
    thoi_diem_lien_ket DATETIME NOT NULL,
    FOREIGN KEY (sinh_vien_id) REFERENCES nguoi_dung(id),
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan(id),
    UNIQUE KEY uk_enrollment (sinh_vien_id, lop_hoc_phan_id)
) ENGINE=InnoDB;

-- 13. Phiên điểm danh
CREATE TABLE phien_diem_danh (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_phien VARCHAR(100) NOT NULL UNIQUE,
    lop_hoc_phan_id BIGINT NOT NULL,
    thoi_gian_dem_nguoc INT NOT NULL COMMENT 'seconds',
    tam_diem_vi_do DOUBLE,
    tam_diem_kinh_do DOUBLE,
    nguon_tam_diem ENUM('BAN_DO_SO','GPS_DIEN_THOAI'),
    ban_kinh DOUBLE,
    nguong_sai_so DOUBLE,
    trang_thai ENUM('DANG_MO','DANG_DOI_SOAT','DA_CHOT') DEFAULT 'DANG_MO',
    thoi_diem_mo DATETIME NOT NULL,
    thoi_diem_dong DATETIME,
    thoi_diem_chot DATETIME,
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan(id)
) ENGINE=InnoDB;

-- 14. Mã xác thực động
CREATE TABLE ma_xac_thuc_dong (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phien_id BIGINT NOT NULL,
    gia_tri VARCHAR(255) NOT NULL,
    loai_ma ENUM('QR_CODE','PIN') NOT NULL,
    thoi_diem_tao DATETIME NOT NULL,
    thoi_diem_het_han DATETIME NOT NULL,
    FOREIGN KEY (phien_id) REFERENCES phien_diem_danh(id)
) ENGINE=InnoDB;

CREATE INDEX idx_ma_xac_thuc ON ma_xac_thuc_dong(gia_tri, loai_ma);

-- 15. Bản ghi điểm danh
CREATE TABLE ban_ghi_diem_danh (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phien_id BIGINT NOT NULL,
    sinh_vien_id BIGINT NOT NULL,
    trang_thai ENUM('CHO_DOI_CHIEU','CHO_DUYET','CO_MAT','VANG_MAT') NOT NULL,
    co_canh_bao BOOLEAN DEFAULT FALSE,
    loai_canh_bao VARCHAR(255),
    toa_do_vi_do DOUBLE,
    toa_do_kinh_do DOUBLE,
    sai_so_dinh_vi DOUBLE,
    dia_chi_ip VARCHAR(45),
    device_fingerprint VARCHAR(500),
    thoi_diem_quet DATETIME NOT NULL,
    nguoi_chinh_sua VARCHAR(100),
    thoi_diem_chinh_sua DATETIME,
    dau_hieu VARCHAR(500),
    FOREIGN KEY (phien_id) REFERENCES phien_diem_danh(id),
    FOREIGN KEY (sinh_vien_id) REFERENCES nguoi_dung(id),
    UNIQUE KEY uk_phien_sv (phien_id, sinh_vien_id)
) ENGINE=InnoDB;

CREATE INDEX idx_ban_ghi_trang_thai ON ban_ghi_diem_danh(phien_id, trang_thai);
CREATE INDEX idx_ban_ghi_fp ON ban_ghi_diem_danh(device_fingerprint);

-- 16. Mẫu báo cáo
CREATE TABLE mau_bao_cao (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    giang_vien_id BIGINT NOT NULL,
    ten_mau VARCHAR(255) NOT NULL,
    dong_bat_dau_du_lieu INT NOT NULL,
    cot_mssv VARCHAR(10) NOT NULL,
    cot_diem_danh_dau_tien VARCHAR(10) NOT NULL,
    ky_hieu_co_mat VARCHAR(10) NOT NULL,
    FOREIGN KEY (giang_vien_id) REFERENCES nguoi_dung(id)
) ENGINE=InnoDB;

-- 17. Báo cáo xuất
CREATE TABLE bao_cao_xuat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mau_bao_cao_id BIGINT NOT NULL,
    lop_hoc_phan_id BIGINT NOT NULL,
    thoi_diem_xuat DATETIME NOT NULL,
    duong_dan_file VARCHAR(500),
    FOREIGN KEY (mau_bao_cao_id) REFERENCES mau_bao_cao(id),
    FOREIGN KEY (lop_hoc_phan_id) REFERENCES lop_hoc_phan(id)
) ENGINE=InnoDB;

-- ========================================================
-- DỮ LIỆU KHỞI TẠO
-- ========================================================

-- Tài khoản Quản trị hệ thống (password: admin123 - BCrypt)
INSERT INTO nguoi_dung (ten_dang_nhap, mat_khau, ho_ten, email, trang_thai_tai_khoan, vai_tro)
VALUES ('sysadmin', '$2a$10$eUtfPuo.0Zacux.wNImm5.9uxg81yZkiMb.NOh7vCzci06Vy3/Yj2', 'Quản trị hệ thống', 'sysadmin@system.local', 'DANG_HOAT_DONG', 'QUAN_TRI_HE_THONG');

-- Khởi tạo sẵn 3 trường: UED, DTU, NEU
INSERT INTO truong (ma_truong, ten_truong) VALUES
('UED', 'Trường Đại học Sư phạm - Đại học Đà Nẵng'),
('DTU', 'Trường Đại học Duy Tân'),
('NEU', 'Trường Đại học Kinh tế');

INSERT INTO cau_hinh_truong (ma_truong) VALUES ('UED'), ('DTU'), ('NEU');

-- Admin UED kích hoạt sẵn để demo ngay (password: admin123); DTU & NEU để chờ kích hoạt lần đầu
INSERT INTO nguoi_dung (ten_dang_nhap, mat_khau, ho_ten, email, email_khoi_phuc, trang_thai_tai_khoan, vai_tro, ma_truong) VALUES
('admin', '$2a$10$eUtfPuo.0Zacux.wNImm5.9uxg81yZkiMb.NOh7vCzci06Vy3/Yj2', 'Quản trị viên ĐH Sư phạm (UED)', 'admin@ued.udn.vn', 'admin@ued.udn.vn', 'DANG_HOAT_DONG', 'QUAN_TRI_VIEN', 'UED'),
('admin', '$2a$10$eUtfPuo.0Zacux.wNImm5.9uxg81yZkiMb.NOh7vCzci06Vy3/Yj2', 'Quản trị viên DTU', 'admin@dtu.edu.vn', 'admin@dtu.edu.vn', 'CHUA_KICH_HOAT', 'QUAN_TRI_VIEN', 'DTU'),
('admin', '$2a$10$eUtfPuo.0Zacux.wNImm5.9uxg81yZkiMb.NOh7vCzci06Vy3/Yj2', 'Quản trị viên NEU', 'admin@neu.edu.vn', 'admin@neu.edu.vn', 'CHUA_KICH_HOAT', 'QUAN_TRI_VIEN', 'NEU');

INSERT INTO lien_ket_kich_hoat (ma_truong, gia_tri_token, thoi_diem_tao, thoi_diem_het_han, da_su_dung) VALUES
('UED', 'activate-ued', NOW(), DATE_ADD(NOW(), INTERVAL 24 HOUR), TRUE),
('DTU', 'activate-dtu', NOW(), DATE_ADD(NOW(), INTERVAL 24 HOUR), FALSE),
('NEU', 'activate-neu', NOW(), DATE_ADD(NOW(), INTERVAL 24 HOUR), FALSE);
