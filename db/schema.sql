-- 微信点餐小程序后端建表脚本
-- 按 entity 包里的实体类整理，字段名和类型与开发时使用的库可能有细微差异
-- MySQL 5.7+ / 8.0 均可

CREATE DATABASE IF NOT EXISTS db_wechat DEFAULT CHARSET utf8mb4;
USE db_wechat;

-- 用户（微信 openid 唯一）
CREATE TABLE `users` (
    `id`         BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '用户主键ID',
    `openid`     VARCHAR(128) NOT NULL COMMENT '微信用户唯一标识 OpenID',
    `nickname`   VARCHAR(50)  DEFAULT NULL COMMENT '用户昵称',
    `avatar_url` VARCHAR(512) DEFAULT NULL COMMENT '用户头像 URL',
    `created_at` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '账户创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 菜品分类
CREATE TABLE `category` (
    `id`         INT NOT NULL AUTO_INCREMENT COMMENT '分类主键ID',
    `name`       VARCHAR(50) NOT NULL COMMENT '分类名称，如热菜、凉菜、酒水',
    `sort_order` INT DEFAULT 0 COMMENT '展示顺序，值越小越靠前',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 菜品
CREATE TABLE `dish` (
    `id`          BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜品主键ID',
    `category_id` INT DEFAULT NULL COMMENT '所属分类ID，关联 category.id',
    `name`        VARCHAR(100) NOT NULL COMMENT '菜品名称',
    `price`       DECIMAL(10, 2) NOT NULL COMMENT '单价，保留两位小数',
    `image_url`   VARCHAR(512) DEFAULT NULL COMMENT '菜品图片 URL',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '菜品描述',
    `status`      TINYINT NOT NULL DEFAULT 1 COMMENT '0-下架，1-在售',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 餐桌
CREATE TABLE `restaurant_table` (
    `id`           INT NOT NULL AUTO_INCREMENT COMMENT '餐桌主键ID',
    `table_number` VARCHAR(32) NOT NULL COMMENT '桌号，如 A01',
    `status`       TINYINT NOT NULL DEFAULT 0 COMMENT '0-空闲，1-占用未下单，2-占用已下单',
    `waiter_id`    BIGINT DEFAULT NULL COMMENT '开台服务员ID',
    `open_time`    DATETIME DEFAULT NULL COMMENT '开台时间',
    `people_cnt`   INT DEFAULT NULL COMMENT '容纳人数',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_table_number` (`table_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐桌表';

-- 订单
CREATE TABLE `orders` (
    `id`           BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单主键ID',
    `order_no`     VARCHAR(64) NOT NULL COMMENT '订单号',
    `table_id`     INT DEFAULT NULL COMMENT '餐桌ID，关联 restaurant_table.id',
    `waiter_id`    BIGINT DEFAULT NULL COMMENT '服务员ID',
    `total_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '订单金额，服务端重算后写入',
    `status`       TINYINT NOT NULL DEFAULT 0 COMMENT '0-待支付，1-已支付，2-已取消',
    `create_time`  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    `pay_time`     DATETIME DEFAULT NULL COMMENT '结账时间',
    `cancel_time`  DATETIME DEFAULT NULL COMMENT '取消时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_table` (`table_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细（菜名和单价都是下单时的快照，防止菜品改名改价影响历史订单）
CREATE TABLE `order_item` (
    `id`        BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细主键ID',
    `order_id`  BIGINT NOT NULL COMMENT '订单ID，关联 orders.id',
    `dish_id`   BIGINT DEFAULT NULL COMMENT '菜品ID，关联 dish.id',
    `dish_name` VARCHAR(100) NOT NULL COMMENT '下单时的菜品名称',
    `quantity`  INT NOT NULL DEFAULT 1 COMMENT '数量',
    `price`     DECIMAL(10, 2) NOT NULL COMMENT '下单时的单价',
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';
