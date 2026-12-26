# L&P V2.1

Giải nén vào thư mục riêng, giữ nguyên V1. Chạy Run-Demo.cmd, đợi Spring Boot khởi động và mở http://127.0.0.1:8082/. Nếu máy có nhiều bản Java, tệp chạy ưu tiên Temurin 21 tại thư mục cài đặt mặc định. Để áp dụng thay đổi mã nguồn, dùng JDK 21 chạy `mvnw.cmd clean package` trước khi mở lại demo.

- Khách có thể tìm kiếm, lọc và xem chi tiết. Từ sản phẩm chọn đăng nhập rồi chọn Покупатель để quay lại sản phẩm.
- Thử thêm vào yêu thích, thay đổi số lượng trong giỏ và đặt hàng nhận tại cửa hàng. Đối chiếu tổng tiền tại Заказы.
- Mở cửa sổ riêng tư, chọn Войти → Администратор. Kiểm tra đơn trong Заказы, đổi trạng thái đến Завершён rồi xem doanh thu theo tháng trong Обзор.
- Dùng Ctrl+C để dừng. Dữ liệu demo trong H2 mất khi dừng. Ảnh tải lên vẫn còn trên đĩa.

Bản này dùng tiếng Nga, giá bằng rúp và ảnh minh họa. Thanh toán khi nhận hàng. Chưa kết nối thanh toán trực tuyến. Chỉ dùng demo trên máy cá nhân. Xem REVIEW-VI.md để đọc đánh giá ở mốc V1.

Storefront-V2.1.bundle trong bản ZIP là phần lịch sử Git bổ sung cho bản gốc cb8e3de. Không cần dùng để chạy ứng dụng. Trong kho đã có commit gốc, có thể nhập nhánh bằng `git fetch đường-dẫn-tới-bundle refs/heads/feature/catalog-v2-1:refs/heads/feature/catalog-v2-1`.

## Kho demo V2.1

40 sản phẩm trong 12 danh mục. Bản này dùng cùng cổng 8082 với V2 nên cần dừng V2 trước. Trên điện thoại nhấn Все категории để mở đủ các nhóm. Có thể tìm theo tên, nhóm tiếng Nga hoặc thông số, ví dụ Мониторы, USB-C hoặc Bluetooth.

32 mẫu bổ sung có tên, giá và thông số giả lập. Ảnh minh họa được tạo cho bản demo. Dữ liệu chỉ được nạp trong profile demo H2, không ghi vào PostgreSQL. Muốn thay dữ liệu khởi tạo hãy sửa DemoData.java, CatalogCategories.java và build lại. Thay đổi từ trang quản trị trong demo sẽ mất sau khi khởi động lại.
