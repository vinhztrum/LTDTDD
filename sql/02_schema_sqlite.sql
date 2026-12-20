-- ============================================================================
-- HỆ THỐNG QUẢN LÝ NHÀ TRỌ THÔNG MINH - NHÀ TRỌ XANH (NHÓM 9 - DTDD)
-- File: 02_schema_sqlite.sql (Chuẩn SQLite 3 - Tương thích Android Room/SQLiteOpenHelper)
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS room_assets;
DROP TABLE IF EXISTS parcels;
DROP TABLE IF EXISTS maintenance_requests;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS meter_readings;
DROP TABLE IF EXISTS tenants_contracts;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS properties;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id TEXT PRIMARY KEY,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    phone TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('ADMIN', 'CHU_TRO', 'KHACH_THUE')),
    is_active INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE TABLE properties (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    address TEXT NOT NULL,
    owner_id TEXT NOT NULL,
    electric_price INTEGER NOT NULL DEFAULT 3500,
    water_price INTEGER NOT NULL DEFAULT 20000,
    service_fee INTEGER NOT NULL DEFAULT 150000,
    bank_name TEXT DEFAULT 'Vietcombank',
    bank_account TEXT DEFAULT '0123 456 789',
    is_active INTEGER NOT NULL DEFAULT 1,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);

CREATE TABLE rooms (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    property_id TEXT NOT NULL DEFAULT 'NT001',
    room_number TEXT NOT NULL,
    room_code TEXT NOT NULL UNIQUE,
    floor INTEGER NOT NULL DEFAULT 1,
    room_rent INTEGER NOT NULL DEFAULT 2000000,
    deposit_amount INTEGER NOT NULL DEFAULT 2000000,
    status TEXT NOT NULL CHECK (status IN ('PAID', 'PENDING', 'OVERDUE', 'EMPTY')),
    status_note TEXT DEFAULT 'Trống',
    green_score INTEGER NOT NULL DEFAULT 80,
    saving_percent INTEGER NOT NULL DEFAULT 0,
    UNIQUE(property_id, room_number),
    FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
);

CREATE TABLE tenants_contracts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id INTEGER NOT NULL,
    user_id TEXT,
    tenant_name TEXT NOT NULL,
    tenant_phone TEXT NOT NULL,
    tenant_cccd TEXT NOT NULL,
    hometown TEXT,
    occupants INTEGER NOT NULL DEFAULT 1,
    vehicle_plate TEXT,
    move_in_date TEXT NOT NULL,
    contract_period TEXT NOT NULL,
    contract_status TEXT NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE meter_readings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id INTEGER NOT NULL,
    billing_month TEXT NOT NULL,
    electric_old INTEGER NOT NULL DEFAULT 0,
    electric_new INTEGER NOT NULL DEFAULT 0,
    water_old INTEGER NOT NULL DEFAULT 0,
    water_new INTEGER NOT NULL DEFAULT 0,
    photo_captured INTEGER NOT NULL DEFAULT 0,
    UNIQUE(room_id, billing_month),
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE invoices (
    id TEXT PRIMARY KEY,
    room_id INTEGER NOT NULL,
    billing_month TEXT NOT NULL,
    room_rent INTEGER NOT NULL,
    electric_used INTEGER NOT NULL DEFAULT 0,
    electric_amount INTEGER NOT NULL DEFAULT 0,
    water_used INTEGER NOT NULL DEFAULT 0,
    water_amount INTEGER NOT NULL DEFAULT 0,
    service_fee INTEGER NOT NULL DEFAULT 150000,
    total_amount INTEGER NOT NULL,
    payment_status TEXT NOT NULL CHECK (payment_status IN ('PAID', 'PENDING', 'OVERDUE')),
    due_date TEXT DEFAULT '05/10/2026',
    qr_transfer_note TEXT,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE maintenance_requests (
    id TEXT PRIMARY KEY,
    room_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    category TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('URGENT', 'NEW', 'FIXING', 'DONE')),
    has_photo INTEGER NOT NULL DEFAULT 0,
    repair_cost INTEGER NOT NULL DEFAULT 0,
    date_sent TEXT NOT NULL,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE parcels (
    id TEXT PRIMARY KEY,
    room_id INTEGER NOT NULL,
    carrier TEXT NOT NULL,
    product_name TEXT NOT NULL,
    recipient_name TEXT NOT NULL,
    shelf_location TEXT NOT NULL,
    qr_token TEXT NOT NULL,
    arrived_time TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('WAITING', 'DELIVERED')),
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE room_assets (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id INTEGER NOT NULL,
    asset_name TEXT NOT NULL,
    quantity_label TEXT NOT NULL,
    condition_status TEXT NOT NULL DEFAULT 'Tốt',
    note TEXT,
    tenant_confirmed INTEGER NOT NULL DEFAULT 1,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE audit_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    actor_id TEXT DEFAULT 'U001',
    action_type TEXT NOT NULL,
    message TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
);

-- Seed dữ liệu mẫu đầy đủ (Đồng bộ 100% với MySQL, App Android và Web Admin)
INSERT INTO users (id, full_name, email, phone, password_hash, role, is_active) VALUES
('U001', 'Quản trị viên',        'admin@nhatroxanh.vn', '0900000000', 'Admin@123', 'ADMIN',      1),
('U002', 'Trần Văn Minh',        'minh@gmail.com',      '0912345678', '123456',    'CHU_TRO',    1),
('U003', 'Phạm Trần Thanh Vinh', 'vinh@gmail.com',      '0930123456', 'SP203',     'KHACH_THUE', 1),
('U004', 'Nguyễn Văn An',        'an.nguyen@gmail.com', '0905112233', 'SP101',     'KHACH_THUE', 1),
('U005', 'Trần Thị Mai',         'mai.tran@gmail.com',  '0914223344', 'SP105',     'KHACH_THUE', 1),
('U006', 'Lê Quang Minh',        'qminh.le@gmail.com',  '0944778899', 'SP302',     'KHACH_THUE', 1);

INSERT INTO properties (id, name, address, owner_id, electric_price, water_price, service_fee, is_active) VALUES
('NT001', 'Nhà Trọ Xanh - Cơ sở Hải Châu', '48 Cao Thắng, Quận Hải Châu, TP. Đà Nẵng', 'U002', 3500, 20000, 150000, 1);

INSERT INTO rooms (id, property_id, room_number, room_code, floor, room_rent, deposit_amount, status, status_note, green_score, saving_percent) VALUES
(1, 'NT001', '101', 'SP101', 1, 2000000, 2000000, 'PAID',    'Đã đóng',        74, 7),
(2, 'NT001', '102', 'SP102', 1, 2000000, 2000000, 'PAID',    'Đã đóng',        82, 10),
(3, 'NT001', '105', 'SP105', 1, 1900000, 1900000, 'PENDING', 'Hạn ngày 05/10', 91, 15),
(4, 'NT001', '201', 'SP201', 2, 2200000, 2200000, 'PAID',    'Đã đóng',        79, 9),
(5, 'NT001', '202', 'SP202', 2, 2200000, 2200000, 'EMPTY',   'Trống',          80, 0),
(6, 'NT001', '203', 'SP203', 2, 2200000, 2200000, 'OVERDUE', 'Quá hạn 4 ngày', 96, 18),
(7, 'NT001', '204', 'SP204', 2, 2200000, 2200000, 'PAID',    'Đã đóng',        85, 11),
(8, 'NT001', '301', 'SP301', 3, 2100000, 2100000, 'PAID',    'Đã đóng',        88, 13),
(9, 'NT001', '302', 'SP302', 3, 2050000, 2050000, 'PENDING', 'Hạn ngày 05/10', 87, 12),
(10,'NT001', '303', 'SP303', 3, 2100000, 2100000, 'EMPTY',   'Trống',          80, 0);

INSERT INTO tenants_contracts (room_id, user_id, tenant_name, tenant_phone, tenant_cccd, hometown, occupants, vehicle_plate, move_in_date, contract_period) VALUES
(1, 'U004', 'Nguyễn Văn An',        '0905 112 233', '048019991120', 'Đà Nẵng',    2, '43C1 – 456.78', '01/2025', '01/2025 – 01/2027'),
(2, NULL,   'Hoàng Thị Bích',       '0988 334 455', '038120009901', 'Thanh Hóa',  1, '36B1 – 221.09', '06/2025', '06/2025 – 06/2027'),
(3, 'U005', 'Trần Thị Mai',         '0914 223 344', '036120014412', 'Nam Định',   2, '18B2 – 889.12', '04/2025', '04/2025 – 04/2027'),
(4, NULL,   'Đặng Quốc Khánh',      '0935 667 788', '052019983319', 'Bình Định',  2, '77L1 – 554.32', '02/2025', '02/2025 – 02/2027'),
(6, 'U003', 'Phạm Trần Thanh Vinh', '0930 123 456', '034020038821', 'Quảng Ngãi', 2, '29B1 – 123.45', '03/2025', '03/2025 – 03/2027'),
(7, NULL,   'Võ Minh Tuấn',         '0977 889 900', '049019997712', 'Quảng Nam',  2, '92D1 – 334.56', '05/2025', '05/2025 – 05/2027'),
(8, NULL,   'Phan Thanh Tùng',      '0966 554 433', '040020016654', 'Nghệ An',    1, '37B2 – 912.34', '03/2025', '03/2025 – 03/2027'),
(9, 'U006', 'Lê Quang Minh',        '0944 778 899', '001020005523', 'Hà Nội',     2, '29E1 – 778.90', '02/2025', '02/2025 – 02/2027');

INSERT INTO meter_readings (room_id, billing_month, electric_old, electric_new, water_old, water_new, photo_captured) VALUES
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

INSERT INTO invoices (id, room_id, billing_month, room_rent, electric_used, electric_amount, water_used, water_amount, service_fee, total_amount, payment_status, qr_transfer_note) VALUES
('INV-202610-101', 1, '10/2026', 2000000, 70, 245000, 3, 60000, 150000, 2455000, 'PAID',    'P101 T10'),
('INV-202610-102', 2, '10/2026', 2000000, 60, 210000, 3, 60000, 150000, 2420000, 'PAID',    'P102 T10'),
('INV-202610-105', 3, '10/2026', 1900000, 80, 280000, 4, 80000, 150000, 2410000, 'PENDING', 'P105 T10'),
('INV-202610-201', 4, '10/2026', 2200000, 70, 245000, 4, 80000, 150000, 2675000, 'PAID',    'P201 T10'),
('INV-202610-203', 6, '10/2026', 2200000, 86, 301000, 4, 80000, 150000, 2731000, 'OVERDUE', 'P203 T10'),
('INV-202610-204', 7, '10/2026', 2200000, 86, 301000, 4, 80000, 150000, 2731000, 'PAID',    'P204 T10'),
('INV-202610-301', 8, '10/2026', 2100000, 60, 210000, 3, 60000, 150000, 2520000, 'PAID',    'P301 T10'),
('INV-202610-302', 9, '10/2026', 2050000, 90, 315000, 4, 80000, 150000, 2595000, 'PENDING', 'P302 T10');

INSERT INTO maintenance_requests (id, room_id, title, description, category, status, has_photo, repair_cost, date_sent) VALUES
('M001', 6, 'Máy lạnh không mát', 'Khách báo hôm qua, đã 2 ngày chưa xử lý.',       'Điện lạnh', 'URGENT', 1,      0, '03/10'),
('M002', 3, 'Vòi nước rỉ',        'Vòi lavabo nhỏ giọt, cần thay ron cao su.',      'Điện nước', 'NEW',    0,      0, '04/10'),
('M003', 9, 'Đèn hành lang',      'Thợ điện hẹn sáng mai 8:00 kiểm tra bóng LED.',  'Điện nước', 'FIXING', 0,      0, '02/10'),
('M004', 4, 'Khóa cửa',           'Đã thay ổ khóa mới cho phòng, chi phí 180.000đ.', 'Khóa cửa',  'DONE',   0, 180000, '28/09');

INSERT INTO parcels (id, room_id, carrier, product_name, recipient_name, shelf_location, qr_token, arrived_time, status) VALUES
('PKG-1025', 6, 'Shopee Express',      'Tai nghe Bluetooth',      'Phạm Trần Thanh Vinh', 'Kệ A2',   'NTX-QR-PKG-1025-P203', '18/11 · 09:20', 'WAITING'),
('PKG-1026', 3, 'Giao Hàng Nhanh',     'Sách và dụng cụ học tập', 'Trần Thị Mai',         'Kệ B1',   'NTX-QR-PKG-1026-P105', '18/11 · 11:45', 'WAITING'),
('PKG-1027', 9, 'J&T Express',         'Áo khoác mùa đông',       'Lê Quang Minh',        'Kệ A1',   'NTX-QR-PKG-1027-P302', '19/11 · 08:15', 'WAITING'),
('PKG-1028', 4, 'Viettel Post',        'Đồ gia dụng',             'Đặng Quốc Khánh',      'Đã giao', 'NTX-QR-PKG-1028-P201', '16/11 · 14:30', 'DELIVERED'),
('PKG-1029', 1, 'Giao Hàng Tiết Kiệm', 'Phụ kiện điện thoại',     'Nguyễn Văn An',        'Đã giao', 'NTX-QR-PKG-1029-P101', '15/11 · 10:00', 'DELIVERED');

INSERT INTO room_assets (room_id, asset_name, quantity_label, condition_status, note, tenant_confirmed) VALUES
(6, 'Giường gỗ',  '1 chiếc', 'Tốt',     'Khung gỗ tự nhiên chắc chắn',   1),
(6, 'Tủ quần áo', '1 chiếc', 'Tốt',     'Tủ 2 cánh có gương',            1),
(6, 'Máy lạnh',   '1 bộ',    'Cần sửa', 'Cần vệ sinh lưới lọc & bơm ga', 1),
(6, 'Bàn học',    '1 chiếc', 'Tốt',     'Bàn gỗ MDF chống ẩm',           1),
(6, 'Ghế',        '2 chiếc', 'Tốt',     'Ghế tựa lưng khung sắt',        1),
(6, 'Chìa khóa',  '2 chiếc', 'Tốt',     '1 chìa phòng + 1 thẻ từ cổng',  1),
(6, 'Đèn phòng',  '2 chiếc', 'Tốt',     'Đèn LED âm trần 18W',           1),
(6, 'Quạt',       '1 chiếc', 'Tốt',     'Quạt treo tường 3 tốc độ',      1);

INSERT INTO audit_logs (actor_id, action_type, message, created_at) VALUES
('U001', 'SYSTEM_INIT',     'Khởi tạo hệ thống Nhà Trọ Xanh và phân quyền Quản trị viên gốc', '2026-10-01 08:00:00'),
('U001', 'PROPERTY_CREATE', 'Đăng ký cơ sở NT001 - Nhà Trọ Xanh (Chủ trọ: Trần Văn Minh)',    '2026-10-01 08:15:00'),
('U002', 'METER_AI_SCAN',   'Quét AI Camera cập nhật chỉ số điện nước kỳ 10/2026 cho 8 phòng', '2026-10-01 17:30:00'),
('U002', 'INVOICE_ISSUE',   'Phát hành 8 hóa đơn điện tử kèm mã VietQR tháng 10/2026',         '2026-10-02 09:00:00'),
('U001', 'MAINT_MONITOR',   'Gắn cờ ưu tiên Khẩn cấp cho sự cố M001 - Phòng 203',             '2026-10-03 10:20:00');

DROP VIEW IF EXISTS vw_system_dashboard_summary;
CREATE VIEW vw_system_dashboard_summary AS
SELECT
    (SELECT COUNT(*) FROM properties WHERE is_active = 1) AS active_properties,
    (SELECT COUNT(*) FROM users WHERE is_active = 1) AS active_users,
    (SELECT COUNT(*) FROM rooms) AS total_rooms,
    (SELECT COUNT(*) FROM rooms WHERE status <> 'EMPTY') AS occupied_rooms,
    (SELECT COALESCE(SUM(total_amount), 0) FROM invoices WHERE billing_month = '10/2026') AS gross_revenue,
    (SELECT COALESCE(SUM(total_amount), 0) FROM invoices WHERE billing_month = '10/2026' AND payment_status = 'PAID') AS collected_revenue,
    (SELECT COALESCE(SUM(total_amount), 0) FROM invoices WHERE billing_month = '10/2026' AND payment_status <> 'PAID') AS unpaid_revenue,
    (SELECT COUNT(*) FROM maintenance_requests WHERE status <> 'DONE') AS open_maintenance;
