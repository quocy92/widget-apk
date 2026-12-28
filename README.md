# Đồng hồ Thời tiết — Android Widget App

Ứng dụng **Đồng hồ, Lịch Âm Dương, Thời tiết & Bộ 19 Widget màn hình chính** viết bằng **Kotlin + Jetpack Compose (Material 3)** kết hợp **AppWidget (`RemoteViews` + `Canvas`)** để hiển thị sắc nét và mượt mà trên nhiều Android launcher.

> Dữ liệu thời tiết và chất lượng không khí (AQI) được lấy trực tiếp từ [Open-Meteo](https://open-meteo.com/) (miễn phí, không cần API key).

## Tính năng chính

### 1. Ứng dụng chính (5 tab)
- **Đồng hồ**: Xem trước trực tiếp widget **Sơn Thủy** + thẻ **Mã QR nhận tiền** (tự tạo QR bằng ZXing, đổi ảnh QR từ máy, sửa thông tin ngân hàng/chủ tài khoản/số tài khoản, chạm để phóng to).
- **Lịch**:
  - **Lịch ngày**: Thẻ lịch bloc âm dương (Can Chi Năm/Tháng/Ngày, Tiết khí, Con giáp, Hợp việc, câu chúc), vuốt ngang để lật ngày.
  - **Lịch tháng**: Lưới dương/âm lịch có đánh dấu Mùng 1, Rằm, Sự kiện; chi tiết ngày đã chọn; dịp sắp tới; danh sách sự kiện đếm ngược; **Thêm sự kiện** (Dương/Âm lịch, lặp lại hàng năm, nhắc trước).
  - Thuật toán lịch âm Việt Nam chính xác (Hồ Ngọc Đức, UTC+7).
- **Thời tiết**:
  - Nhiệt độ hiện tại, cảm giác, cao/thấp, độ ẩm, gió + hướng gió, khả năng mưa, bình minh/hoàng hôn.
  - Dự báo theo giờ (cuộn ngang), **biểu đồ đường xu hướng 24 giờ**, dự báo **7 ngày tới** với thanh nhiệt độ chuyển màu.
- **Widget**: Kho 19 widget chia theo nhóm (`Đồng Hồ`, `Mã QR`, `Lịch Tháng`, `Pin`, `Đếm ngược`, `Hệ thống`, `Robot`, `Ảnh Cá Nhân`), xem trước trực tiếp, tùy chỉnh độ mờ nền, ảnh/chú thích cá nhân và nút **Thêm Widget ra màn hình chính** (`requestPinAppWidget`).
- **Cài đặt**:
  - **5 giao diện**: `Liquid Glass 3D`, `Liquid Glass WebGL`, `Liquid Glass Slab`, `Liquid Glass Clear`, và `Tết 2027`.
  - **Quyền ứng dụng**: Trạng thái & nút cấp quyền Vị trí, Vị trí chạy nền, Thông báo, Không giới hạn pin, Cài đặt hệ thống.
  - **Cập nhật ứng dụng**: Thông tin phiên bản và tùy chọn tự kiểm tra / chỉ tải qua Wi-Fi.

### 2. Bộ 19 Widget màn hình chính
| Widget | Tỷ lệ | Mô tả |
| :--- | :---: | :--- |
| Đồng hồ Sơn Thủy | 4×3 | Đồng hồ kim phong cảnh sơn thủy, chim hạc, âm lịch & thời tiết |
| Đồng hồ 3D Glass | 4×3 | Đồng hồ lật 3D kính mờ kèm âm lịch & thời tiết |
| Đồng hồ Thời tiết | 4×3 | Đồng hồ lớn + lịch ngày + dải dự báo 7 ngày |
| Đồng hồ Future Luxury | 4×3 | Đồng hồ kim xanh vàng sang trọng kèm thời tiết |
| **Đồng hồ Tết 2027** | **4×2 → 4×6** | **Co giãn thông minh**: tự thêm lịch tuần, cụm 2027, đếm ngược Tết, banner và dự báo 4 ngày |
| **Đồng hồ Bản Đồ VN** | 4×4 | Đồng hồ kính + **bản đồ Việt Nam với Hoàng Sa, Trường Sa** và ghim vị trí hiện tại |
| Đồng hồ Robot Future | 4×4 | Phong cách cyberpunk neon HUD |
| Lịch Tổng Hợp | 4×5 | Thời tiết + đồng hồ lớn + lịch tháng dương/âm |
| Lịch Tháng | 4×3 | Thẻ ngày hôm nay + lưới tháng dương/âm |
| Lịch Tháng gọn | 3×2 | Lịch tháng gọn nhẹ |
| Ngày Hôm Nay | 2×2 → 4×2 | Thẻ ngày dương/âm lịch có thể kéo ngang |
| Pin thiết bị | 2×2 | Vòng tròn % pin và nhiệt độ pin thực tế |
| Hệ thống | 2×2 | Vòng đo RAM, bộ nhớ trong, CPU ước tính & Pin |
| Đếm ngược | 2×2 | Đếm ngược tới sự kiện/ngày lễ gần nhất |
| Đếm ngược - danh sách | 4×2 | Danh sách 3 sự kiện sắp tới |
| Mã QR nhận tiền | 4×2 | Hiển thị mã QR ngân hàng kèm thông tin tài khoản |
| Ảnh Cá Nhân (2×2 / 4×2 / 4×4) | 2×2, 4×2, 4×4 | Khung ảnh cá nhân kèm đồng hồ và đếm ngày kỷ niệm |

## Cấu trúc dự án

```text
dong-ho-thoi-tiet-android/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/weatherclock/vn/
│       │   ├── MainActivity.kt
│       │   ├── WeatherClockApp.kt
│       │   ├── core/               # LunarCalendar, WeatherRepository, EventStore, QrPaymentStore, ...
│       │   ├── receivers/          # BootReceiver
│       │   ├── workers/            # WidgetUpdateWorker (WorkManager)
│       │   ├── widgets/
│       │   │   ├── WidgetRefreshHelper.kt
│       │   │   ├── providers/      # BaseAppWidgetProvider + 19 WidgetProviders
│       │   │   └── render/         # GlassDrawableRenderer, VietnamMapRenderer, WidgetBitmapRenderer
│       │   └── ui/
│       │       ├── theme/          # AppPalette (5 themes)
│       │       ├── components/     # FloatingBottomNavBar, ThemedBackdrop, ThemedCard
│       │       └── screens/        # Clock, Calendar, Weather, WidgetGallery, Settings
│       └── res/
│           ├── drawable/           # Adaptive launcher icon vectors
│           ├── layout/             # widget_bitmap_container.xml
│           ├── mipmap-anydpi-v26/  # ic_launcher / ic_launcher_round
│           ├── values/             # strings.xml, themes.xml, colors.xml
│           └── xml/                # 19 appwidget-provider metadata files
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
├── LICENSE
└── README.md
```

## Build APK tự động bằng GitHub Actions (không cần cài Android Studio)

Dự án đã kèm sẵn workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) tự cài JDK 21, Android SDK 37 và Gradle 9.6.0 trên server GitHub (không cần có sẵn `gradlew`):

1. Tạo repository mới trên GitHub và upload toàn bộ mã nguồn (kể cả thư mục ẩn `.github/workflows/build-apk.yml`) lên nhánh `main`.
2. Vào tab **Actions** → chọn workflow **Build Android APK** (nó sẽ tự chạy khi push, hoặc bấm **Run workflow** để chạy thủ công và chọn `debug` hoặc `release-unsigned`).
3. Chờ build hoàn tất (dấu tick xanh), mở lần chạy đó → mục **Artifacts** → tải **`dong-ho-thoi-tiet-debug-apk.zip`**.
4. Giải nén lấy file `app-debug.apk` và cài trực tiếp lên điện thoại Android.

## Yêu cầu & Cách chạy cục bộ

- **Android Studio**: Phiên bản hỗ trợ AGP 9.x / Kotlin 2.2+ / `compileSdk = 37` (đề xuất Android Studio 2026 trở lên).
- **JDK**: JDK 17+ (hoặc JBR đi kèm Android Studio).
- **Android SDK**: API 37 (chạy trên thiết bị Android 8.0 / API 26 trở lên).

### Mở và build bằng Android Studio
1. Giải nén file `.zip` (hoặc clone repo từ GitHub).
2. Mở thư mục `dong-ho-thoi-tiet-android` bằng **Android Studio**.
3. Chờ **Gradle Sync** tải dependency (lần đầu cần kết nối internet).
4. *(Tùy chọn)* Nếu muốn tạo file `gradlew`, `gradlew.bat`, `gradle-wrapper.jar` để build dòng lệnh CI/CD trên GitHub Actions, chạy lệnh sau trong Terminal của dự án khi đã cài Gradle:
   ```bash
   gradle wrapper --gradle-version 9.6.0
   ```
5. Nhấn **Run** để cài lên máy thật hoặc máy ảo.

> **Lưu ý về dự án mẫu**: Khi đưa lên GitHub, bạn nên giữ `local.properties` ngoài git (đã được thêm vào `.gitignore`) và tạo `gradle-wrapper.jar` cục bộ nếu cần GitHub Actions build tự động.

## Giấy phép
Phát hành theo giấy phép [MIT](LICENSE).
