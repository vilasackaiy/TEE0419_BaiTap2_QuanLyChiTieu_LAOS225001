# Sổ Chi Tiêu

## 1. Giới thiệu dự án

**Sổ Chi Tiêu** là ứng dụng Android quản lý thu chi cá nhân được thiết kế chuyên biệt cho sinh viên. Ứng dụng sở hữu giao diện hoàn toàn bằng **tiếng Việt**, phong cách tối giản hiện đại, thao tác nhanh chóng và hoạt động **100% offline** — không yêu cầu đăng nhập, không cần kết nối mạng và tuyệt đối không gửi dữ liệu cá nhân ra bên ngoài thiết bị.

**Ý tưởng:** sinh viên thường có nhiều khoản thu/chi nhỏ mỗi ngày (ăn uống, tiền trọ, đi lại, học tập, làm thêm…) nhưng khó nhớ và khó cân đối. Ứng dụng ra đời để thay cuốn sổ chi tiêu giấy bằng một ứng dụng gọn nhẹ, chạy hoàn toàn ngoại tuyến trên điện thoại: ghi chép nhanh, tự tổng hợp theo tháng và vẽ biểu đồ theo hạng mục để sinh viên biết tiền của mình đang đi đâu. Toàn bộ ứng dụng được tạo ra theo phương pháp **vibe coding**: từ ý tưởng → tinh chỉnh prompt với AI → để **Google AI Studio** sinh mã nguồn → biên dịch và chạy thử bằng Android Studio (xem chi tiết trong [nhatky.md](nhatky.md)).

Mục tiêu của ứng dụng là giúp sinh viên:
- Ghi chép kịp thời mọi khoản thu/chi hằng ngày (ăn uống, tiền trọ, đi lại, học tập, làm thêm, học bổng…).
- Nắm rõ tổng thu, tổng chi và số dư còn lại theo từng tháng.
- Nhận diện hạng mục chiếm tỷ trọng chi tiêu lớn nhất để chủ động cân đối ngân sách.

---

## 2. Các tính năng chính

- **Điều hướng trực quan với 2 màn hình chính + nút thêm nhanh (`+`):**
  - **Tổng quan (Sổ thu chi theo tháng):**
    - Thanh chọn tháng linh hoạt (`< Tháng MM/yyyy >`), chạm vào tiêu đề tháng để quay nhanh về tháng hiện tại.
    - Thẻ tóm tắt tài chính tháng nổi bật với **Số dư còn lại**, **Tổng thu nhập** (xanh lá), **Tổng chi tiêu** (đỏ cam) và thanh tiến độ tỷ lệ chi tiêu so với thu nhập.
    - Thanh tìm kiếm lọc nhanh giao dịch trong tháng theo **ghi chú** hoặc **tên hạng mục**, kèm nút `X` xóa từ khóa.
    - Danh sách giao dịch **nhóm theo ngày** (mới nhất lên trên), hiển thị nhãn thân thiện (*Hôm nay*, *Hôm qua*, *Thứ Hai…*), tổng thu/chi mỗi ngày và từng dòng giao dịch có biểu tượng hạng mục màu riêng.
    - Chạm vào giao dịch để **Chỉnh sửa**, hoặc nhấn biểu tượng thùng rác / nút **Xóa** trong form sửa (luôn có hộp thoại xác nhận trước khi xóa).
    - Trạng thái trống (*Empty State*) thân thiện khi tháng chưa có dữ liệu hoặc không tìm thấy kết quả tìm kiếm.
  - **Thống kê chi tiêu theo tháng:**
    - Đồng bộ hoàn toàn với bộ chọn tháng `< Tháng MM/yyyy >`.
    - Thẻ tổng chi tiêu tháng, số khoản chi, mức chi trung bình/khoản và hạng mục chi nhiều nhất.
    - Thẻ so sánh **Thu – Chi** trực quan trong tháng.
    - **Biểu đồ thanh ngang (Horizontal Bar Chart)** tự vẽ hoàn toàn bằng Jetpack Compose (không dùng thư viện biểu đồ bên thứ ba), sắp xếp từ hạng mục chi nhiều nhất đến ít nhất, hiển thị rõ tên hạng mục, số khoản, số tiền VNĐ và tỷ lệ phần trăm (`%`).
- **Form Thêm / Sửa giao dịch (`ModalBottomSheet`):**
  - Chuyển đổi nhanh **Chi tiêu / Thu nhập** bằng Segmented Button; danh sách hạng mục gợi ý tự động thay đổi tương ứng:
    - *Chi tiêu:* Ăn uống, Tiền trọ, Đi lại, Học tập, Giải trí, Mua sắm, Khác.
    - *Thu nhập:* Trợ cấp gia đình, Làm thêm, Học bổng, Khác.
  - Nhập số tiền với bàn phím số, xem trước định dạng VNĐ tức thì, kèm các chip gợi ý mệnh giá nhanh (`20k`, `50k`, `100k`, `200k`, `500k`) và kiểm tra hợp lệ (`> 0`).
  - Chọn hạng mục dạng Chip trực quan, nhập ghi chú tùy chọn và chọn ngày bằng Material 3 `DatePickerDialog`.
- **Dữ liệu mẫu lần đầu (`Seed Data`):**
  - Tự động khởi tạo **8 giao dịch mẫu thực tế của sinh viên** trong tháng hiện tại ở lần mở đầu tiên (kiểm soát bằng cờ `is_initialized` trong `SharedPreferences`). Khi người dùng xóa hết giao dịch sau đó, ứng dụng **không** tự tạo lại.
- **Tương thích giao diện sáng/tối & màn hình lớn:**
  - Hỗ trợ chế độ sáng/tối tự động theo hệ thống, hỗ trợ edge-to-edge và chuyển sang `NavigationRail` trên màn hình máy tính bảng.

---

## 3. Công nghệ và kiến trúc sử dụng

| Thành phần | Công nghệ / Giải pháp |
|---|---|
| Ngôn ngữ | **Kotlin** |
| Giao diện | **Jetpack Compose**, **Material 3**, phông chữ **Be Vietnam Pro** đóng gói cục bộ (`res/font/`) |
| Kiến trúc | Single-Activity (`MainActivity`), **MVVM** (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) |
| Lưu trữ cục bộ | **`SharedPreferences`** + **`org.json.JSONArray` / `org.json.JSONObject`** (tích hợp sẵn Android SDK) |
| Xử lý ngày tháng & tiền tệ | **`java.util.Calendar`**, **`java.text.SimpleDateFormat`**, **`java.text.DecimalFormat`** (`Locale` `vi-VN`, tương thích tốt **minSdk 24**) |
| Mạng & thư viện ngoài | **100% Offline** — Không khai báo quyền `INTERNET`, không dùng Room, Gson, Moshi, Kotlinx Serialization, Firebase hay thư viện biểu đồ bên thứ ba |
| Thư viện AndroidX | Core KTX, Activity Compose, Jetpack Compose UI/Material 3/Icons, Lifecycle Runtime & ViewModel Compose |
| Phiên bản Android tối thiểu | **`minSdk 24`** (Android 7.0 Nougat) |
| Application ID / Package | `com.laos225001.sochitieu` |

---

## 4. Cấu trúc thư mục mã nguồn

```text
app/src/main/
├── AndroidManifest.xml                  # Không khai báo quyền INTERNET
├── java/com/laos225001/sochitieu/
│   ├── MainActivity.kt                  # Single-Activity, NavigationBar/Rail, FAB, Modal host
│   ├── data/
│   │   ├── TransactionModels.kt         # Transaction, TransactionType, Categories, CategoryStat...
│   │   ├── FormatUtils.kt               # Định dạng tiền tệ VNĐ & ngày tháng tương thích minSdk 24
│   │   └── TransactionRepository.kt     # Lưu trữ SharedPreferences + org.json & seed 8 giao dịch mẫu
│   ├── viewmodel/
│   │   └── ExpenseViewModel.kt          # Quản lý StateFlow, lọc tháng, tìm kiếm, gom nhóm & CRUD
│   └── ui/
│       ├── theme/
│       │   ├── Color.kt                 # Bảng màu Fresh Student Ledger (Sáng / Tối)
│       │   ├── Type.kt                  # Typography với Be Vietnam Pro cục bộ
│       │   ├── Theme.kt                 # SoChiTieuTheme + semantic FinanceColors
│       │   └── CategoryStyle.kt         # Icon và màu sắc nhận diện cho từng hạng mục
│       ├── components/
│       │   ├── MonthSelectorBar.kt      # Thanh chuyển đổi tháng < Tháng MM/yyyy >
│       │   ├── TransactionRow.kt        # Dòng giao dịch + nút xóa nhanh
│       │   ├── TransactionEditorSheet.kt# Bottom Sheet thêm / sửa giao dịch + DatePicker
│       │   ├── DeleteConfirmDialog.kt   # Hộp thoại xác nhận trước khi xóa
│       │   └── EmptyStateView.kt        # Giao diện trạng thái trống thân thiện
│       └── screens/
│           ├── OverviewScreen.kt        # Màn hình Tổng quan & danh sách nhóm theo ngày
│           └── StatisticsScreen.kt      # Màn hình Thống kê & biểu đồ thanh ngang Compose
└── res/
    ├── drawable/                        # Adaptive launcher icon foreground/background
    ├── font/be_vietnam_pro.ttf          # Phông chữ tiếng Việt tích hợp sẵn offline
    ├── mipmap-*/                        # Icon ứng dụng đầy đủ độ phân giải (vuông & tròn)
    └── values/
        ├── strings.xml                  # Toàn bộ chuỗi giao diện tiếng Việt
        └── themes.xml                   # Theme khởi động Material NoActionBar
```

---

## 5. Hướng dẫn mở và chạy dự án bằng Android Studio

1. **Chuẩn bị môi trường:** Cài đặt **Android Studio** phiên bản mới (khuyến nghị bản hỗ trợ Kotlin/AGP hiện hành) và JDK 11 trở lên.
2. **Mở dự án:** Chọn **File → Open…** và trỏ tới thư mục gốc của dự án `SoChiTieu`.
3. **Đồng bộ Gradle:** Chờ Android Studio hoàn tất quá trình tải và đồng bộ các gói chuẩn AndroidX (không cần cấu hình `google-services.json`, API key hay Firebase).
4. **Chạy ứng dụng:**
   - Chọn máy ảo Android (AVD) hoặc thiết bị thật chạy **Android 7.0 (API 24)** trở lên.
   - Nhấn nút **Run ▶** (hoặc `Shift + F10`) để cài đặt và trải nghiệm ứng dụng **Sổ Chi Tiêu**.
5. **Chạy kiểm thử đơn vị (tùy chọn):**
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

---

## 6. Thông tin tác giả

- **Họ và tên:** Panyasack Vilasack
- **MSSV:** LAOS225001
- **Lớp:** K59.KTP.K01
- **GitHub:** [vilasackaiy](https://github.com/vilasackaiy)
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) — TEE0419 — Lớp 59KMT
- **Bài tập:** Bài tập số 2 — Vibe coding ứng dụng Android với AI Studio
- **Repository:** https://github.com/vilasackaiy/TEE0419_BaiTap2_QuanLyChiTieu_LAOS225001
- **Nhật ký thực hiện:** [nhatky.md](nhatky.md)

---

## 7. Hình ảnh minh họa

| Ý tưởng & prompt | AI Studio sinh mã nguồn |
|---|---|
| ![Ý tưởng và prompt](images/01-y-tuong-prompt.png) | ![AI Studio sinh mã nguồn](images/02-aistudio-sinh-code.png) |

| Push lên GitHub | Build trong Android Studio | Chạy trên máy ảo |
|---|---|---|
| ![Push GitHub](images/03-push-github.png) | ![Android Studio build](images/04-android-studio-build.png) | ![App chạy trên máy ảo](images/05-app-chay-tren-dien-thoai.png) |
