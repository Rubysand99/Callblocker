# Chặn số 02

App Android (Kotlin) tự động chặn các cuộc gọi đến có đầu số **02** (số cố định, thường là spam/quảng cáo).

## Cách hoạt động

- Dùng `CallScreeningService` của Android 10+ để từ chối cuộc gọi trước khi máy đổ chuông.
- Chuẩn hóa số: `+84 28 ...`, `0084 28 ...` và `028 ...` đều được hiểu là số đầu 02.
- Không chặn số di động (03, 05, 07, 08, 09).
- Số có trong **danh bạ** luôn được cho qua (có thể tắt).
- **Danh sách cho phép**: nhập số hoặc đầu số (vd `024`, `02838123456`) để không bị chặn. Mục ngắn hơn 3 chữ số (vd `0`, `02`) bị bỏ qua để không vô tình tắt chặn.
- Nhật ký 50 cuộc đã chặn gần nhất.

## Build

1. Mở thư mục này bằng Android Studio (Koala trở lên), đợi Gradle sync.
2. Chạy lên điện thoại (Android 10 trở lên) hoặc `Build > Build APK`.
3. Mở app → bấm **Bật bảo vệ** → chọn "Chặn số 02" làm ứng dụng lọc cuộc gọi → cấp quyền danh bạ.

## Kiểm thử

`./gradlew :app:testDebugUnitTest` chạy các test của `NumberRules` (chuẩn hóa số và danh sách cho phép).

GitHub Actions tự test và build APK mỗi khi push lên `main` (trừ khi chỉ sửa file `.md`), rồi đăng lên Releases. APK là bản debug.

## Lưu ý

- Chặn hết đầu 02 cũng chặn cả máy bàn hợp lệ (ngân hàng, bệnh viện, giao hàng). Dùng danh bạ hoặc danh sách cho phép để chừa lại.
- Một số máy Samsung chỉ cho một app lọc cuộc gọi cùng lúc. Nếu đang dùng Whoscall/Truecaller làm app lọc, app này sẽ thay thế vai trò đó.
