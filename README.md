# SportMatch Android

Ứng dụng di động Android hỗ trợ tìm kiếm, đặt sân thể thao và kết nối người chơi tại TP.HCM (môn bóng đá mini và cầu lông), xây dựng bằng Java, XML Views, Material Components 3 và Gradle.

## Chức năng chính

1. **Tìm & Đặt sân**
   - Tìm kiếm địa điểm theo tên, khu vực và lọc qua Bottom Sheet theo môn thể thao, khu vực, ngày đặt.
   - Xem thông tin chi tiết địa điểm, chọn sân con, ngày và khung giờ còn trống (tự động khóa các khung giờ đã đặt và gợi ý đổi ngày khi hết giờ trống).
   - Xác nhận đặt sân kèm tùy chọn chuyển nhanh sang đăng bài tìm đồng đội hoặc người đá phụ ngay sau khi đặt.
   - Quản lý lịch đặt theo 3 nhóm trạng thái: **Sắp tới**, **Đang diễn ra**, **Đã kết thúc**; xem chi tiết và hủy lịch sắp tới để giải phóng khung giờ.

2. **Tài khoản & Hồ sơ**
   - Đăng ký, đăng nhập, khôi phục mật khẩu và cập nhật thông tin hồ sơ cá nhân.
   - Gắn dữ liệu lịch đặt và bài đăng theo tài khoản đang đăng nhập (lưu trữ cục bộ qua `SharedPreferences`).

3. **Tìm người chơi & Ghép trận**
   - Xem danh sách bài đăng tìm người chơi, lọc theo nhu cầu và xem chi tiết bài đăng.
   - Tạo bài đăng mới hoặc nhận sẵn thông tin môn, địa điểm, khung giờ, số người và ghi chú từ lịch vừa đặt.

## Yêu cầu môi trường & Cài đặt

- **Android Studio** (khuyến nghị phiên bản mới hỗ trợ SDK 37, sử dụng JDK đi kèm Android Studio / JDK 17).
- **Android SDK**: `compileSdk 37`, `targetSdk 37`, `minSdk 24` (`sourceCompatibility` / `targetCompatibility`: Java 11).
- **Package**: `com.sportmatch.app`.

### Hướng dẫn chạy ứng dụng

1. Mở thư mục dự án bằng **Android Studio**.
2. Chờ **Gradle Sync** hoàn tất (nếu được hỏi Gradle JDK, chọn JBR/JDK đi kèm Android Studio).
3. Khởi động **Android Emulator** (API 24 trở lên) hoặc kết nối thiết bị Android qua USB Debugging, sau đó bấm **Run app**.

## Kiểm thử

Chạy unit test và instrumentation test bằng Gradle Wrapper tại thư mục gốc dự án:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```
