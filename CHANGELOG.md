# Changelog

所有版本变更记录遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/) 规范，版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

格式：`主版本.次版本.修订号`
- 主版本：不兼容的 API 变更
- 次版本：向下兼容的新功能
- 修订号：向下兼容的问题修复

---

## [Unreleased]

## [0.2.0] - 2026-05-17

### 新增
- 多租户支持：商家可自助注册（role = MERCHANT）
- 商家独立后台：菜品管理（增删改）、订单管理（接单/发货）
- 新增 `/api/merchant/**` 接口，权限限定 MERCHANT/ADMIN 角色
- 商品列表支持按商家筛选，商品卡片显示商家名称（可点击筛选）
- `DataInitializer` 自动创建演示商家 `merchant1 / 123456`，并将存量 `merchantId=null` 的商品回填至该商家
- 顾客订单页、商家订单页每 5 秒自动轮询刷新，无需手动刷新页面

### 变更
- `Product` 新增 `merchantId` 字段，商品归属商家
- `Order` 新增 `merchantId` 字段
- 登录后按角色跳转：USER → `/`，MERCHANT → `/merchant`，ADMIN → `/admin`
- 注册页新增角色选择（顾客/商家），注册后自动登录并跳转对应页面
- 导航栏对 MERCHANT/ADMIN 隐藏顾客专属链接（商品/购物车/我的订单）

### 修复
- `OrderService.createOrder` 下单时自动从购物车商品中推导 `merchantId`，修复商家订单页无数据的问题
- `Products.vue` 中 `filteredList` computed 声明缺失导致的 `'return' outside of function` 编译错误
- 顾客端「确认收货」按钮改为仅在订单状态为 `DELIVERING`（商家已发货）时显示，之前错误地在 `PAID` 状态即显示

## [0.1.0] - 2026-05-17

### 新增
- 用户注册/登录（JWT 认证）
- 商品列表展示与管理（增删查）
- 购物车功能（添加、清空）
- 订单创建与查询
- 管理员后台（用户管理、商品管理、订单管理、数据看板）
- 数据初始化（DataInitializer 自动填充测试数据）
- 前端：Vue 3 + Element Plus，含管理员布局与普通用户视图
- JWT 过滤器与 Spring Security 集成

[Unreleased]: https://github.com/UpUpx/takeaway-platform/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/UpUpx/takeaway-platform/releases/tag/v0.1.0
