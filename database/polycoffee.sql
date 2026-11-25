-- PolyCoffee (MySQL 8) - script tạo CSDL kèm dữ liệu mẫu (sản phẩm N2).
-- CẢNH BÁO: script xóa và tạo lại các bảng của CSDL polycoffee. Mật khẩu mọi tài khoản mẫu: 123456
CREATE DATABASE IF NOT EXISTS polycoffee CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE polycoffee;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS bill_details, bills, drinks, categories, users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE categories (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    fullname VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,                -- SHA-256 (hex)
    manager  TINYINT(1) NOT NULL DEFAULT 0,        -- 1: quản lý, 0: nhân viên
    enabled  TINYINT(1) NOT NULL DEFAULT 1         -- 1: đang hoạt động
);

CREATE TABLE drinks (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    image       VARCHAR(255) NULL,
    unit_price  DECIMAL(18,0) NOT NULL CHECK (unit_price >= 0),
    discount    DOUBLE NOT NULL DEFAULT 0 CHECK (discount BETWEEN 0 AND 1),
    available   TINYINT(1) NOT NULL DEFAULT 1,     -- 1: đang bán
    category_id INT NOT NULL,
    CONSTRAINT fk_drinks_categories FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE bills (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    checkout_at DATETIME NULL,
    status      INT NOT NULL DEFAULT 0 CHECK (status IN (0, 1, 2)),  -- 0: đang xử lý, 1: đã thanh toán, 2: đã hủy
    CONSTRAINT fk_bills_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE bill_details (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_id    BIGINT NOT NULL,
    drink_id   INT NOT NULL,
    unit_price DECIMAL(18,0) NOT NULL,
    discount   DOUBLE NOT NULL DEFAULT 0,
    quantity   INT NOT NULL CHECK (quantity > 0),
    CONSTRAINT fk_bd_bills  FOREIGN KEY (bill_id)  REFERENCES bills(id) ON DELETE CASCADE,
    CONSTRAINT fk_bd_drinks FOREIGN KEY (drink_id) REFERENCES drinks(id),
    CONSTRAINT uq_bd UNIQUE (bill_id, drink_id)
);

-- ===== Dữ liệu mẫu =====
INSERT INTO users(fullname, email, password, manager, enabled) VALUES
('Nguyễn Quản Lý', 'manager@polycoffee.com', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, 1),
('Trần Văn Nhân', 'staff1@polycoffee.com', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 0, 1),
('Lê Thị Viên', 'staff2@polycoffee.com', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 0, 1),
('Phạm Văn Nghỉ', 'staff3@polycoffee.com', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 0, 0);

INSERT INTO categories(name) VALUES ('Cà phê'), ('Trà'), ('Sinh tố'), ('Nước ép');

INSERT INTO drinks(name, image, unit_price, discount, available, category_id) VALUES
('Cà phê đen', 'cafe-den.jpg', 20000, 0, 1, 1),
('Cà phê sữa', 'cafe-sua.jpg', 25000, 0, 1, 1),
('Bạc xỉu', 'bac-xiu.jpg', 29000, 0.1, 1, 1),
('Trà đào cam sả', 'tra-dao.jpg', 35000, 0, 1, 2),
('Trà vải', 'tra-vai.jpg', 32000, 0, 1, 2),
('Sinh tố bơ', 'sinh-to-bo.jpg', 40000, 0, 1, 3),
('Sinh tố xoài', 'sinh-to-xoai.jpg', 38000, 0, 1, 3),
('Nước ép cam', 'ep-cam.jpg', 35000, 0, 1, 4),
('Nước ép dưa hấu', 'ep-dua-hau.jpg', 30000, 0, 0, 4),
('Trà chanh', 'tra-chanh.jpg', 25000, 0, 1, 2),
('Cà phê muối', 'cafe-muoi.jpg', 32000, 0.05, 1, 1),
('Sinh tố dâu', 'sinh-to-dau.jpg', 42000, 0, 1, 3);

INSERT INTO bills(user_id, created_at, checkout_at, status) VALUES
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 31 DAY), '13:41:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 31 DAY), '13:49:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 30 DAY), '15:13:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 30 DAY), '15:21:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 29 DAY), '10:05:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 29 DAY), '10:13:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 28 DAY), '11:26:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 28 DAY), '11:34:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 27 DAY), '12:06:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 27 DAY), '12:14:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 27 DAY), '17:34:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 27 DAY), '17:42:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 26 DAY), '15:31:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 26 DAY), '15:39:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 24 DAY), '14:26:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 24 DAY), '14:34:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 24 DAY), '18:22:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 24 DAY), '18:30:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 23 DAY), '11:45:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 23 DAY), '11:53:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 21 DAY), '19:18:00'), NULL, 2),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 20 DAY), '14:25:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 20 DAY), '14:33:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 19 DAY), '09:05:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 19 DAY), '09:13:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 18 DAY), '11:18:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 18 DAY), '11:26:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 18 DAY), '09:44:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 18 DAY), '09:52:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 17 DAY), '13:06:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 17 DAY), '13:14:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 16 DAY), '16:03:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 16 DAY), '16:11:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 15 DAY), '16:01:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 15 DAY), '16:09:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 14 DAY), '12:38:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 14 DAY), '12:46:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 13 DAY), '08:09:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 13 DAY), '08:17:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 11 DAY), '15:01:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 11 DAY), '15:09:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 10 DAY), '18:54:00'), NULL, 2),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '19:15:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '19:23:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '10:44:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '10:52:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 8 DAY), '10:21:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 8 DAY), '10:29:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '20:42:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '20:50:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '13:50:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '13:58:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '07:09:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '07:17:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '13:55:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '13:59:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '19:37:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '19:45:00'), 1),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '20:58:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '20:59:00'), 1),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '19:51:00'), NULL, 0);

INSERT INTO bill_details(bill_id, drink_id, unit_price, discount, quantity) VALUES
(1, 2, 25000, 0, 1),
(2, 2, 25000, 0, 4),
(3, 1, 20000, 0, 1),
(3, 11, 32000, 0.05, 4),
(3, 2, 25000, 0, 1),
(3, 4, 35000, 0, 2),
(4, 10, 25000, 0, 3),
(4, 2, 25000, 0, 2),
(5, 11, 32000, 0.05, 1),
(6, 6, 40000, 0, 3),
(6, 8, 35000, 0, 2),
(6, 11, 32000, 0.05, 2),
(6, 12, 42000, 0, 2),
(7, 8, 35000, 0, 1),
(7, 5, 32000, 0, 4),
(7, 2, 25000, 0, 2),
(8, 12, 42000, 0, 1),
(9, 11, 32000, 0.05, 3),
(9, 8, 35000, 0, 4),
(9, 2, 25000, 0, 1),
(9, 10, 25000, 0, 1),
(10, 12, 42000, 0, 3),
(10, 6, 40000, 0, 2),
(10, 1, 20000, 0, 1),
(10, 8, 35000, 0, 4),
(11, 4, 35000, 0, 4),
(11, 7, 38000, 0, 4),
(12, 3, 29000, 0.1, 3),
(12, 7, 38000, 0, 4),
(12, 10, 25000, 0, 3),
(13, 3, 29000, 0.1, 2),
(13, 4, 35000, 0, 1),
(14, 3, 29000, 0.1, 4),
(15, 8, 35000, 0, 4),
(16, 12, 42000, 0, 1),
(16, 7, 38000, 0, 2),
(16, 1, 20000, 0, 4),
(16, 4, 35000, 0, 2),
(17, 1, 20000, 0, 2),
(18, 4, 35000, 0, 4),
(19, 8, 35000, 0, 4),
(19, 2, 25000, 0, 4),
(19, 11, 32000, 0.05, 4),
(20, 6, 40000, 0, 3),
(21, 10, 25000, 0, 2),
(21, 6, 40000, 0, 1),
(22, 10, 25000, 0, 3),
(22, 6, 40000, 0, 2),
(22, 3, 29000, 0.1, 3),
(23, 4, 35000, 0, 3),
(23, 12, 42000, 0, 1),
(23, 10, 25000, 0, 1),
(23, 8, 35000, 0, 3),
(24, 8, 35000, 0, 1),
(24, 6, 40000, 0, 2),
(24, 11, 32000, 0.05, 1),
(25, 8, 35000, 0, 1),
(25, 11, 32000, 0.05, 4),
(26, 7, 38000, 0, 2),
(27, 2, 25000, 0, 4),
(27, 7, 38000, 0, 1),
(27, 8, 35000, 0, 2),
(28, 12, 42000, 0, 2),
(28, 3, 29000, 0.1, 2),
(28, 8, 35000, 0, 1),
(28, 6, 40000, 0, 1),
(29, 4, 35000, 0, 3),
(29, 1, 20000, 0, 2),
(30, 5, 32000, 0, 2),
(30, 10, 25000, 0, 1),
(30, 7, 38000, 0, 3),
(31, 10, 25000, 0, 1),
(31, 3, 29000, 0.1, 4),
(32, 3, 29000, 0.1, 4),
(32, 12, 42000, 0, 1);
