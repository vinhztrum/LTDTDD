-- ============================================================================
-- HỆ THỐNG QUẢN LÝ NHÀ TRỌ THÔNG MINH - NHÀ TRỌ XANH (NHÓM 9 - DTDD)
-- File: 01_schema_mysql.sql (Chuẩn MySQL 8.0+ / MariaDB 10.5+ / XAMPP)
-- Mô tả: Tạo CSDL, các bảng dữ liệu, khóa ngoại, chỉ mục & dữ liệu mẫu (Seed)
-- ============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `nha_tro_xanh_db`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `nha_tro_xanh_db`;

-- ----------------------------------------------------------------------------
-- 1. BẢNG NGƯỜI DÙNG & PHÂN QUYỀN (users)
-- Vai trò: ADMIN (Quản trị viên), CHU_TRO (Chủ trọ), KHACH_THUE (Khách thuê)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
    `id` VARCHAR(20) NOT NULL,
    `full_name` VARCHAR(120) NOT NULL,
    `email` VARCHAR(150) NOT NULL,
    `phone` VARCHAR(25) NOT NULL,
    `password_hash` VARCHAR(255) NOT NULL,
    `role` ENUM('ADMIN', 'CHU_TRO', 'KHACH_THUE') NOT NULL DEFAULT 'KHACH_THUE',
    `is_active` TINYINT(1) NOT NULL DEFAULT 1,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_email` (`email`),
    KEY `idx_users_role` (`role`),
    KEY `idx_users_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. BẢNG CƠ SỞ / KHU NHÀ TRỌ (properties)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `properties`;
CREATE TABLE `properties` (
    `id` VARCHAR(20) NOT NULL,
    `name` VARCHAR(150) NOT NULL,
    `address` VARCHAR(255) NOT NULL,
    `owner_id` VARCHAR(20) NOT NULL,
    `electric_price` BIGINT NOT NULL DEFAULT 3500 COMMENT 'Đơn giá điện (VNĐ/kWh)',
    `water_price` BIGINT NOT NULL DEFAULT 20000 COMMENT 'Đơn giá nước (VNĐ/m3)',
    `service_fee` BIGINT NOT NULL DEFAULT 150000 COMMENT 'Phí dịch vụ rác, wifi, vệ sinh (VNĐ/tháng)',
    `bank_name` VARCHAR(80) DEFAULT 'Vietcombank',
    `bank_account` VARCHAR(40) DEFAULT '0123 456 789',
    `bank_holder` VARCHAR(120) DEFAULT 'TRAN VAN MINH',
    `is_active` TINYINT(1) NOT NULL DEFAULT 1,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `fk_properties_owner` (`owner_id`),
    CONSTRAINT `fk_properties_owner` FOREIGN KEY (`owner_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. BẢNG PHÒNG TRỌ (rooms)
-- Trạng thái: PAID (Đã đóng), PENDING (Chờ đóng), OVERDUE (Quá hạn), EMPTY (Trống)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `rooms`;
CREATE TABLE `rooms` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `property_id` VARCHAR(20) NOT NULL DEFAULT 'NT001',
    `room_number` VARCHAR(15) NOT NULL,
    `room_code` VARCHAR(20) NOT NULL COMMENT 'Mã đăng nhập dành cho khách thuê (VD: SP203)',
    `floor` INT NOT NULL DEFAULT 1,
    `room_rent` BIGINT NOT NULL DEFAULT 2000000 COMMENT 'Giá thuê phòng (VNĐ/tháng)',
    `deposit_amount` BIGINT NOT NULL DEFAULT 2000000 COMMENT 'Tiền đặt cọc (VNĐ)',
    `status` ENUM('PAID', 'PENDING', 'OVERDUE', 'EMPTY') NOT NULL DEFAULT 'EMPTY',
    `status_note` VARCHAR(100) DEFAULT 'Trống',
    `max_occupants` INT NOT NULL DEFAULT 3,
    `green_score` INT NOT NULL DEFAULT 80 COMMENT 'Điểm xếp hạng Phòng Xanh tiết kiệm điện nước',
    `saving_percent` INT NOT NULL DEFAULT 0 COMMENT 'Phần trăm tiết kiệm năng lượng so với trung bình',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_property_room` (`property_id`, `room_number`),
    UNIQUE KEY `uk_room_code` (`room_code`),
    CONSTRAINT `fk_rooms_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. BẢNG HỒ SƠ KHÁCH THUÊ & HỢP ĐỒNG (tenants_contracts)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `tenants_contracts`;
CREATE TABLE `tenants_contracts` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `room_id` INT NOT NULL,
    `user_id` VARCHAR(20) DEFAULT NULL,
    `tenant_name` VARCHAR(120) NOT NULL,
    `tenant_phone` VARCHAR(25) NOT NULL,
    `tenant_cccd` VARCHAR(30) NOT NULL,
    `hometown` VARCHAR(120) DEFAULT NULL,
    `occupants` INT NOT NULL DEFAULT 1,
    `vehicle_plate` VARCHAR(40) DEFAULT NULL,
    `move_in_date` VARCHAR(20) NOT NULL,
    `contract_period` VARCHAR(50) NOT NULL,
    `contract_status` ENUM('ACTIVE', 'ENDED', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `fk_contracts_room` (`room_id`),
    KEY `fk_contracts_user` (`user_id`),
    CONSTRAINT `fk_contracts_room` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_contracts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. BẢNG GHI CHỈ SỐ ĐIỆN NƯỚC HÀNG THÁNG & AI OCR (meter_readings)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `meter_readings`;
CREATE TABLE `meter_readings` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `room_id` INT NOT NULL,
    `billing_month` VARCHAR(10) NOT NULL COMMENT 'Định dạng MM/YYYY (VD: 10/2026)',
    `electric_old` INT NOT NULL DEFAULT 0,
    `electric_new` INT NOT NULL DEFAULT 0,
    `water_old` INT NOT NULL DEFAULT 0,
    `water_new` INT NOT NULL DEFAULT 0,
    `photo_captured` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '1 = Đã chụp và quét bằng AI Camera',
    `photo_url` VARCHAR(255) DEFAULT NULL,
    `recorded_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_meter_room_month` (`room_id`, `billing_month`),
    CONSTRAINT `fk_meter_room` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. BẢNG HÓA ĐƠN & THANH TOÁN (invoices)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `invoices`;
CREATE TABLE `invoices` (
    `id` VARCHAR(25) NOT NULL,
    `room_id` INT NOT NULL,
    `billing_month` VARCHAR(10) NOT NULL,
    `room_rent` BIGINT NOT NULL,
    `electric_used` INT NOT NULL DEFAULT 0,
    `electric_amount` BIGINT NOT NULL DEFAULT 0,
    `water_used` INT NOT NULL DEFAULT 0,
    `water_amount` BIGINT NOT NULL DEFAULT 0,
    `service_fee` BIGINT NOT NULL DEFAULT 150000,
    `total_amount` BIGINT NOT NULL,
    `payment_status` ENUM('PAID', 'PENDING', 'OVERDUE') NOT NULL DEFAULT 'PENDING',
    `due_date` VARCHAR(20) DEFAULT '05/10/2026',
    `paid_at` DATETIME DEFAULT NULL,
    `payment_method` VARCHAR(50) DEFAULT 'VietQR Chuyển khoản',
    `qr_transfer_note` VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `fk_invoices_room` (`room_id`),
    KEY `idx_invoices_status` (`payment_status`),
    CONSTRAINT `fk_invoices_room` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. BẢNG YÊU CẦU BẢO TRÌ & SỬA CHỮA (maintenance_requests)
-- Trạng thái: URGENT (Khẩn cấp), NEW (Mới gửi), FIXING (Đang sửa), DONE (Hoàn thành)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `maintenance_requests`;
CREATE TABLE `maintenance_requests` (
    `id` VARCHAR(20) NOT NULL,
    `room_id` INT NOT NULL,
    `title` VARCHAR(150) NOT NULL,
    `description` TEXT NOT NULL,
    `category` VARCHAR(60) NOT NULL DEFAULT 'Điện nước',
    `status` ENUM('URGENT', 'NEW', 'FIXING', 'DONE') NOT NULL DEFAULT 'NEW',
    `has_photo` TINYINT(1) NOT NULL DEFAULT 0,
    `repair_cost` BIGINT NOT NULL DEFAULT 0,
    `date_sent` VARCHAR(20) NOT NULL,
    `resolved_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `fk_maint_room` (`room_id`),
    CONSTRAINT `fk_maint_room` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. BẢNG TỦ NHẬN HÀNG THÔNG MINH QR (parcels)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `parcels`;
CREATE TABLE `parcels` (
    `id` VARCHAR(20) NOT NULL,
    `room_id` INT NOT NULL,
    `carrier` VARCHAR(80) NOT NULL,
    `product_name` VARCHAR(150) NOT NULL,
    `recipient_name` VARCHAR(120) NOT NULL,
    `shelf_location` VARCHAR(40) NOT NULL,
    `qr_token` VARCHAR(100) NOT NULL,
    `arrived_time` VARCHAR(40) NOT NULL,
    `status` ENUM('WAITING', 'DELIVERED') NOT NULL DEFAULT 'WAITING',
    PRIMARY KEY (`id`),
    KEY `fk_parcels_room` (`room_id`),
    CONSTRAINT `fk_parcels_room` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. BẢNG KIỂM KÊ TÀI SẢN & BÀN GIAO NỘI THẤT PHÒNG (room_assets)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `room_assets`;
CREATE TABLE `room_assets` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `room_id` INT NOT NULL,
    `asset_name` VARCHAR(100) NOT NULL,
    `quantity_label` VARCHAR(30) NOT NULL,
    `condition_status` ENUM('Tốt', 'Cần sửa', 'Hư hỏng') NOT NULL DEFAULT 'Tốt',
    `note` VARCHAR(255) DEFAULT 'Hoạt động bình thường',
    `tenant_confirmed` TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`id`),
    KEY `fk_assets_room` (`room_id`),
    CONSTRAINT `fk_assets_room` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 10. BẢNG NHẬT KÝ HOẠT ĐỘNG QUẢN TRỊ - AUDIT LOG (audit_logs)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `audit_logs`;
CREATE TABLE `audit_logs` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `actor_id` VARCHAR(20) DEFAULT 'U001',
    `action_type` VARCHAR(60) NOT NULL,
    `message` VARCHAR(255) NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `fk_audit_actor` (`actor_id`),
    CONSTRAINT `fk_audit_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DỮ LIỆU MẪU (SEED DATA) ĐỒNG BỘ 100% VỚI ỨNG DỤNG ANDROID & WEB ADMIN
-- ============================================================================

-- 1. Tài khoản hệ thống (Mật khẩu demo Admin: Admin@123)
INSERT INTO `users` (`id`, `full_name`, `email`, `phone`, `password_hash`, `role`, `is_active`) VALUES
('U001', 'Quản trị viên',         'admin@nhatroxanh.vn', '0900000000', '$2y$10$DemoAdminHashNhaTroXanhAdmin123',   'ADMIN',      1),
('U002', 'Trần Văn Minh',         'minh@gmail.com',      '0912345678', '$2y$10$DemoLandlordHashTranVanMinh123',    'CHU_TRO',    1),
('U003', 'Phạm Trần Thanh Vinh',  'vinh@gmail.com',      '0930123456', '$2y$10$DemoTenantHashThanhVinhSP203',      'KHACH_THUE', 1),
('U004', 'Nguyễn Văn An',         'an.nguyen@gmail.com', '0905112233', '$2y$10$DemoTenantHashNguyenVanAnSP101',    'KHACH_THUE', 1),
('U005', 'Trần Thị Mai',          'mai.tran@gmail.com',  '0914223344', '$2y$10$DemoTenantHashTranThiMaiSP105',     'KHACH_THUE', 1),
('U006', 'Lê Quang Minh',         'qminh.le@gmail.com',  '0944778899', '$2y$10$DemoTenantHashLeQuangMinhSP302',    'KHACH_THUE', 1);

-- 2. Cơ sở nhà trọ
INSERT INTO `properties` (`id`, `name`, `address`, `owner_id`, `electric_price`, `water_price`, `service_fee`, `bank_name`, `bank_account`, `bank_holder`, `is_active`) VALUES
('NT001', 'Nhà Trọ Xanh - Cơ sở Hải Châu', '48 Cao Thắng, Quận Hải Châu, TP. Đà Nẵng', 'U002', 3500, 20000, 150000, 'Vietcombank', '0123 456 789', 'TRAN VAN MINH', 1);

-- 3. Danh sách 10 phòng trọ (Tầng 1, 2, 3)
INSERT INTO `rooms` (`id`, `property_id`, `room_number`, `room_code`, `floor`, `room_rent`, `deposit_amount`, `status`, `status_note`, `green_score`, `saving_percent`) VALUES
(1,  'NT001', '101', 'SP101', 1, 2000000, 2000000, 'PAID',    'Đã đóng',        74, 7),
(2,  'NT001', '102', 'SP102', 1, 2000000, 2000000, 'PAID',    'Đã đóng',        82, 10),
(3,  'NT001', '105', 'SP105', 1, 1900000, 1900000, 'PENDING', 'Hạn ngày 05/10', 91, 15),
(4,  'NT001', '201', 'SP201', 2, 2200000, 2200000, 'PAID',    'Đã đóng',        79, 9),
(5,  'NT001', '202', 'SP202', 2, 2200000, 2200000, 'EMPTY',   'Trống',          80, 0),
(6,  'NT001', '203', 'SP203', 2, 2200000, 2200000, 'OVERDUE', 'Quá hạn 4 ngày', 96, 18),
(7,  'NT001', '204', 'SP204', 2, 2200000, 2200000, 'PAID',    'Đã đóng',        85, 11),
(8,  'NT001', '301', 'SP301', 3, 2100000, 2100000, 'PAID',    'Đã đóng',        88, 13),
(9,  'NT001', '302', 'SP302', 3, 2050000, 2050000, 'PENDING', 'Hạn ngày 05/10', 87, 12),
(10, 'NT001', '303', 'SP303', 3, 2100000, 2100000, 'EMPTY',   'Trống',          80, 0);

-- 4. Hồ sơ khách thuê & hợp đồng đang hiệu lực (8 phòng đang có khách)
INSERT INTO `tenants_contracts` (`room_id`, `user_id`, `tenant_name`, `tenant_phone`, `tenant_cccd`, `hometown`, `occupants`, `vehicle_plate`, `move_in_date`, `contract_period`, `contract_status`) VALUES
(1, 'U004', 'Nguyễn Văn An',        '0905 112 233', '048019991120', 'Đà Nẵng',    2, '43C1 – 456.78', '01/2025', '01/2025 – 01/2027', 'ACTIVE'),
(2, NULL,   'Hoàng Thị Bích',       '0988 334 455', '038120009901', 'Thanh Hóa',  1, '36B1 – 221.09', '06/2025', '06/2025 – 06/2027', 'ACTIVE'),
(3, 'U005', 'Trần Thị Mai',         '0914 223 344', '036120014412', 'Nam Định',   2, '18B2 – 889.12', '04/2025', '04/2025 – 04/2027', 'ACTIVE'),
(4, NULL,   'Đặng Quốc Khánh',      '0935 667 788', '052019983319', 'Bình Định',  2, '77L1 – 554.32', '02/2025', '02/2025 – 02/2027', 'ACTIVE'),
(6, 'U003', 'Phạm Trần Thanh Vinh', '0930 123 456', '034020038821', 'Quảng Ngãi', 2, '29B1 – 123.45', '03/2025', '03/2025 – 03/2027', 'ACTIVE'),
(7, NULL,   'Võ Minh Tuấn',         '0977 889 900', '049019997712', 'Quảng Nam',  2, '92D1 – 334.56', '05/2025', '05/2025 – 05/2027', 'ACTIVE'),
(8, NULL,   'Phan Thanh Tùng',      '0966 554 433', '040020016654', 'Nghệ An',    1, '37B2 – 912.34', '03/2025', '03/2025 – 03/2027', 'ACTIVE'),
(9, 'U006', 'Lê Quang Minh',        '0944 778 899', '001020005523', 'Hà Nội',     2, '29E1 – 778.90', '02/2025', '02/2025 – 02/2027', 'ACTIVE');

-- 5. Chỉ số điện nước kỳ tháng 10/2026
INSERT INTO `meter_readings` (`room_id`, `billing_month`, `electric_old`, `electric_new`, `water_old`, `water_new`, `photo_captured`) VALUES
(1,  '10/2026', 1120, 1190, 50, 53, 1),
(2,  '10/2026',  980, 1040, 41, 44, 1),
(3,  '10/2026', 1200, 1280, 60, 64, 1),
(4,  '10/2026', 1310, 1380, 72, 76, 1),
(5,  '10/2026',  850,  850, 30, 30, 0),
(6,  '10/2026', 1400, 1486, 80, 84, 1),
(7,  '10/2026', 1482, 1568, 96, 100, 1),
(8,  '10/2026',  740,  800, 28, 31, 1),
(9,  '10/2026', 1100, 1190, 48, 52, 1),
(10, '10/2026',  500,  500, 20, 20, 0);

-- 6. Hóa đơn tháng 10/2026 (Đơn giá: Điện 3.500đ/kWh, Nước 20.000đ/m3, Dịch vụ 150.000đ)
INSERT INTO `invoices` (`id`, `room_id`, `billing_month`, `room_rent`, `electric_used`, `electric_amount`, `water_used`, `water_amount`, `service_fee`, `total_amount`, `payment_status`, `due_date`, `paid_at`, `qr_transfer_note`) VALUES
('INV-202610-101', 1, '10/2026', 2000000, 70, 245000, 3, 60000, 150000, 2455000, 'PAID',    '05/10/2026', '2026-10-03 09:15:00', 'P101 T10'),
('INV-202610-102', 2, '10/2026', 2000000, 60, 210000, 3, 60000, 150000, 2420000, 'PAID',    '05/10/2026', '2026-10-04 14:22:00', 'P102 T10'),
('INV-202610-105', 3, '10/2026', 1900000, 80, 280000, 4, 80000, 150000, 2410000, 'PENDING', '05/10/2026', NULL,                  'P105 T10'),
('INV-202610-201', 4, '10/2026', 2200000, 70, 245000, 4, 80000, 150000, 2675000, 'PAID',    '05/10/2026', '2026-10-02 18:40:00', 'P201 T10'),
('INV-202610-203', 6, '10/2026', 2200000, 86, 301000, 4, 80000, 150000, 2731000, 'OVERDUE', '05/10/2026', NULL,                  'P203 T10'),
('INV-202610-204', 7, '10/2026', 2200000, 86, 301000, 4, 80000, 150000, 2731000, 'PAID',    '05/10/2026', '2026-10-04 20:05:00', 'P204 T10'),
('INV-202610-301', 8, '10/2026', 2100000, 60, 210000, 3, 60000, 150000, 2520000, 'PAID',    '05/10/2026', '2026-10-03 11:10:00', 'P301 T10'),
('INV-202610-302', 9, '10/2026', 2050000, 90, 315000, 4, 80000, 150000, 2595000, 'PENDING', '05/10/2026', NULL,                  'P302 T10');

-- 7. Yêu cầu bảo trì & sửa chữa
INSERT INTO `maintenance_requests` (`id`, `room_id`, `title`, `description`, `category`, `status`, `has_photo`, `repair_cost`, `date_sent`) VALUES
('M001', 6, 'Máy lạnh không mát', 'Khách báo hôm qua, đã 2 ngày chưa xử lý.',       'Điện lạnh', 'URGENT', 1,      0, '03/10'),
('M002', 3, 'Vòi nước rỉ',        'Vòi lavabo nhỏ giọt, cần thay ron cao su.',      'Điện nước', 'NEW',    0,      0, '04/10'),
('M003', 9, 'Đèn hành lang',      'Thợ điện hẹn sáng mai 8:00 kiểm tra bóng LED.',  'Điện nước', 'FIXING', 0,      0, '02/10'),
('M004', 4, 'Khóa cửa',           'Đã thay ổ khóa mới cho phòng, chi phí 180.000đ.', 'Khóa cửa',  'DONE',   0, 180000, '28/09');

-- 8. Tủ bưu kiện thông minh QR
INSERT INTO `parcels` (`id`, `room_id`, `carrier`, `product_name`, `recipient_name`, `shelf_location`, `qr_token`, `arrived_time`, `status`) VALUES
('PKG-1025', 6, 'Shopee Express',      'Tai nghe Bluetooth',       'Phạm Trần Thanh Vinh', 'Kệ A2',   'NTX-QR-PKG-1025-P203', '18/11 · 09:20', 'WAITING'),
('PKG-1026', 3, 'Giao Hàng Nhanh',     'Sách và dụng cụ học tập',  'Trần Thị Mai',         'Kệ B1',   'NTX-QR-PKG-1026-P105', '18/11 · 11:45', 'WAITING'),
('PKG-1027', 9, 'J&T Express',         'Áo khoác mùa đông',        'Lê Quang Minh',        'Kệ A1',   'NTX-QR-PKG-1027-P302', '19/11 · 08:15', 'WAITING'),
('PKG-1028', 4, 'Viettel Post',        'Đồ gia dụng',              'Đặng Quốc Khánh',      'Đã giao', 'NTX-QR-PKG-1028-P201', '16/11 · 14:30', 'DELIVERED'),
('PKG-1029', 1, 'Giao Hàng Tiết Kiệm', 'Phụ kiện điện thoại',      'Nguyễn Văn An',        'Đã giao', 'NTX-QR-PKG-1029-P101', '15/11 · 10:00', 'DELIVERED');

-- 9. Danh mục tài sản bàn giao phòng mẫu (Phòng 203 - 8 hạng mục tiêu chuẩn)
INSERT INTO `room_assets` (`room_id`, `asset_name`, `quantity_label`, `condition_status`, `note`, `tenant_confirmed`) VALUES
(6, 'Giường gỗ',  '1 chiếc', 'Tốt',     'Khung gỗ tự nhiên chắc chắn',   1),
(6, 'Tủ quần áo', '1 chiếc', 'Tốt',     'Tủ 2 cánh có gương',            1),
(6, 'Máy lạnh',   '1 bộ',    'Cần sửa', 'Cần vệ sinh lưới lọc & bơm ga', 1),
(6, 'Bàn học',    '1 chiếc', 'Tốt',     'Bàn gỗ MDF chống ẩm',           1),
(6, 'Ghế',        '2 chiếc', 'Tốt',     'Ghế tựa lưng khung sắt',        1),
(6, 'Chìa khóa',  '2 chiếc', 'Tốt',     '1 chìa phòng + 1 thẻ từ cổng',  1),
(6, 'Đèn phòng',  '2 chiếc', 'Tốt',     'Đèn LED âm trần 18W',           1),
(6, 'Quạt',       '1 chiếc', 'Tốt',     'Quạt treo tường 3 tốc độ',      1);

-- 10. Nhật ký hoạt động quản trị (Audit Log)
INSERT INTO `audit_logs` (`actor_id`, `action_type`, `message`, `created_at`) VALUES
('U001', 'SYSTEM_INIT',     'Khởi tạo hệ thống Nhà Trọ Xanh và phân quyền Quản trị viên gốc', '2026-10-01 08:00:00'),
('U001', 'PROPERTY_CREATE', 'Đăng ký cơ sở NT001 - Nhà Trọ Xanh (Chủ trọ: Trần Văn Minh)',    '2026-10-01 08:15:00'),
('U002', 'METER_AI_SCAN',   'Quét AI Camera cập nhật chỉ số điện nước kỳ 10/2026 cho 8 phòng', '2026-10-01 17:30:00'),
('U002', 'INVOICE_ISSUE',   'Phát hành 8 hóa đơn điện tử kèm mã VietQR tháng 10/2026',         '2026-10-02 09:00:00'),
('U001', 'MAINT_MONITOR',   'Gắn cờ ưu tiên Khẩn cấp cho sự cố M001 - Phòng 203',             '2026-10-03 10:20:00');

-- ============================================================================
-- VIEW THỐNG KÊ TỔNG QUAN DÀNH CHO ADMIN DASHBOARD
-- ============================================================================
CREATE OR REPLACE VIEW `vw_system_dashboard_summary` AS
SELECT
    (SELECT COUNT(*) FROM `properties` WHERE `is_active` = 1) AS `active_properties`,
    (SELECT COUNT(*) FROM `users` WHERE `is_active` = 1) AS `active_users`,
    (SELECT COUNT(*) FROM `rooms`) AS `total_rooms`,
    (SELECT COUNT(*) FROM `rooms` WHERE `status` <> 'EMPTY') AS `occupied_rooms`,
    (SELECT COALESCE(SUM(`total_amount`), 0) FROM `invoices` WHERE `billing_month` = '10/2026') AS `gross_revenue`,
    (SELECT COALESCE(SUM(`total_amount`), 0) FROM `invoices` WHERE `billing_month` = '10/2026' AND `payment_status` = 'PAID') AS `collected_revenue`,
    (SELECT COALESCE(SUM(`total_amount`), 0) FROM `invoices` WHERE `billing_month` = '10/2026' AND `payment_status` <> 'PAID') AS `unpaid_revenue`,
    (SELECT COUNT(*) FROM `maintenance_requests` WHERE `status` <> 'DONE') AS `open_maintenance`;

SET FOREIGN_KEY_CHECKS = 1;
