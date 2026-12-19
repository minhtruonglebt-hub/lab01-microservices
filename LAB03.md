# Đối chiếu Lab 03

## Câu A — DTO, Validation và Exception Handling

- Product, Category, Brand và ProductImage dùng Request DTO, Response DTO và Jakarta Validation.
- Order dùng OrderRequest, OrderItemRequest và OrderResponse.
- API giỏ hàng dùng DTO cho dữ liệu thêm sản phẩm, cập nhật số lượng và phản hồi.
- Product Service và Order Service có GlobalExceptionHandler trả thông báo lỗi phù hợp.
- Product Service có dữ liệu mẫu 12 sản phẩm, 5 loại hàng và 5 thương hiệu khi khởi tạo cơ sở dữ liệu trống.

## Câu B và C — RestClient và quy trình đặt hàng

- `ProductClient` dùng RestClient và cấu hình `services.product.url`.
- Order Service gọi Product Service, kiểm tra sản phẩm và số lượng, tính thành tiền và tổng tiền rồi lưu đơn cùng chi tiết.
- Có thể xem lời gọi qua `GET http://localhost:8082/api/orders/product/{id}`.
- RabbitMQ bổ sung luồng thông báo khi tạo đơn. Luồng này được mô tả trong README.

## Câu D và E — React và quản trị

| Trang | Đường dẫn |
|---|---|
| Trang chủ | `/` |
| Danh sách, chi tiết sản phẩm | `/products`, `/products/:id` |
| Giỏ hàng, đặt hàng | `/cart` |
| Kết quả đặt hàng | `/order-success/:id` |
| Tổng quan quản trị | `/admin` |
| Quản lý sản phẩm, loại hàng, thương hiệu | `/admin/products`, `/admin/categories`, `/admin/brands` |
| Quản lý ảnh, đơn hàng, thông báo | `/admin/images`, `/admin/orders`, `/admin/notifications` |

Frontend dùng React Router, hai layout Client/Admin và các hàm gọi API trong `frontend/src/services`. Chạy frontend bằng `npm run dev` tại thư mục `frontend`.

Sau khi chạy các service, có thể tạo năm đơn thực hành ở các trạng thái khác nhau bằng `./scripts/seed-lab03-orders.ps1`. Script bỏ qua đơn có tên mẫu đã tồn tại. Máy phát triển hiện có dữ liệu mẫu này.

## Postman

Import `postman/Lab03.postman_collection.json` rồi chạy theo thứ tự từ đầu. Collection tạo dữ liệu thực hành, kiểm tra CRUD, RestClient, đặt hàng và thông báo, sau đó xóa các bản ghi thực hành đã tạo. Thông báo RabbitMQ có thể cần vài giây để xuất hiện. Thông báo đã lưu được giữ lại.

Kết quả chạy trên máy phát triển ngày 19/12/2026 bằng Newman với khoảng nghỉ 1,2 giây giữa các request

- 28 request, 28 assertion, 0 lỗi.
- Maven đóng gói Product Service và Order Service thành công.
- Vite build thành công. Trang quản trị sản phẩm đã hiển thị dữ liệu.

## GitHub

Trước khi nộp bài, xem `git status`, chọn các thay đổi cần nộp, commit và push lên repository GitHub của bạn. Các thay đổi trong thư mục làm việc cần được commit và push để có trên GitHub.
