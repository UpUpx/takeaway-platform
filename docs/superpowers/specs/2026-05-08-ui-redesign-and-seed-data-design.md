# UI Redesign & Seed Data Design Spec

## Overview

Redesign the takeaway platform frontend to match popular Chinese food delivery app aesthetics (Shopee-style warm orange-red gradient), and add backend seed data so the app is non-empty on first launch.

## Visual System

### Color Palette
- Primary gradient: `#FF6034 → #FF3C00` (warm orange-red)
- Page background: `#FFF8F5` (warm off-white)
- Card background: `#FFFFFF` with light shadow
- Primary text: `#333333`
- Secondary text: `#999999`
- Success/complete: `#52C41A`
- Info/pending: `#1890FF`
- Warning/unpaid: `#FF6034`

### Typography
- Page title: 18px bold
- Product name: 15px bold
- Description/price: 13px regular

---

## Navigation (Top Bar)

- Orange-red gradient background, white text
- Logo: 🍜 + app name on the left
- Nav links: 商品 / 购物车 / 我的订单
- Cart icon shows item count badge (red dot)
- Active page has white underline indicator
- Logout button on the right

---

## Pages

### Login Page
- Centered card layout
- Top section: orange-red gradient banner with logo
- Form: username + password fields
- Two buttons: 登录 (primary) + 注册 (secondary)
- Clean, minimal

### Products Page (/)
- Page header: "商品列表" + search input on the right
- Product list: horizontal card layout (B style)
  - Left: 60×60px placeholder image (colored square with emoji)
  - Right: product name (bold), description (gray), price (orange-red), stock count
  - Far right: "+ 加入购物车" button (orange-red)
- Loading state: skeleton cards
- Empty state: 🍽️ icon + "暂时没有商品" + "商家正在努力备货中"

### Cart Page (/cart)
- Page header: "我的购物车"
- Table columns: 商品名称 / 单价 / 数量(−/+) / 小计 / 操作(删除)
- Footer row: "共 N 件商品" + "合计: ¥XX" + "立即结算 →" button
- Empty state: 🛒 icon + "购物车空空如也" + "快去挑选你喜欢的美食吧" + [去点餐] button

### Orders Page (/orders)
- Page header: "我的订单"
- Order cards (one per order):
  - Header row: 订单 #ID + 创建时间 + status tag (color-coded)
  - Body: 收货地址
  - Footer: 合计: ¥XX + 操作按钮（按状态显示）
- **Order status flow**: `PENDING_PAYMENT` → `PAID` → `DONE`
- **Status colors**: 待支付=orange, 已支付/待配送=blue, 已完成=green
- **Action buttons by status**:
  - `PENDING_PAYMENT`: 显示"去支付"按钮（橙红色）
  - `PAID`: 显示"确认收货"按钮（蓝色）
  - `DONE`: 无按钮
- **Payment dialog** (triggered by "去支付"):
  - Modal with order amount displayed
  - Payment method selector: 微信支付 / 支付宝 / 余额支付
  - Confirm button → calls `POST /api/orders/{id}/pay` → status becomes `PAID`
  - Success toast + order card updates in place
- Empty state: 📦 icon + "还没有订单" + "去选购美食，开始你的第一单" + [去点餐] button

---

## Payment Feature

### Order Status Enum
| Value | Label | Color |
|-------|-------|-------|
| `PENDING_PAYMENT` | 待支付 | orange `#FF6034` |
| `PAID` | 待配送 | blue `#1890FF` |
| `DONE` | 已完成 | green `#52C41A` |

### Backend API
| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/orders/{id}/pay` | Mark order as PAID (simulate payment) |
| `POST` | `/api/orders/{id}/complete` | Mark order as DONE (confirm receipt) |

### Payment Dialog UI
- Triggered by clicking "去支付" on a PENDING_PAYMENT order
- Shows: order ID, amount, payment method radio group
- Payment methods: 微信支付 🟢 / 支付宝 🔵 / 余额支付 💰
- On confirm: calls pay API, closes dialog, updates order status in list

---

## Backend Seed Data (DataInitializer)

Runs on application startup. Checks if `products` table is empty; if so, inserts 10 sample products. Also checks if demo user exists; if not, creates one.

### Demo User
- Username: `demo`
- Password: `123456` (BCrypt encoded)

### Sample Products

| Name | Description | Price | Stock | Category |
|------|-------------|-------|-------|----------|
| 黄焖鸡米饭 | 鲜嫩鸡肉，浓郁酱汁，配米饭 | 18.00 | 50 | 主食 |
| 红烧牛肉面 | 慢炖牛肉，汤底浓郁 | 22.00 | 40 | 主食 |
| 扬州炒饭 | 蛋炒饭，粒粒分明 | 16.00 | 60 | 主食 |
| 炸鸡腿 | 外酥里嫩，香辣可口 | 15.00 | 80 | 小吃 |
| 薯条（大份） | 金黄酥脆，搭配番茄酱 | 8.00 | 100 | 小吃 |
| 煎饺（8个） | 皮薄馅足，底部金黄 | 12.00 | 70 | 小吃 |
| 珍珠奶茶 | 台式经典，Q弹珍珠 | 12.00 | 200 | 饮料 |
| 可乐（大杯） | 冰镇可口可乐 | 6.00 | 150 | 饮料 |
| 鲜榨橙汁 | 新鲜橙子现榨 | 10.00 | 80 | 饮料 |
| 芒果布丁 | 香甜芒果，嫩滑布丁 | 10.00 | 60 | 甜品 |

---

## Files Changed

| File | Action |
|------|--------|
| `frontend/src/views/Login.vue` | Modify — redesign with gradient banner |
| `frontend/src/views/Products.vue` | Modify — horizontal cards, empty/loading states |
| `frontend/src/views/Cart.vue` | Modify — table with quantity controls, empty state |
| `frontend/src/views/Orders.vue` | Modify — card layout, status tags, empty state |
| `frontend/src/App.vue` | Modify — gradient nav bar, cart badge |
| `src/main/java/com/takeaway/config/DataInitializer.java` | Create — seed data on startup |

---

## Merchant Admin Panel

### Overview

A role-based admin panel at `/admin` for merchants to manage products, orders, users, and view stats. Access restricted to users with `role = ADMIN`.

### Role System

- `User` entity gains a `role` field: `USER` (default) or `ADMIN`
- JWT token embeds the role claim
- Login response includes `role` field stored in `localStorage`
- Frontend route guard: `/admin/*` redirects to `/login` if `role !== 'ADMIN'`
- Backend: `/api/admin/**` endpoints require ADMIN role via Spring Security

### Order Status Flow (Updated)

```
PENDING_PAYMENT → PAID → ACCEPTED → DELIVERING → DONE
  (user pays)   (merchant accepts) (merchant ships) (user confirms)
```

| Status | Label | Color | Actor |
|--------|-------|-------|-------|
| `PENDING_PAYMENT` | 待支付 | orange `#FF6034` | — |
| `PAID` | 待接单 | blue `#1890FF` | merchant |
| `ACCEPTED` | 待配送 | purple `#722ED1` | merchant |
| `DELIVERING` | 配送中 | cyan `#13C2C2` | — |
| `DONE` | 已完成 | green `#52C41A` | — |

### Admin Pages

#### `/admin/dashboard` — 数据概览
- Today's order count, today's revenue, pending orders count (PAID status)
- API: `GET /api/admin/stats`

#### `/admin/products` — 菜品管理
- Table: name, description, price, stock, actions (edit / delete)
- Add button opens create dialog; row edit button opens edit dialog
- API: `GET /api/products`, `POST /api/products`, `PUT /api/admin/products/{id}`, `DELETE /api/admin/products/{id}`

#### `/admin/orders` — 订单管理
- Table: order ID, user ID, amount, status, address, create time, actions
- Status filter tabs: 全部 / 待接单 / 待配送 / 配送中 / 已完成
- Action buttons by status:
  - `PAID` → "接单" button → `POST /api/admin/orders/{id}/accept` → `ACCEPTED`
  - `ACCEPTED` → "发货" button → `POST /api/admin/orders/{id}/deliver` → `DELIVERING`
- API: `GET /api/admin/orders`

#### `/admin/users` — 用户列表
- Read-only table: ID, username, phone, address, role
- API: `GET /api/admin/users`

### Admin Layout

- Sidebar navigation with links to the 4 pages
- Top bar shows "商家管理后台" + logout button
- Separate from customer layout (no top nav bar)

### Backend New APIs

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/admin/stats` | Today's orders count, revenue, pending count |
| `GET` | `/api/admin/orders` | All orders |
| `POST` | `/api/admin/orders/{id}/accept` | PAID → ACCEPTED |
| `POST` | `/api/admin/orders/{id}/deliver` | ACCEPTED → DELIVERING |
| `PUT` | `/api/admin/products/{id}` | Update product |
| `DELETE` | `/api/admin/products/{id}` | Delete product (moved from public) |
| `GET` | `/api/admin/users` | All users |

### Seed Data Update

`DataInitializer` also creates an admin user on startup:
- Username: `admin`
- Password: `admin123` (BCrypt encoded)
- Role: `ADMIN`

### New/Modified Files

| File | Action |
|------|--------|
| `src/main/java/com/takeaway/entity/User.java` | Modify — add `role` field |
| `src/main/java/com/takeaway/config/JwtUtil.java` | Modify — embed role in token, expose extractRole |
| `src/main/java/com/takeaway/config/JwtAuthFilter.java` | Modify — set role as granted authority |
| `src/main/java/com/takeaway/config/SecurityConfig.java` | Modify — restrict `/api/admin/**` to ROLE_ADMIN |
| `src/main/java/com/takeaway/config/DataInitializer.java` | Modify — seed admin user |
| `src/main/java/com/takeaway/controller/AdminController.java` | Create — all admin endpoints |
| `src/main/java/com/takeaway/service/AdminService.java` | Create — stats, order transitions, user list |
| `src/main/java/com/takeaway/controller/AuthController.java` | Modify — include role in login response |
| `frontend/src/api/index.js` | Modify — add admin API calls |
| `frontend/src/router/index.js` | Modify — add `/admin/*` routes with guard |
| `frontend/src/views/admin/AdminLayout.vue` | Create — sidebar + top bar shell |
| `frontend/src/views/admin/Dashboard.vue` | Create — stats overview |
| `frontend/src/views/admin/AdminProducts.vue` | Create — product CRUD |
| `frontend/src/views/admin/AdminOrders.vue` | Create — order management |
| `frontend/src/views/admin/AdminUsers.vue` | Create — user list |
| `src/test/java/com/takeaway/AdminControllerTest.java` | Create — integration tests |
