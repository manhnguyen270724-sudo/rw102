DROP DATABASE IF EXISTS testing_system;
CREATE DATABASE testing_system;
USE testing_system;

-- 1. Bảng Department
CREATE TABLE department (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(50) NOT NULL UNIQUE
);

-- 2. Bảng Account
CREATE TABLE account (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    department_id INT,
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES department(department_id)
);

-- 3. Bảng Groups (dùng tên 'groups' để tránh trùng từ khóa GROUP trong SQL)
CREATE TABLE `groups` (
    group_id INT AUTO_INCREMENT PRIMARY KEY,
    group_name VARCHAR(50) NOT NULL UNIQUE,
    creator_id INT,
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES account(account_id)
);

-- 4. Bảng GroupAccount (bảng trung gian n-n giữa Group và Account)
CREATE TABLE group_account (
    group_id INT NOT NULL,
    account_id INT NOT NULL,
    join_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (group_id, account_id),
    FOREIGN KEY (group_id) REFERENCES `groups`(group_id),
    FOREIGN KEY (account_id) REFERENCES account(account_id)
);

-- Dữ liệu mẫu
INSERT INTO department (department_name) VALUES
('Sale'),
('Marketing'),
('IT');

INSERT INTO account (email, username, full_name, department_id) VALUES
('an.nguyen@vti.com', 'an.nguyen', 'Nguyen Van An', 1),
('binh.tran@vti.com', 'binh.tran', 'Tran Thi Binh', 2),
('cuong.le@vti.com', 'cuong.le', 'Le Van Cuong', 3);

INSERT INTO `groups` (group_name, creator_id) VALUES
('Java Fresher', 1),
('Backend Team', 3);

INSERT INTO group_account (group_id, account_id) VALUES
(1, 1),
(1, 2),
(2, 3);
