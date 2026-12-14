# Bàn giao phần sân và đặt sân mẫu

Giao diện 6 màn vẫn dùng Java + XML Views theo bố cục Antigravity. Màn chọn giờ dùng một ô XML lặp lại để hiện đủ giờ mở cửa của từng sân. Java lưu lịch mẫu trên thiết bị. Bốn địa điểm, tám sân con và bốn ảnh minh họa đều là dữ liệu hư cấu tại TP.HCM.

## Các file chính

| File | Việc của file |
| --- | --- |
| `model/Venue.java`, `model/Court.java` | Thông tin địa điểm và sân con. Mỗi địa điểm có mô tả, giờ mở/đóng cửa, ảnh, tiện ích, lưu ý riêng. |
| `data/SampleData.java` | Một nguồn dữ liệu mẫu dùng chung cho danh sách và chi tiết sân. |
| `res/drawable-nodpi/venue_*.png` | Bốn ảnh sân minh họa tạo mới, lưu trong app; không cần tải ảnh qua mạng. |
| `res/layout/item_time_slot.xml` | Mẫu của một ô giờ; Java lặp lại ô này theo giờ mở/đóng của địa điểm. |
| `model/Booking.java` | Một lượt đặt: người đặt, sân con, ngày `yyyy-MM-dd`, giờ bắt đầu, giá, liên hệ. |
| `data/BookingStore.java` | Lưu/đọc/hủy booking bằng `SharedPreferences` có sẵn của Android; kiểm tra trùng theo sân con + ngày + giờ và giải phóng khung giờ khi hủy lịch sắp tới. |
| `data/BookingTime.java` | Hiển thị ngày/giờ/giá và kiểm tra giờ đã qua, phân 3 pha Sắp tới / Đang diễn ra / Đã kết thúc theo TP.HCM. |
| `data/CurrentUser.java` | `getId(Context)` lấy email người hiện tại, hoặc `demo_user_1` khi dùng khách. Các màn lưu, danh sách và chi tiết dùng cùng cách lấy mã. |
| `UiInsets.java` | Áp dụng Edge-to-Edge và khoảng đệm thanh trạng thái, thanh điều hướng, bàn phím dùng chung cho 5 màn hình đặt sân. |
| `MainActivity.java` | Lọc theo tên sân, môn, khu vực và ngày; mở chi tiết bằng `VENUE_ID` và ngày đã chọn. |
| `res/layout/bottom_sheet_venue_filters.xml` | Bảng lọc mở từ dưới màn hình, chứa khu vực/ngày và nút Áp dụng/Xóa lọc. Không thêm thư viện mới. |
| `VenueDetailActivity.java` | Đọc đúng địa điểm, cho chọn sân con, truyền `VENUE_ID`, `COURT_ID` và ngày đã chọn. |
| `SelectTimeSlotActivity.java` | Chọn ngày và một giờ; hiện giờ đã qua hoặc đã có lịch, báo khi ngày kín lịch và có nút Chọn ngày khác. |
| `BookingConfirmActivity.java` | Kiểm tra tên, điện thoại, trùng giờ rồi lưu booking; hỗ trợ tùy chọn bật sẵn chuyển tiếp sang đăng bài tìm đồng đội / người đá phụ sau khi lưu. |
| `MyBookingsActivity.java` | Đọc lịch theo người hiện tại; chia 3 nhóm “Sắp tới”, “Đang diễn ra”, “Đã kết thúc” và giữ tab khi xoay máy. |
| `BookingDetailActivity.java` | Đọc lại booking đã lưu bằng `BOOKING_ID`; cập nhật nhãn trạng thái theo giờ chơi trong `onResume()`, dùng Material 3 Bottom Sheet để hủy lịch sắp tới (`bottom_sheet_cancel_booking.xml`) và mở nhanh màn đăng bài tìm đồng đội / người đá phụ (`bottom_sheet_find_players.xml`). |

## Quy tắc hiện có

- Một lượt đặt gồm đúng một sân con, một ngày và một khung 1 giờ. Các khung bắt đầu từ giờ mở cửa đến trước giờ đóng cửa của địa điểm: Bình Thạnh 06–23h, Linh Trung 15–22h, Tân Bình 06–22h, Quận 7 07–23h.
- Chưa chọn ngày thì danh sách hiện mọi sân phù hợp với tên, môn và khu vực. Khi chọn ngày, chỉ hiện địa điểm còn ít nhất một khung giờ chưa bắt đầu và chưa có người đặt ở một sân con. Ngày chọn ở danh sách được chuyển tới màn chọn giờ; có thể xóa lọc để xem lại mọi sân.
- Không chọn giờ đã bắt đầu. Nếu cùng sân con + ngày + giờ đã có lịch còn hiệu lực, ô giờ hiện “Hết chỗ” và không lưu thêm lịch trùng.
- Khi không còn giờ trống trong ngày, màn chọn giờ hiện thông báo rõ kèm nút “Chọn ngày khác” và khóa nút Tiếp tục; vẫn giữ các ô giờ để người dùng biết giờ nào đã qua hoặc hết chỗ.
- Trạng thái thời gian được tính theo TP.HCM (`BookingTime.getPhase`): trước giờ bắt đầu là “Sắp tới” (xanh lá); từ giờ bắt đầu đến trước giờ kết thúc là “Đang diễn ra” (vàng cam); từ giờ kết thúc là “Đã kết thúc” (xám). Lịch đã hủy hiển thị badge “Đã hủy” (đỏ nhạt) trong nhóm “Đã kết thúc”. Danh sách và chi tiết tự làm mới trong `onResume()`.
- Giá của lượt đặt lấy từ sân con đã chọn và được lưu cùng booking, nên danh sách và chi tiết luôn hiện cùng giá.
- Nhập tên và điện thoại vào ô trống khi thử; dùng thông tin giả. Nếu đã đăng nhập, app điền sẵn thông tin hồ sơ khi có.
- Lịch chỉ lưu trên máy này. Đã nối tài khoản cục bộ và hỗ trợ hủy lịch “Sắp tới” (chuyển sang `CANCELLED` và mở lại khung giờ trống trên thiết bị); chưa có máy chủ, thông báo cho chủ sân hay giao dịch thanh toán thật. Việc chống trùng giữa **nhiều điện thoại** phải làm ở nguồn dữ liệu chung sau này.
- Lịch mới lưu `paymentMethod = PAY_AT_VENUE`, `paymentStatus = UNPAID`. Lịch cũ thiếu trường đọc thành `NOT_SELECTED` và `UNPAID`. Qua giờ chơi không tự chuyển thành đã thanh toán.
- Giữ lựa chọn sân con, ngày và giờ qua việc tạo lại Activity bằng Bundle; giờ được kiểm tra lại sau khi khôi phục.
- Giao diện dùng nhãn “Lưu lịch đặt”, “Đã lưu”, “Mã lịch đặt”, bỏ hộp lưu ý thử nghiệm và nhãn ảnh. Giới hạn dữ liệu vẫn được ghi trong README.

## Cách thử trên emulator

1. Mở app, thử tìm tên sân và chọn môn. Bấm **Lọc**, chọn khu vực/ngày mai rồi bấm **Áp dụng**. Dòng tóm tắt và số sân phải đúng; bấm **Xóa lọc** để bỏ lọc khu vực/ngày. Mở một sân và kiểm tra màn chọn giờ giữ đúng ngày vừa lọc.
2. Xem ảnh minh họa; chọn một sân và đọc mô tả, giờ mở cửa, tiện ích, lưu ý riêng.
3. Chọn sân con số 2, kiểm tra giá ở thanh dưới đổi theo sân đó.
4. Chọn ngày mai và một giờ còn trống. Ví dụ Bình Thạnh phải có 06:00–07:00 và 22:00–23:00; Linh Trung chỉ có từ 15:00–16:00 đến 21:00–22:00. Thử ngày kín lịch để kiểm tra thông báo không còn khung giờ trống và nút **Chọn ngày khác**. Màn xác nhận phải hiện đúng sân con, ngày, giờ, giá.
5. Bấm lưu khi tên/điện thoại còn trống: app báo lỗi tại ô nhập.
6. Nhập tên và số điện thoại mẫu hợp lệ, lưu lịch, xem chi tiết.
7. Đóng rồi mở lại app; vào Cá nhân → Lịch đặt của tôi. Kiểm tra đủ 3 tab **Sắp tới / Đang diễn ra / Đã kết thúc** và xoay máy giữ đúng tab đang chọn.
8. Mở lại cùng sân con, ngày và giờ: ô đó hiện “Hết chỗ”. Cùng giờ ở sân con khác vẫn có thể chọn. Thử bật công tắc **Đăng bài tìm đồng đội / người đá phụ sau khi lưu lịch** ở màn Xác nhận, hoặc vào Chi tiết lịch sắp tới → bấm **Tìm đồng đội / người đá phụ** để kiểm tra Material 3 Bottom Sheet chọn 2 mục đích và tự điền sẵn sang `CreatePostActivity`; bấm **Hủy lịch đặt** → xác nhận trên Bottom Sheet, kiểm tra lịch chuyển sang **Đã hủy** ở mục **Đã kết thúc** và khung giờ cũ trống trở lại.

Kiểm thử tự động: `BookingTimeTest` kiểm tra ranh giới bắt đầu/kết thúc và mốc nửa đêm; `BookingFlowTest` và `BookingPaymentTest` chạy trên emulator để kiểm tra khôi phục lựa chọn, ngày kín lịch, 3 nhóm lịch, hủy lịch sắp tới, liên kết điền sẵn sang đăng bài tìm người và thông tin thanh toán tại sân.

Ảnh trong `docs/screenshots/` là ảnh chụp giai đoạn thiết kế UI; ngày và lịch giả trong các ảnh đó không dùng để kiểm tra logic hiện tại.
