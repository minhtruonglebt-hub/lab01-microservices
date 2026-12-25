# Lab 03 – Cửa hàng đồ thể thao Sân Cỏ Sport

Để so sánh Lab 04, gửi `POST http://localhost:8082/api/demo/order/sync` (khoảng 6 giây), `POST http://localhost:8082/api/demo/order` (khoảng 1 giây) và `POST http://localhost:8082/api/demo/order/message` (gửi String vào queue `lab04.email.demo`). Xem tên luồng trong terminal. Các endpoint này dùng để mô phỏng.

Lab 04 bổ sung xử lý nền `@Async` tại `POST /api/demo/order` (Order Service, mô phỏng 1 giây xử lý đơn và 5 giây gửi email) và luồng sự kiện JSON RabbitMQ giữa Order Service và Notification Service. Sự kiện `OrderCreatedMessage` đi qua direct exchange `orders.events`, routing key `order.created`, queue durable `notifications.order-created`; Notification Service kiểm tra sự kiện và lưu một thông báo cho mỗi đơn. Order Service dùng transactional outbox và publisher confirm để thử gửi lại khi broker chưa xác nhận.

RabbitMQ chạy bằng `docker compose -f compose.rabbitmq.yml up -d` (tài khoản mặc định `lab`/`lab`, Management UI `http://localhost:15672`). Tạo đơn qua `POST http://localhost:8082/api/orders` để kích hoạt luồng JSON. Để thử hàng đợi khi Consumer dừng, đặt `RABBITMQ_CONSUMER_ENABLED=false` trong môi trường Notification Service, khởi động lại dịch vụ và gửi đơn; bật lại `true` rồi khởi động lại để xử lý các message đang chờ. Endpoint demo `POST http://localhost:8082/api/demo/order` mô phỏng xử lý `@Async` riêng, không tạo dữ liệu đơn hàng thật.

Xem [CHECKLIST.md](CHECKLIST.md) để theo dõi tiến độ và [LAB03.md](LAB03.md) để đối chiếu câu A–E của Lab 03.

Ứng dụng quản lý cửa hàng bán bóng đá, giày, áo đấu và phụ kiện thể thao. Gồm Product Service, Order Service, Notification Service và giao diện React/Vite.

## Công nghệ và cổng

| Thành phần | Công nghệ | Cổng | Cơ sở dữ liệu |
|---|---|---:|---|
| Product Service | Spring Boot 4, JPA, MySQL | 8081 | product_db |
| Order Service | Spring Boot 4, JPA, MySQL, RestClient | 8082 | order_db |
| Notification Service | Spring Boot 4, JPA, MySQL, RabbitMQ | 8083 | notification_db |
| RabbitMQ | Message Broker | 5672, 15672 | — |
| Frontend | React, Vite, Axios | 5173 | — |

## Khởi động

1. Khởi chạy MySQL (ví dụ MySQL trong XAMPP), tạo user có quyền tạo database. Hai service tự tạo `product_db` và `order_db` khi kết nối lần đầu.
2. Đặt biến môi trường `MYSQL_USER` và `MYSQL_PASSWORD` trong mỗi terminal chạy backend. Ví dụ với XAMPP dùng tài khoản `root` và mật khẩu trống, đặt `$env:MYSQL_USER='root'` và `$env:MYSQL_PASSWORD=''`.
3. Mở terminal tại thư mục dự án và chạy từng lệnh ở ba terminal riêng:

```powershell
mvn -f backend/product-service/pom.xml spring-boot:run
```

```powershell
mvn -f backend/order-service/pom.xml spring-boot:run
```

```powershell
cd frontend
npm install
npm run dev
```

Mở http://localhost:5173. Nếu API chạy ở địa chỉ khác, tạo `frontend/.env` theo `.env.example` trước khi chạy Vite. Order Service dùng `PRODUCT_SERVICE_URL` (mặc định `http://localhost:8081`).

Khi Product DB còn trống, Product Service thêm tự động 10 sản phẩm, 4 loại hàng và 4 thương hiệu mẫu. Root URL của API có thể trả về 404; hãy kiểm tra `/api/products`.

## Luồng đặt hàng Lab 03

Frontend gửi tên/số điện thoại/địa chỉ và `productId`, `quantity`. Order Service gọi đồng bộ Product Service bằng `RestClient`, kiểm tra hàng đang bán và đủ tồn kho, lấy giá/tên chuẩn từ Product Service, tính thành tiền/tổng tiền rồi lưu vào `order_db`. Mỗi dịch vụ chỉ truy cập cơ sở dữ liệu của mình.

### API chính

Product Service (`http://localhost:8081`):

- `GET /api/products?keyword=&categoryId=`; `GET /api/products/{id}`
- `POST /api/products`, `PUT /api/products/{id}`, `DELETE /api/products/{id}`
- CRUD danh mục: `/api/categories`; CRUD thương hiệu: `/api/brands`
- Quản lý ảnh sản phẩm: `/api/products/{id}/images`

Order Service (`http://localhost:8082`):

- `GET /api/orders`, `GET /api/orders/{id}`
- `GET /api/orders/product/{id}` (Product Service proxy)
- `POST /api/orders`, `PUT /api/orders/{id}` (chỉ đơn PENDING), `DELETE /api/orders/{id}`
- `PATCH /api/orders/{id}/status` với body `{"status":"CONFIRMED"}`

Ví dụ tạo đơn:

```json
{
  "customerName": "Nguyễn Văn A",
  "customerPhone": "0900000000",
  "shippingAddress": "Quận 1, TP. Hồ Chí Minh",
  "items": [{"productId": 1, "quantity": 2}]
}
```

Product Service không truy cập được thì Order Service trả 503; sản phẩm không tồn tại trả 404; lỗi phản hồi khác từ dịch vụ phụ thuộc trả 502. Frontend có giao diện khách mua, giỏ hàng/checkout và khu vực quản trị CRUD sản phẩm.

## Build

```powershell
mvn -f backend/product-service/pom.xml clean package -DskipTests
mvn -f backend/order-service/pom.xml clean package -DskipTests
cd frontend; npm run build
```

## RabbitMQ và thông báo đặt hàng

Khi tạo đơn, Order Service lưu sự kiện cùng giao dịch lưu đơn. Bộ phát đọc sự kiện chưa gửi và chuyển qua exchange `orders.events`, routing key `order.created`. Notification Service nhận từ queue `notifications.order-created` và lưu thông báo vào `notification_db`. Sự kiện chưa được RabbitMQ xác nhận sẽ được gửi lại. Mỗi đơn có một thông báo.

### Chạy luồng thông báo

1. Khởi chạy MySQL như hướng dẫn trên. Khởi chạy RabbitMQ bằng Docker Compose tại thư mục dự án.

```powershell
docker compose -f compose.rabbitmq.yml up -d
```

2. Trong các terminal chạy Product Service, Order Service và frontend như hướng dẫn trên. Chạy thêm Notification Service trong terminal có cùng biến `MYSQL_USER` và `MYSQL_PASSWORD` với hai service còn lại.

```powershell
mvn -f backend/notification-service/pom.xml spring-boot:run
```

3. Đặt một đơn qua giao diện tại http://localhost:5173. Sau vài giây, mở http://localhost:8083/api/notifications để xem thông báo. Có thể xem queue tại http://localhost:15672 với tài khoản mặc định `lab` và mật khẩu `lab` của file Compose.

Nếu dùng RabbitMQ đã cài sẵn, đặt `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER` và `RABBITMQ_PASSWORD` tương ứng cho Order Service và Notification Service. Khi broker tạm ngừng, đơn vẫn được lưu và sự kiện sẽ được gửi lại khi kết nối khôi phục.

Build Notification Service bằng `mvn -f backend/notification-service/pom.xml package -DskipTests`.
