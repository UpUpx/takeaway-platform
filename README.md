# 外卖平台 - Spring Boot + Vue 3

一个基于Spring Boot和Vue 3的前后端分离外卖平台项目。

## 功能特性

- 用户注册登录（JWT认证）
- 商品管理（增删查）
- 购物车功能
- 订单管理

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Data JPA
- Spring Security + JWT
- MySQL
- Lombok

### 前端
- Vue 3
- Element Plus
- Axios
- Vue Router
- Vite

## 快速开始

### 1. 数据库准备

创建MySQL数据库：

```sql
CREATE DATABASE takeaway CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 后端启动

```bash
# 修改 src/main/resources/application.yml 中的数据库配置
# 然后运行
mvn spring-boot:run
```

后端将在 http://localhost:8080 启动

### 3. 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端将在 http://localhost:3000 启动

## API接口

### 认证
- POST `/api/auth/register` - 用户注册
- POST `/api/auth/login` - 用户登录

### 商品
- GET `/api/products` - 获取商品列表
- POST `/api/products` - 创建商品

### 购物车
- GET `/api/cart/{userId}` - 获取购物车
- POST `/api/cart` - 添加到购物车
- DELETE `/api/cart/{userId}` - 清空购物车

### 订单
- POST `/api/orders` - 创建订单
- GET `/api/orders/{userId}` - 获取用户订单

## 项目结构

```
takeaway-platform/
├── src/main/java/com/takeaway/
│   ├── controller/      # 控制器层
│   ├── service/         # 服务层
│   ├── repository/      # 数据访问层
│   ├── entity/          # 实体类
│   ├── config/          # 配置类
│   └── dto/             # 数据传输对象
├── frontend/
│   ├── src/
│   │   ├── views/       # 页面组件
│   │   ├── api/         # API接口
│   │   └── router/      # 路由配置
│   └── package.json
└── pom.xml
```

## 注意事项

1. 首次运行前需要创建数据库
2. JWT密钥需要在生产环境中修改
3. 数据库表会自动创建（ddl-auto: update）
