# Lab 02 – Database & RESTful API CRUD cho 2 Microservices
Đề tài: **Quản lý bán hàng**

```
hotenkhongdau-microservices/
├── backend/
│   ├── product-service/   (MySQL – cổng 8081 – DB: product_db)
│   └── order-service/     (MySQL – cổng 8082 – DB: order_db)
├── frontend/
│   ├── admin/
│   └── client/
├── postman/Lab02.postman_collection.json
├── .gitignore
└── README.md
```

## 1. Chuẩn bị
1. Cài JDK 17+, Maven, MySQL (XAMPP dùng được), Postman.
2. Hai service dùng chung MySQL Server nhưng mỗi service có database riêng:
   `product_db` và `order_db`. MySQL tự tạo các database này khi khởi động.
3. Trong mỗi service, copy `.env.example` thành `.env` rồi điền mật khẩu thật:
   - `backend/product-service/.env` → `MYSQL_USER`, `MYSQL_PASSWORD`
   - `backend/order-service/.env` → `MYSQL_USER`, `MYSQL_PASSWORD`

   (`.env` đã nằm trong `.gitignore`, không được đưa lên GitHub.)

## 2. Chạy (mỗi service một terminal, đứng trong thư mục service)
```
cd backend/product-service
mvn clean compile
mvn spring-boot:run
```
```
cd backend/order-service
mvn clean compile
mvn spring-boot:run
```
Hibernate tự tạo bảng nhờ `spring.jpa.hibernate.ddl-auto=update` (chỉ dùng khi học/phát triển).

Nếu MySQL dùng cổng khác 3306, cập nhật URL trong `application.properties` của service tương ứng.

## 3. Database
| Service | Database | Bảng |
|---|---|---|
| Product Service (8081) | product_db (MySQL) | categories, brands, products, product_images |
| Order Service (8082) | order_db (MySQL) | orders, order_items, carts, cart_items |

Hai service **không truy cập DB của nhau**. `order_items.product_id` và `orders.customer_id` chỉ là
tham chiếu mềm (không có khóa ngoại); việc kiểm tra tồn tại/lấy giá từ Product Service sẽ làm ở Lab 03.

## 4. API
### Product Service – http://localhost:8081
| Method | URL | Mô tả |
|---|---|---|
| GET/POST | /api/categories | Danh sách / thêm loại |
| GET/PUT/DELETE | /api/categories/{id} | Xem / sửa / xóa loại |
| GET/POST | /api/brands | Danh sách / thêm thương hiệu |
| GET/PUT/DELETE | /api/brands/{id} | Xem / sửa / xóa thương hiệu |
| GET | /api/products?keyword=&categoryId= | Danh sách, tìm kiếm, lọc theo loại |
| POST | /api/products | Thêm sản phẩm (kèm `category.id`, `brand.id`) |
| GET/PUT/DELETE | /api/products/{id} | Xem / sửa / xóa sản phẩm |
| GET/POST | /api/products/{productId}/images | Ảnh của sản phẩm |
| PUT/DELETE | /api/product-images/{id} | Sửa / xóa ảnh |

### Order Service – http://localhost:8082
| Method | URL | Mô tả |
|---|---|---|
| GET | /api/orders?status=&customerId= | Danh sách, lọc theo trạng thái/khách |
| POST | /api/orders | Tạo đơn (server tự tính subtotal, total) |
| GET/PUT/DELETE | /api/orders/{id} | Xem / sửa (chỉ PENDING) / xóa (PENDING, CANCELLED) |
| PATCH | /api/orders/{id}/status | Đổi trạng thái: `{"status":"CONFIRMED"}` |
| GET | /api/carts/customer/{customerId} | Xem giỏ (tự tạo nếu chưa có) |
| POST | /api/carts/customer/{customerId}/items | Thêm sản phẩm vào giỏ |
| PUT | /api/carts/customer/{customerId}/items/{itemId} | Đổi số lượng `{"quantity":3}` |
| DELETE | /api/carts/customer/{customerId}/items/{itemId} | Xóa 1 mục |
| DELETE | /api/carts/customer/{customerId} | Xóa toàn bộ giỏ |

Luồng trạng thái đơn: `PENDING → CONFIRMED → SHIPPING → COMPLETED`; `PENDING/CONFIRMED → CANCELLED`.

Truy cập cổng gốc `http://localhost:8081` hoặc `http://localhost:8082` có thể trả Whitelabel 404;
đây là REST API, hãy mở một endpoint như `http://localhost:8081/api/products` để kiểm tra.

Mã lỗi: 400 (dữ liệu sai), 404 (không tồn tại), 409 (trùng/sai trạng thái).

## 5. Kiểm thử bằng Postman
Import `postman/Lab02.postman_collection.json`. Có thể chạy toàn bộ collection theo thứ tự:
Product Service (Categories → Brands → Products → Product Images → Cleanup), sau đó
Order Service (Orders → Carts). Collection tự lưu ID vừa tạo và kiểm tra HTTP status cho từng request.
Các request Cleanup xóa dữ liệu thử do collection tạo ra.

Frontend demo tĩnh nằm trong `frontend/index.html`; mở file này trong trình duyệt sau khi Product Service chạy.

## 6. Git / GitHub
```
git init
git branch -M main
git config user.name
git config user.email
git add .
git commit -m "Khoi tao do an Microservices"
git remote add origin https://github.com/USERNAME/hotenkhongdau-microservices.git
git push -u origin main
```
Các commit gợi ý tiếp theo: `Lab02 - Product Service CRUD`, `Lab02 - Order Service CRUD`.
Kiểm tra trên GitHub: **không có file `.env`**.
