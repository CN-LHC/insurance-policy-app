-- 车险政策管理系统数据库初始化脚本

-- 设置字符编码
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS insurance_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE insurance_db;

-- 车型表
CREATE TABLE IF NOT EXISTS car_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '车型名称',
    code VARCHAR(50) COMMENT '车型编码',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车型表';

-- 承保公司表
CREATE TABLE IF NOT EXISTS insurance_company (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(200) NOT NULL COMMENT '公司名称',
    code VARCHAR(50) COMMENT '公司编码',
    contact VARCHAR(100) COMMENT '联系方式',
    address VARCHAR(500) COMMENT '公司地址',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='承保公司表';

-- 承保区域表
CREATE TABLE IF NOT EXISTS coverage_area (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '区域名称',
    code VARCHAR(50) COMMENT '区域编码',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    level TINYINT DEFAULT 1 COMMENT '级别: 1-省, 2-市, 3-区',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='承保区域表';

-- 车险政策表
CREATE TABLE IF NOT EXISTS insurance_policy (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    car_type_id BIGINT NOT NULL COMMENT '车型ID',
    company_id BIGINT NOT NULL COMMENT '承保公司ID',
    coverage_area_id BIGINT NOT NULL COMMENT '承保区域ID',
    rules TEXT COMMENT '细则',
    conditions TEXT COMMENT '承保条件',
    rebate_rules TEXT COMMENT '返点规则',
    notes TEXT COMMENT '注意事项',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_car_type (car_type_id),
    INDEX idx_company (company_id),
    INDEX idx_area (coverage_area_id),
    FOREIGN KEY (car_type_id) REFERENCES car_type(id) ON DELETE RESTRICT,
    FOREIGN KEY (company_id) REFERENCES insurance_company(id) ON DELETE RESTRICT,
    FOREIGN KEY (coverage_area_id) REFERENCES coverage_area(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车险政策表';

-- 初始化车型数据
INSERT INTO car_type (name, code, description) VALUES
('轿车', 'SEDAN', '家用轿车'),
('SUV', 'SUV', '运动型多用途汽车'),
('MPV', 'MPV', '多用途汽车'),
('皮卡', 'PICKUP', '皮卡车'),
('货车', 'TRUCK', '货运车辆'),
('客车', 'BUS', '客运车辆'),
('新能源车', 'NEV', '新能源汽车'),
('跑车', 'SPORTS', '跑车');

-- 初始化承保公司数据
INSERT INTO insurance_company (name, code, contact) VALUES
('中国人民保险', 'PICC', '95518'),
('中国平安保险', 'PINGAN', '95511'),
('中国太平洋保险', 'CPIC', '95500'),
('中国人寿保险', 'CLIC', '95519'),
('中国太平保险', 'TAIPING', '95589'),
('阳光保险', 'SUNSHINE', '95510'),
('大地保险', 'CCIC', '95590'),
('华泰保险', 'HUATAI', '95509');

-- 初始化承保区域数据
INSERT INTO coverage_area (name, code, level) VALUES
('北京市', 'BJ', 1),
('上海市', 'SH', 1),
('广东省', 'GD', 1),
('江苏省', 'JS', 1),
('浙江省', 'ZJ', 1),
('山东省', 'SD', 1),
('四川省', 'SC', 1),
('湖北省', 'HB', 1),
('全国', 'ALL', 1);

-- 初始化一些示例政策数据
INSERT INTO insurance_policy (car_type_id, company_id, coverage_area_id, rules, conditions, rebate_rules, notes) VALUES
(1, 1, 9, '标准车险条款，包含交强险和商业险', '车龄不超过10年，无重大事故记录', '首年保费返点15%，续保返点20%', '需提供行驶证、身份证复印件'),
(2, 2, 1, 'SUV专属保障条款，含玻璃单独破碎险', '车辆购置价50万以下', '返点比例根据保费金额浮动，最高25%', '北京地区专属优惠'),
(7, 3, 2, '新能源车专属条款，含电池损失险', '电池质保期内，行驶里程不超过10万公里', '新能源车首年返点18%', '需提供电池检测报告'),
(1, 4, 3, '家用轿车基础保障方案', '非营运车辆，过户次数不超过3次', '商业险返点12%', '广东省内投保'),
(5, 1, 9, '货车商业险特别条款', '货车总质量不超过4.5吨', '返点10%，团购另有优惠', '需提供道路运输证');
