-- ============================================================================
-- HỆ THỐNG QUẢN LÝ NHÀ TRỌ THÔNG MINH - NHÀ TRỌ XANH (NHÓM 9 - DTDD)
-- File: 03_useful_queries.sql
-- Mô tả: Các câu truy vấn nghiệp vụ tiêu biểu dùng cho báo cáo & demo vấn đáp
-- ============================================================================

USE `nha_tro_xanh_db`;

-- 1. Thống kê tổng doanh thu, thực thu và công nợ toàn hệ thống kỳ 10/2026
SELECT * FROM `vw_system_dashboard_summary`;

-- 2. Danh sách các phòng chưa đóng tiền hoặc quá hạn cần nhắc thanh toán
SELECT
    r.room_number AS `Số phòng`,
    tc.tenant_name AS `Khách thuê`,
    tc.tenant_phone AS `Số điện thoại`,
    i.total_amount AS `Tổng tiền (VNĐ)`,
    i.payment_status AS `Trạng thái`,
    r.status_note AS `Ghi chú`
FROM `invoices` i
JOIN `rooms` r ON r.id = i.room_id
LEFT JOIN `tenants_contracts` tc ON tc.room_id = r.id AND tc.contract_status = 'ACTIVE'
WHERE i.billing_month = '10/2026'
  AND i.payment_status IN ('PENDING', 'OVERDUE')
ORDER BY FIELD(i.payment_status, 'OVERDUE', 'PENDING'), r.room_number;

-- 3. Bảng xếp hạng "Phòng Xanh" tiết kiệm điện nước cao nhất
SELECT
    r.room_number AS `Phòng`,
    COALESCE(tc.tenant_name, 'Phòng trống') AS `Khách thuê`,
    (mr.electric_new - mr.electric_old) AS `Điện tiêu thụ (kWh)`,
    (mr.water_new - mr.water_old) AS `Nước tiêu thụ (m3)`,
    r.green_score AS `Điểm Xanh`,
    CONCAT(r.saving_percent, '%') AS `Mức tiết kiệm`
FROM `rooms` r
LEFT JOIN `tenants_contracts` tc ON tc.room_id = r.id AND tc.contract_status = 'ACTIVE'
LEFT JOIN `meter_readings` mr ON mr.room_id = r.id AND mr.billing_month = '10/2026'
WHERE r.status <> 'EMPTY'
ORDER BY r.green_score DESC;

-- 4. Thống kê tỷ lệ lấp đầy phòng theo từng tầng
SELECT
    `floor` AS `Tầng`,
    COUNT(*) AS `Tổng phòng`,
    SUM(CASE WHEN `status` <> 'EMPTY' THEN 1 ELSE 0 END) AS `Đang thuê`,
    SUM(CASE WHEN `status` = 'EMPTY' THEN 1 ELSE 0 END) AS `Phòng trống`,
    CONCAT(ROUND(SUM(CASE WHEN `status` <> 'EMPTY' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 1), '%') AS `Tỷ lệ lấp đầy`
FROM `rooms`
GROUP BY `floor`
ORDER BY `floor`;

-- 5. Theo dõi các sự cố bảo trì đang chờ xử lý kèm thông tin liên hệ khách
SELECT
    m.id AS `Mã sự cố`,
    r.room_number AS `Phòng`,
    tc.tenant_name AS `Người báo`,
    tc.tenant_phone AS `SĐT`,
    m.category AS `Hạng mục`,
    m.title AS `Tiêu đề`,
    m.status AS `Trạng thái`,
    m.date_sent AS `Ngày gửi`
FROM `maintenance_requests` m
JOIN `rooms` r ON r.id = m.room_id
LEFT JOIN `tenants_contracts` tc ON tc.room_id = r.id AND tc.contract_status = 'ACTIVE'
WHERE m.status <> 'DONE'
ORDER BY FIELD(m.status, 'URGENT', 'NEW', 'FIXING');
