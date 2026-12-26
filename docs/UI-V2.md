# L&P V2.3

Giải nén vào thư mục riêng, giữ nguyên V1. Chạy Run-Demo.cmd, đợi Spring Boot khởi động và mở http://127.0.0.1:8082/. Nếu máy có nhiều bản Java, tệp chạy ưu tiên Temurin 21 tại thư mục cài đặt mặc định. Để áp dụng thay đổi mã nguồn, dùng JDK 21 chạy `mvnw.cmd clean package` trước khi mở lại demo.

- Khách có thể tìm kiếm, lọc và xem chi tiết. Từ sản phẩm chọn đăng nhập rồi chọn Покупатель để quay lại sản phẩm.
- Thử thêm vào yêu thích, thay đổi số lượng trong giỏ và đặt hàng nhận tại cửa hàng. Đối chiếu tổng tiền tại Заказы.
- Mở cửa sổ riêng tư, chọn Войти → Администратор. Kiểm tra đơn trong Заказы, đổi trạng thái đến Завершён rồi xem doanh thu theo tháng trong Обзор.
- Dùng Ctrl+C để dừng. Dữ liệu demo trong H2 mất khi dừng. Ảnh tải lên vẫn còn trên đĩa.

Bản này dùng tiếng Nga, giá bằng rúp và ảnh minh họa. Thanh toán khi nhận hàng. Chưa kết nối thanh toán trực tuyến. Chỉ dùng demo trên máy cá nhân. Xem REVIEW-VI.md để đọc đánh giá ở mốc V1.

Storefront-V2.3.bundle trong bản ZIP là phần lịch sử Git bổ sung cho bản gốc cb8e3de. Không cần dùng để chạy ứng dụng. Trong kho đã có commit gốc, có thể nhập nhánh bằng `git fetch đường-dẫn-tới-bundle refs/heads/feature/appearance:refs/heads/feature/appearance`.

## Kho demo

40 sản phẩm trong 12 danh mục. Bản này dùng cùng cổng 8082 với V2, V2.1 và V2.2 nên cần dừng phiên cũ trước. Nhấn Каталог để mở 12 thẻ danh mục hoặc chọn Все товары. Trong danh sách, mở Фильтры để chọn danh mục và giá. Dùng Применить để áp dụng, Сбросить để đặt lại. Có thể tìm theo tên, nhóm tiếng Nga hoặc thông số, ví dụ Мониторы, USB-C hoặc Bluetooth.

32 mẫu bổ sung có tên, giá và thông số giả lập. Ảnh minh họa được tạo cho bản demo. Dữ liệu chỉ được nạp trong profile demo H2, không ghi vào PostgreSQL. Muốn thay dữ liệu khởi tạo hãy sửa DemoData.java, CatalogCategories.java và build lại. Thay đổi từ trang quản trị trong demo sẽ mất sau khi khởi động lại.

## V2.3

Chọn Русский hoặc Tiếng Việt và bấm nút mặt trăng hoặc mặt trời ở đầu trang. Ban đầu giao diện theo chế độ của hệ thống và dùng tiếng Nga. Khi trình duyệt cho phép, lựa chọn của bạn được lưu trên thiết bị bằng localStorage. Lựa chọn trong tệp HTML và lựa chọn tại localhost được lưu riêng.

Mục Каталог chia thành ba nhóm. Có thể tìm theo tên danh mục bằng tiếng Nga hoặc tiếng Việt. Đơn vị giá vẫn là ₽. Bản dịch nằm trong static/assets/preferences.js, áp dụng cho giao diện và các thông số mẫu. Dữ liệu nhập tự do không được dịch tự động.
