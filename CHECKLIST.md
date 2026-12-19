# Checklist tiến độ Sân Cỏ Sport

Ngày cập nhật 19/12/2026

## Yêu cầu tối thiểu giai đoạn 1

- [x] **1. CRUD cho ít nhất hai microservice**
  - [x] Product Service quản lý sản phẩm, loại hàng và thương hiệu qua API.
  - [x] Order Service tạo, đọc, sửa và xóa đơn hàng theo trạng thái cho phép.
- [x] **2. Nghiệp vụ gọi API giữa các microservice**
  - [x] Order Service gọi Product Service để lấy tên, giá và kiểm tra tồn kho khi đặt hàng.
- [x] **3. Áp dụng Message Broker**
  - [x] Order Service phát sự kiện tạo đơn qua RabbitMQ.
  - [x] Notification Service nhận sự kiện và lưu thông báo.
  - [x] Đã xác nhận đơn demo #5 tạo được thông báo tương ứng.
- [x] **4. Giao diện cơ bản**
  - [x] Xem, tìm kiếm và lọc sản phẩm.
  - [x] Thêm vào giỏ, chỉnh số lượng và đặt hàng.
  - [x] Quản lý sản phẩm, loại hàng và thương hiệu.
  - [x] Xem, sửa đơn theo điều kiện và cập nhật trạng thái.
  - [x] Xem thông báo đặt hàng.
- [x] **5. Checklist theo dõi tiến độ** — tài liệu này.

## Lab 03

Đối chiếu riêng Lab 03 ở [LAB03.md](LAB03.md).

- [x] Bổ sung DTO cho loại hàng, thương hiệu, ảnh và giỏ hàng.
- [x] Thêm React Router, layout Client/Admin và trang chi tiết sản phẩm.
- [x] Thêm màn hình quản lý ảnh và bộ Postman Lab 03.
- [x] Chạy collection Lab 03 bằng Newman với 28 request thành công.
- [x] Kiểm tra API giỏ hàng khi thêm, sửa, xóa và làm trống.
- [ ] Commit và push bản Lab 03 lên GitHub.

## Công việc còn lại để hoàn thiện thêm

Các mục dưới đây nằm ngoài năm tiêu chí tối thiểu đã nêu.

- [ ] Kiểm tra đầy đủ các thao tác CRUD và các trường hợp lỗi bằng bộ kiểm thử tự động.
- [ ] Kết nối giỏ hàng trên giao diện với API giỏ hàng để lưu giỏ theo khách hàng. Hiện giỏ trên giao diện lưu trong trình duyệt.
- [ ] Bổ sung nghiệp vụ trừ hoặc hoàn tồn kho khi xử lý đơn. Hiện Order Service kiểm tra số lượng khi đặt hàng.
- [ ] Kiểm tra việc gửi lại sự kiện khi RabbitMQ gián đoạn và khôi phục.

## Cách theo dõi

Đánh dấu `[x]` sau khi hoàn thành từng việc. Các mục ở phần giai đoạn 1 ghi nhận chức năng đã triển khai. Việc kiểm tra tự động toàn bộ CRUD vẫn nằm trong danh sách còn lại.

Giao diện tại http://localhost:5173. Hướng dẫn khởi chạy nằm trong `README.md`.
