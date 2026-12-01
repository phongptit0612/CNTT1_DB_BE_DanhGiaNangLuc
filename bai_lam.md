# Bài làm CinemaBox – Database + Backend

Họ tên:
Mã sinh viên:
Lớp:

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [x] I2  - [x] I3  - [x] Endpoint GET /api/rooms/{id}
- [x] F1  - [x] F2  - [x] F3  - [x] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

- [x] POST /api/bookings (validate, 404, NOT_ENOUGH_SEATS, giảm giá GOLD, thanh toán)
- [x] Chống bán vượt ghế, rollback khi thanh toán lỗi và kiểm thử JUnit 5

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Dùng pessimistic write lock khi đọc suất chiếu trong transaction đặt vé. Mỗi yêu cầu phải lấy được khóa trước khi kiểm tra và giảm `available_seats`, vì vậy yêu cầu đến sau sẽ đọc số ghế mới nhất. Test `concurrentBookingsCannotSellMoreSeatsThanAvailable` chạy hai yêu cầu cùng lúc cho ba ghế; chỉ một yêu cầu thành công và số ghế cuối cùng bằng 0.

### Cách bạn hoàn tác khi thanh toán lỗi

Toàn bộ thao tác kiểm tra ghế, trừ ghế, gọi cổng thanh toán và lưu booking nằm trong một transaction. Khi cổng thanh toán ném `PaymentFailedException`, transaction rollback nên cập nhật số ghế và bản ghi booking đều không được lưu. Test `paymentFailureRollsBackSeatsAndBooking` kiểm tra lại cả số ghế lẫn tổng số booking sau khi lỗi.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- `BookingServiceTest.paymentFailureRollsBackSeatsAndBooking`: thanh toán vượt hạn mức trả lỗi và dữ liệu được hoàn tác.
- `BookingServiceTest.concurrentBookingsCannotSellMoreSeatsThanAvailable`: hai yêu cầu đồng thời không thể bán quá số ghế còn lại.
- `PhaseOneApiTest`: kiểm tra phản hồi API phòng chiếu và khách hàng, gồm tạo mới, validate, email trùng và phân trang không hợp lệ.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Nếu hai người cùng đặt những ghế cuối thì xử lý thế nào để không bán lố? | Dùng transaction và khóa pessimistic trên bản ghi suất chiếu trước khi kiểm tra ghế. | Giữ cách khóa pessimistic vì dễ kiểm soát với một bản ghi suất chiếu và phù hợp bài này. |
| 2 | Khách GOLD giảm giá ở chỗ nào để không bị tính sai tổng tiền? | Tính tổng tiền trong service, sau đó giảm 10% nếu `memberLevel` là `GOLD`. | Giữ, vì dữ liệu mẫu cho thấy khách GOLD đang được giảm 10%. |
| 3 | Thanh toán lỗi thì số ghế vừa trừ có tự quay lại không? | Đặt việc trừ ghế, gọi thanh toán và lưu booking trong cùng một transaction; exception sẽ rollback. | Giữ và thêm test kiểm tra lại số ghế cùng tổng số booking sau lỗi. |
| 4 | API hết ghế nên trả lỗi nào cho rõ ràng? | Trả 409 với mã lỗi riêng `NOT_ENOUGH_SEATS`; dữ liệu request sai vẫn dùng 400. | Giữ để phía gọi API phân biệt lỗi hết ghế với lỗi nhập dữ liệu. |
| 5 | Test đồng thời nên viết theo hướng nào? | Tạo hai tác vụ cùng chờ một tín hiệu bắt đầu, sau đó kiểm tra chỉ một tác vụ thành công. | Giữ, vì test mô phỏng được hai yêu cầu đến gần như cùng lúc và kiểm tra được không bán vượt ghế. |
