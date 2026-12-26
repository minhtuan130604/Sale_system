# L&P V2

Giải nén vào thư mục riêng, giữ nguyên V1. Chạy Run-Demo.cmd, đợi Spring Boot khởi động và mở http://127.0.0.1:8082/. Nếu máy có nhiều bản Java, tệp chạy ưu tiên Temurin 21 tại thư mục cài đặt mặc định. Để áp dụng thay đổi mã nguồn, dùng JDK 21 chạy `mvnw.cmd clean package` trước khi mở lại demo.

- Khách có thể tìm kiếm, lọc và xem chi tiết. Từ sản phẩm chọn đăng nhập rồi chọn Покупатель để quay lại sản phẩm.
- Thử thêm vào yêu thích, thay đổi số lượng trong giỏ và đặt hàng nhận tại cửa hàng. Đối chiếu tổng tiền tại Заказы.
- Mở cửa sổ riêng tư, chọn Войти → Администратор. Kiểm tra đơn trong Заказы, đổi trạng thái đến Завершён rồi xem doanh thu theo tháng trong Обзор.
- Dùng Ctrl+C để dừng. Dữ liệu demo trong H2 mất khi dừng. Ảnh tải lên vẫn còn trên đĩa.

Bản này dùng tiếng Nga, giá bằng rúp và ảnh minh họa. Thanh toán khi nhận hàng. Chưa kết nối thanh toán trực tuyến. Chỉ dùng demo trên máy cá nhân. Xem REVIEW-VI.md để đọc đánh giá ở mốc V1.

Storefront-V2.bundle trong bản ZIP là phần lịch sử Git bổ sung cho bản gốc cb8e3de. Không cần dùng để chạy ứng dụng. Trong kho đã có commit gốc, có thể nhập nhánh bằng `git fetch đường-dẫn-tới-bundle refs/heads/feature/storefront-v2:refs/heads/feature/storefront-v2`.
