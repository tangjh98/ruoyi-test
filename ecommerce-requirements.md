# 若依前后端分离电商系统需求文档

## 1. 项目概述

### 1.1 项目背景
基于若依 (RuoYi-Vue-Plus) 前后端分离框架构建的一套完整电商系统，适用于中小型电商业务场景。

### 1.2 技术栈
- **后端**: Spring Boot 2.7.x + MyBatis Plus + Redis + MySQL 8.0
- **前端**: Vue 3 + TypeScript + Element Plus + Pinia
- **其他**: RabbitMQ (消息队列)、MinIO (文件存储)、JWT (认证)

### 1.3 开发规范
- 后端遵循若依标准规范，模块划分清晰
- 前端使用 Vite 构建，TypeScript 强类型
- 代码格式：后端 Checkstyle，前端 Prettier + ESLint

---

## 2. 功能模块划分

### 2.1 后台管理端

#### 2.1.1 商品管理
- **商品分类**: 树形结构，支持多级分类
- **商品规格**: SKU 管理（颜色、尺寸等）
- **商品列表**: 增删改查、上下架、批量操作
- **商品详情**: 标题、描述、轮播图、规格参数
- **商品库存**: 库存预警、库存调整、库存流水

#### 2.1.2 订单管理
- **订单列表**: 状态筛选、订单详情、发货操作
- **订单状态**: 待付款 → 待发货 → 已发货 → 已完成 / 已取消
- **订单发货**: 物流单号、物流公司、批量发货
- **订单评价**: 查看用户评价、回复评价

#### 2.1.3 用户管理
- **用户列表**: 基本信息、消费统计、账户状态
- **用户标签**: 会员等级、偏好标签
- **用户资产**: 余额、积分、优惠券

#### 2.1.4 营销活动
- **优惠券**: 创建、发放、使用记录
- **秒杀活动**: 活动时间、库存、限购数量
- **满减优惠**: 满多少减多少配置

#### 2.1.5 内容管理
- **首页配置**: Banner 轮播图、推荐位
- **商品详情**: 富文本编辑器配置
- **公告管理**: 系统公告、活动通知

#### 2.1.6 系统管理
- **角色权限**: RBAC 模型，按钮级权限
- **菜单管理**: 动态菜单配置
- **操作日志**: 审计日志记录
- **数据字典**: 状态枚举、下拉选项

---

### 2.2 前台用户端

#### 2.2.1 商品浏览
- **商品列表**: 分类筛选、排序、搜索
- **商品详情**: 规格选择、库存显示、评价展示
- **商品搜索**: 关键词搜索、热门搜索

#### 2.2.2 购物车
- **购物车**: 添加商品、数量修改、删除商品
- **价格计算**: 实时计算总价、优惠抵扣

#### 2.2.3 订单中心
- **下单**: 地址选择、优惠抵扣、提交订单
- **订单列表**: 状态筛选、订单详情、物流跟踪
- **订单操作**: 确认收货、申请售后、删除订单

#### 2.2.4 用户中心
- **个人信息**: 基本信息、头像修改、密码修改
- **收货地址**: 地址管理、默认地址
- **我的收藏**: 商品收藏、地址收藏
- **我的足迹**: 浏览历史
- **账户资产**: 余额、积分、优惠券

#### 2.2.5 个人中心
- **客服咨询**: 在线聊天功能
- **帮助中心**: 常见问题、使用说明

---

## 3. 数据库设计 (核心表)

### 3.1 商品相关
```sql
-- 商品分类表
CREATE TABLE `ecy_category` (
  `category_id` bigint PRIMARY KEY COMMENT '分类 ID',
  `parent_id` bigint DEFAULT 0 COMMENT '父分类 ID',
  `name` varchar(64) NOT NULL COMMENT '分类名称',
  `icon` varchar(255) DEFAULT NULL COMMENT '分类图标',
  `sort` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态 1 启用 0 禁用'
) COMMENT='商品分类表';

-- 商品表
CREATE TABLE `ecy_product` (
  `product_id` bigint PRIMARY KEY COMMENT '商品 ID',
  `category_id` bigint NOT NULL COMMENT '分类 ID',
  `title` varchar(128) NOT NULL COMMENT '商品标题',
  `subtitle` varchar(255) DEFAULT NULL COMMENT '副标题',
  `main_image` varchar(500) COMMENT '主图',
  `images` json COMMENT '轮播图',
  `description` text COMMENT '商品详情',
  `price` decimal(10,2) NOT NULL COMMENT '销售价格',
  `market_price` decimal(10,2) DEFAULT NULL COMMENT '市场价',
  `stock` int DEFAULT 0 COMMENT '库存',
  `sales` int DEFAULT 0 COMMENT '销量',
  `status` tinyint DEFAULT 0 COMMENT '状态 0 未上架 1 已上架 2 已下架',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='商品表';

-- 商品规格 (SKU) 表
CREATE TABLE `ecy_sku` (
  `sku_id` bigint PRIMARY KEY COMMENT 'SKU ID',
  `product_id` bigint NOT NULL COMMENT '商品 ID',
  `specs` json COMMENT '规格 (如{"颜色":"红色","尺寸":"L"})',
  `price` decimal(10,2) NOT NULL COMMENT 'SKU 价格',
  `stock` int DEFAULT 0 COMMENT '库存',
  `image` varchar(500) DEFAULT NULL COMMENT 'SKU 图片'
) COMMENT='商品规格表';

-- 商品规格参数表
CREATE TABLE `ecy_product_spec` (
  `spec_id` bigint PRIMARY KEY COMMENT '规格 ID',
  `product_id` bigint NOT NULL COMMENT '商品 ID',
  `name` varchar(64) NOT NULL COMMENT '规格名',
  `value` varchar(128) NOT NULL COMMENT '规格值'
) COMMENT='商品规格参数表';
```

### 3.2 订单相关
```sql
-- 订单表
CREATE TABLE `ecy_order` (
  `order_id` bigint PRIMARY KEY COMMENT '订单 ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号 (唯一)',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总额',
  `discount_amount` decimal(10,2) DEFAULT 0 COMMENT '优惠金额',
  `pay_amount` decimal(10,2) NOT NULL COMMENT '实付金额',
  `status` tinyint DEFAULT 0 COMMENT '订单状态 0 待付款 1 待发货 2 已发货 3 已完成 -1 已取消',
  `payment_method` tinyint DEFAULT NULL COMMENT '支付方式 1 余额 2 微信 3 支付宝',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `delivery_company` varchar(100) DEFAULT NULL COMMENT '物流公司',
  `delivery_no` varchar(100) DEFAULT NULL COMMENT '物流单号',
  `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认收货时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '订单备注',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='订单表';

-- 订单明细表
CREATE TABLE `ecy_order_item` (
  `item_id` bigint PRIMARY KEY COMMENT '明细 ID',
  `order_id` bigint NOT NULL COMMENT '订单 ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  `product_id` bigint NOT NULL COMMENT '商品 ID',
  `title` varchar(128) NOT NULL COMMENT '商品标题',
  `image` varchar(500) NOT NULL COMMENT '商品图片',
  `specs` json COMMENT '规格',
  `price` decimal(10,2) NOT NULL COMMENT '购买单价',
  `quantity` int NOT NULL COMMENT '购买数量',
  `subtotal` decimal(10,2) NOT NULL COMMENT '小计金额'
) COMMENT='订单明细表';
```

### 3.3 用户资产相关
```sql
-- 用户表
CREATE TABLE `ecy_user` (
  `user_id` bigint PRIMARY KEY COMMENT '用户 ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像',
  `balance` decimal(10,2) DEFAULT 0 COMMENT '账户余额',
  `integral` int DEFAULT 0 COMMENT '积分',
  `level_id` bigint DEFAULT NULL COMMENT '会员等级 ID',
  `status` tinyint DEFAULT 1 COMMENT '状态 1 正常 0 禁用',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='用户表';

-- 收货地址表
CREATE TABLE `ecy_user_address` (
  `address_id` bigint PRIMARY KEY COMMENT '地址 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `receiver_name` varchar(64) NOT NULL COMMENT '收货人',
  `receiver_phone` varchar(20) NOT NULL COMMENT '手机号',
  `province` varchar(64) NOT NULL COMMENT '省份',
  `city` varchar(64) NOT NULL COMMENT '城市',
  `district` varchar(64) NOT NULL COMMENT '区县',
  `detail` varchar(255) NOT NULL COMMENT '详细地址',
  `is_default` tinyint DEFAULT 0 COMMENT '是否默认 1 是 0 否'
) COMMENT='收货地址表';

-- 优惠券表
CREATE TABLE `ecy_coupon` (
  `coupon_id` bigint PRIMARY KEY COMMENT '优惠券 ID',
  `name` varchar(128) NOT NULL COMMENT '优惠券名称',
  `type` tinyint NOT NULL COMMENT '类型 1 满减 2 折扣',
  `condition` decimal(10,2) DEFAULT NULL COMMENT '满多少元可用',
  `discount` decimal(10,2) NOT NULL COMMENT '优惠金额/折扣',
  `total_num` int DEFAULT 0 COMMENT '发放总量',
  `remain_num` int DEFAULT 0 COMMENT '剩余数量',
  `start_time` datetime COMMENT '开始时间',
  `end_time` datetime COMMENT '结束时间',
  `status` tinyint DEFAULT 1 COMMENT '状态 1 启用 0 禁用'
) COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE `ecy_user_coupon` (
  `id` bigint PRIMARY KEY COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券 ID',
  `coupon_code` varchar(32) NOT NULL COMMENT '优惠码',
  `status` tinyint DEFAULT 0 COMMENT '状态 0 未使用 1 已使用 2 已过期',
  `used_time` datetime DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint DEFAULT NULL COMMENT '使用的订单 ID',
  `get_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间'
) COMMENT='用户优惠券表';
```

---

## 4. 后端开发任务

### 4.1 基础框架搭建 (1-2 天)
- ✅ 基于若依后端框架创建项目
- ✅ 创建数据库和表结构
- ✅ 配置多数据源、Redis、RabbitMQ
- ✅ 创建基础 Entity、Mapper、Service、Controller 结构

### 4.2 商品模块开发 (3-4 天)
- **分类管理**: 树形结构 API、分类 CRUD
- **商品管理**: 商品 CRUD、上下架、图片上传
- **SKU 管理**: 规格管理、库存管理
- **商品搜索**: 关键词搜索、分类筛选、排序
- **商品详情**: 完整商品信息接口

### 4.3 订单模块开发 (4-5 天)
- **购物车**: 添加商品、数量修改、删除、价格计算
- **订单创建**: 订单生成、库存扣减、优惠券抵扣
- **订单列表**: 分页查询、状态筛选、订单详情
- **订单操作**: 发货、取消订单、确认收货
- **订单取消**: 支付超时自动取消

### 4.4 用户模块开发 (2-3 天)
- **用户注册登录**: 手机号注册、JWT 登录
- **用户信息**: 个人信息、头像、收货地址管理
- **账户资产**: 余额、积分、优惠券管理
- **会员等级**: 等级配置、等级权益

### 4.5 营销模块开发 (3-4 天)
- **优惠券**: 创建、发放、使用、过期
- **秒杀活动**: 秒杀商品、库存预扣、抢购逻辑
- **满减优惠**: 订单金额计算、优惠自动抵扣

### 4.6 内容管理 (1-2 天)
- **首页配置**: Banner、推荐位
- **公告管理**: 系统公告
- **商品详情**: 富文本存储

### 4.7 系统管理 (集成若依框架)
- **角色权限**: 角色配置、数据权限
- **菜单管理**: 动态菜单
- **操作日志**: 日志记录

---

## 5. 前端开发任务

### 5.1 后台管理端 (若依框架)
- **页面结构**: 复用若依布局、菜单、权限
- **商品管理页**: 列表、新增/编辑、分类树、SKU 管理
- **订单管理页**: 列表、详情、发货操作
- **用户管理页**: 用户列表、详情、资产查看
- **营销管理页**: 优惠券配置、秒杀配置
- **内容管理页**: Banner 配置、公告配置

### 5.2 前台用户端 (Vue3 SPA)
- **首页**: Banner 轮播、分类导航、推荐商品
- **商品列表**: 搜索、筛选、排序、分页
- **商品详情**: 轮播图、规格选择、库存显示、评价
- **购物车**: 选择、数量调整、价格计算
- **下单**: 地址选择、优惠抵扣、确认订单
- **订单中心**: 订单列表、订单详情、物流跟踪
- **用户中心**: 个人信息、收货地址、我的收藏
- **会员中心**: 会员等级、优惠券、积分

---

## 6. 接口设计原则

### 6.1 RESTful 规范
- 资源命名: `/api/ecom/product`, `/api/ecom/order`
- HTTP 方法：GET(查询), POST(新增), PUT(修改), DELETE(删除)
- 统一响应格式：`{code, msg, data}`

### 6.2 认证授权
- 使用 JWT 进行用户认证
- Token 在 Header 中传递：`Authorization: Bearer <token>`
- 后台接口还需角色权限验证

### 6.3 接口版本
- 统一前缀：`/api/ecom/v1`
- 便于后续版本迭代

---

## 7. 开发计划

### Phase 1: 基础框架搭建 (3 天)
- Day 1: 项目初始化、数据库设计、基础代码生成
- Day 2: 商品模块后端开发
- Day 3: 商品模块前端开发

### Phase 2: 订单和用户模块 (7 天)
- Day 4-5: 用户模块后端开发
- Day 6-7: 用户模块前端开发
- Day 8-10: 订单模块后端开发
- Day 11-12: 订单模块前端开发

### Phase 3: 营销和内容模块 (5 天)
- Day 13-14: 优惠券模块
- Day 15-16: 秒杀模块
- Day 17: 内容管理模块

### Phase 4: 测试和优化 (5 天)
- Day 18-19: 接口测试、联调
- Day 20-21: 性能优化、Bug 修复
- Day 22: 部署准备、文档编写

**总工期：约 4 周**

---

## 8. 下一步

如果你确认这个方案，我们可以：
1. **先开发后端基础框架和商品模块**
2. **再开发订单和用户模块**
3. **最后开发营销和内容模块**

每个模块开发完成后我会告诉你，方便你测试和反馈。

准备好了吗？我们从**后端基础框架搭建**开始？🚀
