# 电商系统后端 (基于若依框架)

## 项目结构

```
ecommerce-backend/
├── src/main/java/com/ruoyi/ecommerce/
│   ├── category/          # 商品分类模块
│   │   ├── entity/        # 实体类
│   │   ├── mapper/        # 数据访问层
│   │   ├── service/       # 业务逻辑层
│   │   │   ├── impl/      # 实现类
│   │   └── controller/    # 控制器
│   ├── product/           # 商品模块
│   ├── sku/               # 规格 SKU 模块
│   ├── order/             # 订单模块
│   ├── user/              # 用户模块
│   ├── coupon/            # 优惠券模块
│   ├── config/            # 配置类
│   └── common/            # 通用工具类
├── src/main/resources/
│   ├── mapper/            # MyBatis 映射文件
│   └── application.yml    # 配置文件
└── pom.xml                # Maven 依赖

ecommerce-frontend/
├── src/
│   ├── api/ecommerce/     # 电商 API 接口
│   │   ├── category.js
│   │   └── product.js
│   └── views/ecommerce/   # 电商页面
│       ├── category/
│       │   └── Category.vue
│       └── product/
│           └── Product.vue
```

## 已完成功能

### ✅ 后端 (Phase 1-2 完成)

#### 1. 商品分类模块
- **接口列表：**
  - `GET /category/list` - 查询分类树形结构
  - `GET /category/enabled` - 查询启用的分类
  - `GET /category/{id}` - 查询分类详情
  - `POST /category` - 新增分类
  - `PUT /category` - 修改分类
  - `DELETE /category/{id}` - 删除分类
  - `DELETE /category` - 批量删除分类

- **功能特点：**
  - 树形结构支持 (无限级)
  - 删除前检查子分类
  - 父分类状态验证
  - 完整的权限控制

#### 2. 商品模块
- **接口列表：**
  - `GET /product/page` - 分页查询商品列表
  - `GET /product/list` - 查询商品列表
  - `GET /product/{id}` - 查询商品详情
  - `POST /product` - 新增商品
  - `PUT /product` - 修改商品
  - `DELETE /product/{id}` - 删除商品
  - `DELETE /product` - 批量删除商品
  - `PUT /product/{id}/on-shelf` - 上架商品
  - `PUT /product/{id}/off-shelf` - 下架商品
  - `GET /product/ranking` - 热销商品排行
  - `GET /product/search` - 搜索商品

- **功能特点：**
  - 分页查询
  - 分类筛选
  - 关键词搜索
  - 状态管理 (上架/下架)
  - 销量统计

### ✅ 前端 (Phase 3 完成)

#### 1. 分类管理页面
- 树形结构展示
- 子分类列表
- 新增/修改/删除
- 状态切换

#### 2. 商品管理页面
- 分页列表
- 搜索筛选
- 新增/修改
- 上架/下架/删除
- 热销排行

---

## 待开发功能

### ⏳ SKU 管理模块 (Phase 4)
- SKU 实体类、Service、Controller
- SKU 创建、修改、删除
- SKU 库存管理
- 前端 SKU 配置页面

### ⏳ 用户模块 (Phase 5)
- 用户注册登录
- 收货地址管理
- 账户资产

### ⏳ 订单模块 (Phase 6)
- 购物车功能
- 订单创建
- 订单列表/详情
- 订单状态流转

### ⏳ 营销模块 (Phase 7)
- 优惠券管理
- 满减优惠
- 秒杀活动

---

## 技术栈

### 后端
- Spring Boot 2.7.x
- MyBatis Plus 3.5.x
- MySQL 8.0
- Redis
- JWT

### 前端
- Vue 3
- Element Plus
- Axios
- Pinia

---

## 快速开始

### 1. 数据库初始化
```bash
# 执行建表脚本
mysql -u root -p < database/01-create-schema.sql
```

### 2. 后端启动
```bash
# 确保若依后端已启动
cd ecommerce-backend
mvn spring-boot:run
```

### 3. 前端集成
```bash
# 复制前端文件到若依前端项目
cp -r ecommerce-frontend/src/views/ecommerce /path/to/ruoyi-vue-plus/ui/src/views/
cp -r ecommerce-frontend/src/api/ecommerce /path/to/ruoyi-vue-plus/ui/src/api/

# 在路由中添加模块菜单
# 在 api 目录添加 ecommerce/index.js
```

---

## API 文档

使用 Swagger 查看完整 API 文档：
```
http://localhost:8080/doc.html
```

---

## 下一步计划

1. ✅ 商品分类模块 - **已完成**
2. ✅ 商品管理模块 - **已完成**
3. ⏳ SKU 管理模块 - **进行中**
4. ⏳ 用户模块
5. ⏳ 订单模块
6. ⏳ 营销模块

---

## 开发日志

**2026-03-12**
- ✅ 创建数据库表结构
- ✅ 完成分类管理模块 (后端 + 前端)
- ✅ 完成商品管理模块 (后端 + 前端)
- ✅ 创建项目结构和文档

**下一步：** 开发 SKU 管理模块
