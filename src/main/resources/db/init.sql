-- MRS 宠物店会员管理系统 数据库初始化脚本

CREATE DATABASE IF NOT EXISTS mrs_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mrs_db;

-- 会员表
CREATE TABLE IF NOT EXISTS `member` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `card_no` VARCHAR(32) NOT NULL COMMENT '会员卡号',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt)',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `gender` VARCHAR(10) COMMENT '性别',
    `level` INT DEFAULT 0 COMMENT '会员等级: 0普通 1银卡 2金卡 3钻石',
    `total_spent` DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计消费金额',
    `points` INT DEFAULT 0 COMMENT '当前积分',
    `balance` DECIMAL(12,2) DEFAULT 0.00 COMMENT '储值余额',
    `status` INT DEFAULT 1 COMMENT '状态: 0禁用 1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY `uk_phone` (`phone`),
    UNIQUE KEY `uk_card_no` (`card_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 宠物表
CREATE TABLE IF NOT EXISTS `pet` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `name` VARCHAR(50) NOT NULL COMMENT '宠物名',
    `breed` VARCHAR(50) COMMENT '品种',
    `gender` VARCHAR(10) COMMENT '性别',
    `birth_date` DATE COMMENT '出生日期',
    `color` VARCHAR(30) COMMENT '毛色',
    `weight` DECIMAL(6,2) COMMENT '体重(kg)',
    `neutered` INT DEFAULT 0 COMMENT '绝育: 0否 1是',
    `photo` VARCHAR(255) COMMENT '照片URL',
    `note` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    INDEX `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物表';

-- 宠物健康记录
CREATE TABLE IF NOT EXISTS `pet_health` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `pet_id` BIGINT NOT NULL,
    `record_type` VARCHAR(30) NOT NULL COMMENT '类型: vaccine/deworm/exam/other',
    `record_date` DATE NOT NULL,
    `description` VARCHAR(500) COMMENT '描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_pet_id` (`pet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物健康记录';

-- 寄养表
CREATE TABLE IF NOT EXISTS `boarding` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `pet_id` BIGINT NOT NULL COMMENT '宠物ID',
    `check_in_date` DATE NOT NULL COMMENT '入住日期',
    `check_out_date` DATE NOT NULL COMMENT '预计离店日期',
    `actual_check_out` DATE COMMENT '实际离店日期',
    `daily_rate` DECIMAL(10,2) NOT NULL COMMENT '每日寄养费用',
    `total_amount` DECIMAL(10,2) COMMENT '总费用',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/BOARDING/COMPLETED/CANCELLED',
    `remark` VARCHAR(500) COMMENT '备注(饮食/用药等)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    INDEX `idx_member_id` (`member_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寄养表';

-- 交易流水
CREATE TABLE IF NOT EXISTS `transaction` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `member_id` BIGINT NOT NULL,
    `type` VARCHAR(20) NOT NULL COMMENT 'RECHARGE/CONSUME/REFUND/POINTS_EARN/POINTS_REDEEM',
    `amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '金额',
    `points` INT DEFAULT 0 COMMENT '积分变动',
    `balance_after` DECIMAL(10,2) DEFAULT 0.00 COMMENT '操作后余额',
    `points_after` INT DEFAULT 0 COMMENT '操作后积分',
    `order_no` VARCHAR(32) COMMENT '关联订单号',
    `remark` VARCHAR(200) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易流水';

-- 商品分类
CREATE TABLE IF NOT EXISTS `product_category` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL,
    `sort` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类';

-- 商品表
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `category_id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `barcode` VARCHAR(50) COMMENT '条码',
    `price` DECIMAL(10,2) NOT NULL,
    `cost_price` DECIMAL(10,2) COMMENT '成本价',
    `stock` INT DEFAULT 0,
    `unit` VARCHAR(10) DEFAULT '个' COMMENT '单位',
    `image` VARCHAR(255) COMMENT '图片',
    `status` INT DEFAULT 1 COMMENT '1上架 0下架',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0,
    INDEX `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 服务项目
CREATE TABLE IF NOT EXISTS `service_item` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `price` DECIMAL(10,2) NOT NULL COMMENT '标准价',
    `duration` INT COMMENT '服务时长(分钟)',
    `description` VARCHAR(500) COMMENT '服务描述',
    `status` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目';

-- 服务会员价
CREATE TABLE IF NOT EXISTS `service_price` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `service_id` BIGINT NOT NULL,
    `member_level` INT NOT NULL COMMENT '0普通 1银卡 2金卡 3钻石',
    `price` DECIMAL(10,2) NOT NULL,
    INDEX `idx_service_id` (`service_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务会员价';

-- 订单主表
CREATE TABLE IF NOT EXISTS `order_main` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
    `member_id` BIGINT NOT NULL,
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '原价合计',
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    `paid_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `pay_type` VARCHAR(20) COMMENT 'CASH/STORED/SCAN/MIXED',
    `points_used` INT DEFAULT 0 COMMENT '使用积分',
    `status` VARCHAR(20) DEFAULT 'COMPLETED' COMMENT 'COMPLETED/REFUNDED',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_order_no` (`order_no`),
    INDEX `idx_member_id` (`member_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 订单明细
CREATE TABLE IF NOT EXISTS `order_detail` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_id` BIGINT NOT NULL,
    `item_type` VARCHAR(10) NOT NULL COMMENT 'PRODUCT/SERVICE',
    `item_id` BIGINT NOT NULL,
    `item_name` VARCHAR(100) NOT NULL,
    `quantity` INT NOT NULL,
    `price` DECIMAL(10,2) NOT NULL,
    `subtotal` DECIMAL(10,2) NOT NULL,
    INDEX `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细';

-- 预约表
CREATE TABLE IF NOT EXISTS `appointment` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `member_id` BIGINT NOT NULL,
    `pet_id` BIGINT NOT NULL,
    `service_id` BIGINT NOT NULL,
    `appt_date` DATE NOT NULL COMMENT '预约日期',
    `appt_time` VARCHAR(20) NOT NULL COMMENT '时间段(如09:00-10:00)',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/COMPLETED/CANCELLED',
    `remark` VARCHAR(300),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_member_id` (`member_id`),
    INDEX `idx_appt_date` (`appt_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 优惠券
CREATE TABLE IF NOT EXISTS `coupon` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `type` VARCHAR(20) NOT NULL COMMENT 'FULL_REDUCTION/DISCOUNT',
    `threshold` DECIMAL(10,2) NOT NULL COMMENT '使用门槛金额',
    `discount_value` DECIMAL(10,2) NOT NULL COMMENT '减免金额或折扣(0.85=85折)',
    `total_count` INT DEFAULT 0 COMMENT '发放总数',
    `used_count` INT DEFAULT 0,
    `valid_days` INT DEFAULT 30 COMMENT '有效天数',
    `status` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券';

-- 会员优惠券
CREATE TABLE IF NOT EXISTS `member_coupon` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `member_id` BIGINT NOT NULL,
    `coupon_id` BIGINT NOT NULL,
    `used` INT DEFAULT 0 COMMENT '0未使用 1已使用',
    `expire_time` DATETIME NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员优惠券';

-- 插入默认管理员账号 (密码: admin123)
INSERT INTO `member` (`card_no`, `name`, `phone`, `password`, `level`, `status`)
VALUES ('MRS20260001', '系统管理员', '13800000000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBpwYSCKz4HnVu', 3, 1);

-- 插入默认商品分类
INSERT INTO `product_category` (`name`, `sort`) VALUES ('粮食', 1), ('零食', 2), ('玩具', 3), ('用品', 4), ('药品', 5);

-- 插入默认服务项目
INSERT INTO `service_item` (`name`, `price`, `duration`, `description`) VALUES
('基础洗护', 88.00, 60, '基础洗浴+吹干+剪指甲'),
('深度美容', 188.00, 120, '洗护+造型修剪+耳道清洁+足部护理'),
('常规体检', 128.00, 30, '基础体格检查'),
('疫苗注射', 150.00, 15, '卫佳捌联苗'),
('体内驱虫', 60.00, 10, '拜耳驱虫药'),
('体外驱虫', 80.00, 10, '福来恩滴剂');
