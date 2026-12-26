# L&P · Đánh giá và hướng phát triển

## Mục tiêu của bản đầu

Để người xem thử được trọn một vòng mua hàng, tớ giữ cách triển khai Java và giao diện tiếng Nga của đồ án. Khách chọn sản phẩm, đặt đơn, theo dõi trạng thái. Quản trị viên xử lý đơn rồi đối chiếu doanh thu. Hình thức thử nghiệm là nhận tại cửa hàng và trả tiền khi nhận. Chưa kết nối ngân hàng, vận chuyển hay thiết bị thu ngân.

ZIP đầu vào có 52 file Java chính, 22 template, một test khởi động, thư mục uploads, log, bản build cũ và lịch sử Git. Mốc Git trong ZIP là cb8e3de. Nhiều thay đổi cậu đã viết chỉ có trong thư mục làm việc. Bản nhập mã nguồn 8e92771 giữ phần đó sau khi loại thông tin kết nối, ảnh cá nhân, liên hệ riêng và log. Nhánh feature/storefront-v1 chứa bản nâng cấp sau mốc nhập.

## Những thay đổi quan trọng

| Vị trí cũ | Điều quan sát được | Xử lý ở bản này |
| --- | --- | --- |
| CartService | Xóa theo cartId, bỏ qua productId. Giỏ chưa tạo lại ném lỗi | Xóa đúng dòng, giỏ mới có tổng 0, huy hiệu đếm số lượng |
| OrderController và OrderService | Nhận userId từ trình duyệt, thiếu kiểm tra chủ đơn, repository chưa được inject, khách thấy trang bảo trì | Lấy ID từ phiên Spring Security, truy vấn theo cả chủ và mã đơn, trả 404 khi không có quyền, mở lại lịch sử và chi tiết |
| Checkout | Tiền lưu Double, xử lý lỗi ngay trong giao dịch, chưa kiểm tra thay đổi tổng | BigDecimal và numeric(19,2), khoá theo tài khoản, kiểm tra lại tổng, ghi giá từng dòng và dọn giỏ trong một giao dịch |
| SecurityConfig và AuthController | Tắt CSRF, thiếu kiểm soát vai trò trên một số đường dẫn, nhiều nơi xử lý đăng nhập | Spring Security xử lý đăng nhập, admin có quyền riêng, các form ghi dữ liệu kèm CSRF. Đăng ký tự gán vai trò khách hàng |
| FavoriteService và hỗ trợ | Danh sách yêu thích dùng chung, lịch sử hỗ trợ chưa tách người dùng | Lưu yêu thích theo người dùng và sản phẩm. Yêu cầu mới gắn ID người gửi. Admin đánh dấu đã giải quyết |
| ProductService | Tìm kiếm có thể bỏ qua lọc giá, tải toàn bộ sản phẩm rồi mới lọc | Kết hợp từ khóa, loại, giá và sắp xếp bằng JPA. Phân trang 12 sản phẩm. Có trang chi tiết, đánh giá và hình ảnh |
| Báo cáo | Truy vấn theo tháng bỏ qua năm, cộng cả đơn đang chờ, trạng thái lẫn ba ngôn ngữ | Chọn tháng và năm. Chỉ cộng đơn hoàn tất theo ngày hoàn tất, đơn cũ thiếu ngày này dùng ngày đặt. Tách nhãn tiếng Nga khỏi trạng thái lưu |
| Giao diện | CSS rải trong template, đường dẫn và ảnh bị thiếu, có nút dẫn đến trang chưa làm | Dùng layout, CSS, SVG và JavaScript nội bộ. Thẻ sản phẩm, giỏ, đơn hàng, hồ sơ, hỗ trợ và quản trị dùng chung cách trình bày |
| Build | JDK 24, JAR cũ, cấu hình PostgreSQL trong source | Chuyển sang JDK 21, bỏ thư viện không dùng, thêm demo H2, bỏ log và uploads khỏi Git. Mặc định PostgreSQL chỉ kiểm tra schema |

## Kết quả kiểm tra

- Maven clean package trên Linux với JDK 21. Cùng chín test chạy đạt trên H2 2.3.232 và PostgreSQL 16.4 tạm thời. Có test đặt đơn đồng thời, thay đổi giá, quyền người dùng, CSRF, dữ liệu cá nhân và tháng cùng tên ở hai năm.
- Chạy JAR bằng Chromium tự động. Đã kiểm tra hai nút đăng nhập demo, đăng ký và đăng nhập bằng mật khẩu, lọc sản phẩm, lưu yêu thích, đánh giá, tăng số lượng, checkout, lịch sử, gửi yêu cầu, đổi trạng thái đến hoàn tất, xem báo cáo và thêm sản phẩm kèm JPEG.
- Kiểm tra chiều rộng trang danh mục tại 320, 375, 390, 768, 1024 và 1440 px. Đây là mô phỏng trình duyệt. Chưa thử thiết bị thật hoặc chạy launcher trên Windows.
- Script PostgreSQL được thử trên bảng giả lập theo cấu trúc cũ, bao gồm chạy lặp, bảo toàn số tiền mẫu và từ chối dữ liệu giỏ không hợp lệ. ZIP không có bản sao cơ sở dữ liệu PostgreSQL cũ. Không suy ra dữ liệu thật đã chuyển thành công.

## Mốc tiếp theo

1. **Kho và biến thể.** Bắt đầu bằng một điện thoại có hai màu và hai mức dung lượng. Mỗi biến thể có SKU, số lượng, giá và ảnh. Thêm sổ nhập, giữ hàng khi đặt, trả kho khi hủy. Thử hai khách mua đồng thời món cuối cùng và kiểm tra chỉ một người đặt được.
2. **Đơn hàng và sau bán.** Thêm mã nhận hàng, thông tin liên lạc lúc đặt, lịch sử thay đổi, hạn nhận và khách tự hủy trước khi xử lý. Tách trạng thái thanh toán khỏi vận chuyển. Thêm trả từng món và báo cáo doanh thu sau hoàn tiền. Kiểm tra trường hợp tổng giữ nguyên nhưng nội dung giỏ thay đổi giữa hai tab.
3. **Vận hành cửa hàng.** Thêm tìm kiếm và phân trang cho đơn hàng, tài khoản và hỗ trợ. Làm chức năng trả lời yêu cầu, lưu trữ thay vì xóa sản phẩm có liên kết, vai trò nhân viên và nhật ký thao tác. Vô hiệu hóa phiên cũ khi đổi quyền. Hiện tại có hai vai trò sử dụng được là ADMIN và CUSTOMER.
4. **Giao diện và dữ liệu thật.** Chuẩn hóa ảnh có quyền sử dụng, bổ sung thông số kỹ thuật, so sánh sản phẩm và chỉnh thẻ sản phẩm dài. Đưa luồng thử trình duyệt vào CI. Theo dõi thời gian tải, kiểm thử điều hướng bằng bàn phím, màn hình nhỏ và kết nối chậm.
5. **Trước khi đưa lên mạng.** Đối chiếu schema cũ bằng bản sao, quản lý migration theo phiên bản, kiểm tra bản vá thư viện, giới hạn đăng nhập, sao lưu và phục hồi thử, HTTPS, lưu ảnh ngoài tiến trình, giám sát và thử tải. Chỉ triển khai thanh toán sau khi có quy trình đối soát và xử lý trùng giao dịch.

## Lưu ý khi nâng cấp

Các form Thymeleaf mới dùng POST và chuyển trang. Mã cũ gọi API giỏ hàng bằng fetch hoặc truyền userId khi checkout cần cập nhật. Không chép đè thư mục target của bản cũ. Đơn có trạng thái lạ sẽ giữ nhãn gốc, không cho tự chuyển trạng thái. Dữ liệu hỗ trợ cũ thiếu owner_id chỉ hiển thị cho quản trị viên. Cần xác minh quyền sở hữu trước khi gán lại. Nếu mật khẩu PostgreSQL trong lịch sử Git còn hiệu lực, hãy đổi mật khẩu. Bản mới không sửa lịch sử cũ.
