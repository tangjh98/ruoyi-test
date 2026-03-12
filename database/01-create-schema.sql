-- ===============================================
-- 电商系统数据库建表脚本
-- 基于若依框架 + MySQL 8.0
-- ===============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `ecy_shop` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `ecy_shop`;

-- ===============================================
-- 1. 商品模块
-- ===============================================

-- 商品分类表
CREATE TABLE IF NOT EXISTS `ecy_category` (
  `category_id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类 ID',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父分类 ID',
  `name` varchar(64) NOT NULL COMMENT '分类名称',
  `icon` varchar(255) DEFAULT NULL COMMENT '分类图标',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`category_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- 商品表
CREATE TABLE IF NOT EXISTS `ecy_product` (
  `product_id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品 ID',
  `category_id` bigint NOT NULL COMMENT '分类 ID',
  `title` varchar(128) NOT NULL COMMENT '商品标题',
  `subtitle` varchar(255) DEFAULT NULL COMMENT '副标题',
  `main_image` varchar(500) DEFAULT NULL COMMENT '主图',
  `images` json DEFAULT NULL COMMENT '轮播图 [img1, img2, img3]',
  `description` text COMMENT '商品详情（富文本）',
  `price` decimal(10,2) NOT NULL COMMENT '销售价格',
  `market_price` decimal(10,2) DEFAULT NULL COMMENT '市场价',
  `stock` int NOT NULL DEFAULT 0 COMMENT '总库存',
  `sales` int NOT NULL DEFAULT 0 COMMENT '销量',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态 0-未上架 1-已上架 2-已下架',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`product_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_sales` (`sales`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 商品规格参数定义表（如：颜色、尺寸）
CREATE TABLE IF NOT EXISTS `ecy_product_spec` (
  `spec_id` bigint NOT NULL AUTO_INCREMENT COMMENT '规格 ID',
  `product_id` bigint NOT NULL COMMENT '商品 ID',
  `name` varchar(64) NOT NULL COMMENT '规格名（如：颜色）',
  `value` varchar(128) NOT NULL COMMENT '规格值（如：红色）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`spec_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品规格参数表';

-- 商品规格 (SKU) 表
CREATE TABLE IF NOT EXISTS `ecy_sku` (
  `sku_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
  `product_id` bigint NOT NULL COMMENT '商品 ID',
  `specs` json NOT NULL COMMENT '规格数据 {"颜色":"红色","尺寸":"L"}',
  `price` decimal(10,2) NOT NULL COMMENT 'SKU 价格',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存',
  `image` varchar(500) DEFAULT NULL COMMENT 'SKU 图片',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`sku_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_stock` (`stock`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品规格表';

-- ===============================================
-- 2. 用户模块
-- ===============================================

-- 用户表
CREATE TABLE IF NOT EXISTS `ecy_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
  `username` varchar(64) DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `password` varchar(128) DEFAULT NULL COMMENT '密码',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像',
  `gender` tinyint DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
  `balance` decimal(10,2) NOT NULL DEFAULT 0 COMMENT '账户余额',
  `integral` int NOT NULL DEFAULT 0 COMMENT '积分',
  `level_id` bigint DEFAULT NULL COMMENT '会员等级 ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 收货地址表
CREATE TABLE IF NOT EXISTS `ecy_user_address` (
  `address_id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `receiver_name` varchar(64) NOT NULL COMMENT '收货人',
  `receiver_phone` varchar(20) NOT NULL COMMENT '手机号',
  `province` varchar(64) NOT NULL COMMENT '省份',
  `city` varchar(64) NOT NULL COMMENT '城市',
  `district` varchar(64) NOT NULL COMMENT '区县',
  `detail` varchar(255) NOT NULL COMMENT '详细地址',
  `is_default` tinyint NOT NULL DEFAULT 0 COMMENT '是否默认 1-是 0-否',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`address_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

-- ===============================================
-- 3. 订单模块
-- ===============================================

-- 订单表
CREATE TABLE IF NOT EXISTS `ecy_order` (
  `order_id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单 ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号 (唯一)',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总额',
  `discount_amount` decimal(10,2) NOT NULL DEFAULT 0 COMMENT '优惠金额',
  `pay_amount` decimal(10,2) NOT NULL COMMENT '实付金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '订单状态 0-待付款 1-待发货 2-已发货 3-已完成 -1-已取消',
  `payment_method` tinyint DEFAULT NULL COMMENT '支付方式 1-余额 2-微信 3-支付宝',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `delivery_company` varchar(100) DEFAULT NULL COMMENT '物流公司',
  `delivery_no` varchar(100) DEFAULT NULL COMMENT '物流单号',
  `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认收货时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '订单备注',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS `ecy_order_item` (
  `item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细 ID',
  `order_id` bigint NOT NULL COMMENT '订单 ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  `product_id` bigint NOT NULL COMMENT '商品 ID',
  `title` varchar(128) NOT NULL COMMENT '商品标题',
  `image` varchar(500) NOT NULL COMMENT '商品图片',
  `specs` json NOT NULL COMMENT '规格 {"颜色":"红色","尺寸":"L"}',
  `price` decimal(10,2) NOT NULL COMMENT '购买单价',
  `quantity` int NOT NULL COMMENT '购买数量',
  `subtotal` decimal(10,2) NOT NULL COMMENT '小计金额',
  PRIMARY KEY (`item_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- ===============================================
-- 4. 营销模块
-- ===============================================

-- 优惠券表
CREATE TABLE IF NOT EXISTS `ecy_coupon` (
  `coupon_id` bigint NOT NULL AUTO_INCREMENT COMMENT '优惠券 ID',
  `name` varchar(128) NOT NULL COMMENT '优惠券名称',
  `type` tinyint NOT NULL COMMENT '类型 1-满减 2-折扣',
  `condition` decimal(10,2) DEFAULT NULL COMMENT '满多少元可用 (满减类型必填)',
  `discount` decimal(10,2) NOT NULL COMMENT '优惠金额/折扣金额',
  `total_num` int NOT NULL DEFAULT 0 COMMENT '发放总量',
  `remain_num` int NOT NULL DEFAULT 0 COMMENT '剩余数量',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`coupon_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE IF NOT EXISTS `ecy_user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券 ID',
  `coupon_code` varchar(32) NOT NULL COMMENT '优惠码',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态 0-未使用 1-已使用 2-已过期',
  `used_time` datetime DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint DEFAULT NULL COMMENT '使用的订单 ID',
  `get_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- ===============================================
-- 5. 系统模块（继承若依基础表）
-- ===============================================

-- 系统用户表（扩展若依 sys_user）
CREATE TABLE IF NOT EXISTS `sys_user` LIKE ruoyi_sys_user;
-- 注：实际上应该使用若依已有的 sys_user 表，这里假设已存在

-- 角色表（若依已存在 sys_role）

-- 菜单表（若依已存在 sys_menu）

-- 操作日志表（若依已存在 sys_oper_log）

-- ===============================================
-- 初始化数据
-- ===============================================

-- 插入根分类
INSERT INTO `ecy_category` (`category_id`, `parent_id`, `name`, `sort`, `status`) VALUES
(1, 0, '数码电器', 1, 1),
(2, 0, '服装鞋包', 2, 1),
(3, 0, '食品饮料', 3, 1),
(4, 0, '家居日用', 4, 1);

-- 插入二级分类
INSERT INTO `ecy_category` (`category_id`, `parent_id`, `name`, `sort`, `status`) VALUES
(11, 1, '手机通讯', 1, 1),
(12, 1, '电脑办公', 2, 1),
(13, 1, '智能设备', 3, 1),
(21, 2, '女装', 1, 1),
(22, 2, '男装', 2, 1),
(23, 2, '鞋靴', 3, 1);

-- 插入测试管理员账号 (密码：admin123，加密后)
-- INSERT INTO `sys_user` (...) VALUES (...);

-- 插入测试商品数据
-- INSERT INTO `ecy_product` (...) VALUES (...);

-- ===============================================
-- 注意事项
-- ===============================================
/*
1. 建表前需要确保若依基础表已存在（sys_user, sys_role, sys_menu 等）
2. 密码需要加密存储，建议使用 BCrypt
3. 订单编号生成规则：YYYYMMDD + 随机数
4. 数据库字符集统一使用 utf8mb4
5. 时间字段建议使用 datetime，时区设置为 Asia/Shanghai
*/
