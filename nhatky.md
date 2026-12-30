# Nhật ký thực hiện — Bài tập số 2: Vibe coding ứng dụng Android "Sổ Chi Tiêu"

## Thông tin chung

| Mục | Nội dung |
|---|---|
| Sinh viên | **Panyasack Vilasack** — MSSV **LAOS225001** — Lớp **K59.KTP.K01** |
| Học phần | Phát triển ứng dụng trên thiết bị di động (Android) — Mã TEE0419 — Lớp 59KMT |
| Ứng dụng | **Sổ Chi Tiêu** — quản lý chi tiêu cá nhân cho sinh viên (`com.laos225001.sochitieu`) |
| Repository | <https://github.com/vilasackaiy/TEE0419_BaiTap2_QuanLyChiTieu_LAOS225001> (Public) |
| Ngày thực hiện | 30/12/2026 (giờ Việt Nam) |
| Công cụ | Google AI Studio (Playground + Build → "Build an Android app"), Git/GitHub, Android Studio 2026.2.3 Patch 1, Android Emulator (AVD `Medium_Phone_API_37.0`, Android 17 / API 37), `adb` |

**Tóm tắt 4 bước:**

1. **Xây dựng prompt:** từ ý tưởng "Sổ Chi Tiêu" → trao đổi với AI trong Google AI Studio Playground → thu được prompt hoàn chỉnh.
2. **Sinh mã nguồn:** dán prompt vào Google AI Studio (chế độ Build → "Build an Android app") → AI sinh mã nguồn Kotlin + Jetpack Compose và README.md → đưa mã nguồn lên GitHub.
3. **Biên dịch:** clone repo về, mở bằng Android Studio, xử lý các thiếu sót của gói ZIP AI Studio (`gradlew.bat`, `debug.keystore`) → build thành công APK.
4. **Chạy thử:** cài APK lên máy ảo Android, kiểm thử thêm / sửa / xóa / tìm kiếm / thống kê / lưu trữ offline và chụp ảnh minh họa.

---

## Bước 1. Xây dựng prompt

### 1.1. Ý tưởng ban đầu

Ứng dụng **"Sổ Chi Tiêu"** giúp sinh viên ghi lại các khoản thu nhập và chi tiêu hằng ngày (ăn uống, tiền trọ, đi lại, học tập, giải trí, mua sắm, làm thêm…), tự tổng hợp theo tháng và biết tiền của mình đang đi đâu. Ứng dụng phải dùng tiếng Việt, hoạt động **100% offline** (không cần Internet, không Firebase), viết bằng **Kotlin + Jetpack Compose Material 3**, lưu dữ liệu bằng `SharedPreferences` + `org.json`, `minSdk 24`, `applicationId` là `com.laos225001.sochitieu`, kèm `README.md` có thông tin tác giả.

### 1.2. Trao đổi với AI để tinh chỉnh prompt

Công cụ: **Google AI Studio → Playground** (chế độ *Temporary chat*, model hiển thị trong ảnh là *Gemini Hydrogen (gemini-4-hydrogen)*, *Thinking level: High*).

**Prompt đầu tiên của người dùng (ý tưởng thô):**

```text
Tôi muốn xây dựng một ứng dụng Android bằng Google AI Studio (chế độ Build, chọn "Build an Android app"). Hãy giúp tôi biến ý tưởng dưới đây thành một prompt hoàn chỉnh, rõ ràng, duy nhất để dán thẳng vào AI Studio.

Ý tưởng: Ứng dụng "Sổ Chi Tiêu" — quản lý chi tiêu cá nhân cho sinh viên, giao diện tiếng Việt, hoạt động offline.
Chức năng mong muốn:
- Thêm / sửa / xóa giao dịch thu nhập và chi tiêu (số tiền, hạng mục, ghi chú, ngày).
- Màn hình tổng quan theo tháng: tổng thu nhập, tổng chi tiêu, số dư; danh sách giao dịch nhóm theo ngày; chuyển tháng trước/sau.
- Thống kê chi tiêu theo hạng mục trong tháng (biểu đồ thanh đơn giản).
- Tìm kiếm giao dịch theo ghi chú/hạng mục.
- Có vài giao dịch mẫu ở lần mở đầu tiên.
Yêu cầu kỹ thuật:
- Kotlin + Jetpack Compose, Material 3, một Activity, ViewModel + StateFlow.
- Lưu dữ liệu cục bộ bằng SharedPreferences + JSON (không dùng Firebase, không cần Internet, không dùng Room).
- Không dùng thư viện bên thứ ba ngoài Jetpack Compose/Material 3/Lifecycle.
- minSdk 24, applicationId com.laos225001.sochitieu.
- Kèm README.md tiếng Việt giới thiệu dự án và tác giả: Panyasack Vilasack — MSSV LAOS225001 — lớp K59.KTP.K01.
```

**Prompt hoàn chỉnh do AI trả lời (được dùng nguyên văn cho Bước 2):**

```text
Hãy xây dựng một ứng dụng Android hoàn chỉnh bằng Kotlin mang tên "Sổ Chi Tiêu" — ứng dụng quản lý chi tiêu cá nhân dành cho sinh viên, giao diện hoàn toàn bằng tiếng Việt, hiện đại, dễ dùng và hoạt động 100% offline.

### 1. CẤU HÌNH DỰ ÁN & YÊU CẦU KỸ THUẬT BẮT BUỘC
- **Tên ứng dụng:** Sổ Chi Tiêu
- **applicationId / package name:** `com.laos225001.sochitieu`
- **minSdk:** `24` (compileSdk và targetSdk phù hợp với chuẩn Android hiện hành).
- **Ngôn ngữ & UI:** Kotlin, Jetpack Compose, Material 3 (sử dụng Material Icons có sẵn hoặc tự vẽ đơn giản nếu cần, đảm bảo đồng bộ phiên bản thư viện).
- **Kiến trúc:** Single-Activity (`MainActivity`), mô hình MVVM sử dụng `ViewModel` + `StateFlow`.
- **Lưu trữ dữ liệu cục bộ:** Bắt buộc dùng `SharedPreferences` kết hợp `org.json.JSONArray` / `org.json.JSONObject` tích hợp sẵn trong Android SDK. Không dùng Room, không dùng Gson/Moshi/Kotlinx Serialization, không dùng Firebase, không khai báo quyền `INTERNET` trong `AndroidManifest.xml`.
- **Ràng buộc thư viện:** TUYỆT ĐỐI KHÔNG dùng thư viện bên thứ ba nào ngoài hệ sinh thái chuẩn AndroidX (Core KTX, Jetpack Compose, Material 3, Activity Compose, Lifecycle ViewModel Compose).
- **Xử lý ngày tháng & tiền tệ (tương thích minSdk 24):** Sử dụng `java.util.Calendar`, `java.text.SimpleDateFormat` (Locale Việt Nam) để xử lý ngày tháng và `java.text.NumberFormat` / `DecimalFormat` để định dạng tiền tệ VNĐ (ví dụ: `150.000 ₫`) nhằm tránh lỗi API level trên Android 7.0 (API 24) và không cần cấu hình desugaring phức tạp.

### 2. MÔ HÌNH DỮ LIỆU & DỮ LIỆU MẪU
- Tạo data class `Transaction` gồm các thuộc tính:
  - `id: String` (dùng `UUID.randomUUID().toString()`)
  - `type: TransactionType` (enum: `INCOME` - Thu nhập, `EXPENSE` - Chi tiêu)
  - `amount: Long` (số tiền VNĐ, > 0)
  - `category: String` (hạng mục)
  - `note: String` (ghi chú)
  - `dateMillis: Long` (thời gian giao dịch tính theo milliseconds)
- Định nghĩa sẵn các hạng mục gợi ý phù hợp với sinh viên:
  - **Chi tiêu:** Ăn uống, Tiền trọ, Đi lại, Học tập, Giải trí, Mua sắm, Khác.
  - **Thu nhập:** Trợ cấp gia đình, Làm thêm, Học bổng, Khác.
- **Dữ liệu mẫu (Seed data):** Ở lần mở ứng dụng đầu tiên (kiểm tra bằng một cờ boolean như `is_initialized` trong `SharedPreferences`), tự động khởi tạo 6–8 giao dịch mẫu thực tế của sinh viên trong tháng hiện tại (bao gồm cả thu nhập và chi tiêu ở nhiều ngày khác nhau) để người dùng trải nghiệm ngay. Nếu người dùng xóa hết dữ liệu sau đó thì không tự tạo lại nữa.

### 3. TÍNH NĂNG & THIẾT KẾ GIAO DIỆN (TIẾNG VIỆT)
Ứng dụng dùng Navigation Bar dưới đáy (hoặc Tab rõ ràng) gồm 2 màn hình chính: **Tổng quan** và **Thống kê**, cùng nút nổi `FloatingActionButton` (+) để thêm giao dịch mới.

**A. Màn hình Tổng quan (Sổ thu chi theo tháng):**
- **Thanh chọn tháng:** Cho phép chuyển đổi linh hoạt giữa Tháng trước (<) và Tháng sau (>), hiển thị rõ "Tháng MM/yyyy".
- **Thẻ tóm tắt tài chính tháng (Summary Card):** Hiển thị nổi bật 3 chỉ số của tháng đang chọn:
  - Tổng thu nhập (màu xanh lá)
  - Tổng chi tiêu (màu đỏ/cam)
  - Số dư còn lại (Thu nhập - Chi tiêu)
- **Thanh tìm kiếm:** Cho phép người dùng nhập từ khóa để lọc nhanh các giao dịch trong tháng theo **ghi chú** hoặc **tên hạng mục** (có nút X để xóa nhanh từ khóa tìm kiếm).
- **Danh sách giao dịch nhóm theo ngày:**
  - Nhóm các giao dịch cùng ngày lại với nhau (sắp xếp ngày mới nhất lên trên). Header mỗi nhóm hiển thị ngày (ví dụ: `Thứ Tư, 30/12/2026` hoặc `Hôm nay`) và tổng thu/chi trong ngày đó.
  - Mỗi dòng giao dịch hiển thị tên hạng mục, ghi chú (nếu có) và số tiền có dấu `+` hoặc `-` kèm màu sắc phân biệt.
  - Chạm vào giao dịch để mở form **Sửa** hoặc **Xóa** (có hộp thoại xác nhận trước khi xóa). Hỗ trợ nút xóa nhanh hoặc biểu tượng sửa/xóa rõ ràng.
  - Hiển thị trạng thái trống (Empty State) thân thiện bằng tiếng Việt nếu tháng đó chưa có giao dịch hoặc không tìm thấy kết quả tìm kiếm.

**B. Màn hình / Hộp thoại Thêm & Sửa Giao dịch:**
- Cho phép chọn loại giao dịch bằng Segmented Button hoặc Tab: **Chi tiêu** / **Thu nhập** (danh sách hạng mục gợi ý thay đổi tương ứng theo loại đã chọn).
- Nhập **Số tiền** (bàn phím số, có kiểm tra hợp lệ > 0 và báo lỗi tiếng Việt nếu nhập thiếu/sai).
- Chọn **Hạng mục** (dạng Chip chọn nhanh trực quan).
- Nhập **Ghi chú** (tùy chọn).
- Chọn **Ngày** (mặc định là ngày hiện tại, bấm vào để mở Material 3 `DatePickerDialog` hoặc `android.app.DatePickerDialog` chọn ngày mong muốn).
- Nút **Lưu** và **Xóa** (khi đang ở chế độ sửa).

**C. Màn hình Thống kê chi tiêu theo tháng:**
- Đồng bộ với bộ chọn tháng (< Tháng MM/yyyy >) để xem thống kê chi tiêu của từng tháng.
- Hiển thị tổng chi tiêu của tháng và phần **Biểu đồ thanh ngang đơn giản (Horizontal Bar Chart)** tự vẽ bằng Jetpack Compose (`Box` / `Canvas` / `LinearProgressIndicator` tùy biến, không dùng thư viện ngoài).
- Mỗi hạng mục chi tiêu có: Tên hạng mục, thanh tiến trình tỷ lệ so với tổng chi (hoặc so với hạng mục cao nhất), số tiền đã chi và phần trăm (%). Sắp xếp từ hạng mục chi nhiều nhất đến ít nhất.
- Có phần tóm tắt nhỏ hoặc Empty State nếu tháng đó chưa có khoản chi tiêu nào.

### 4. TÀI LIỆU KÈM THEO (`README.md`)
- Tạo file `README.md` ở thư mục gốc của dự án bằng **tiếng Việt**, trình bày sạch sẽ bằng Markdown gồm các mục:
  1. Giới thiệu dự án "Sổ Chi Tiêu" và mục đích phục vụ sinh viên.
  2. Các tính năng chính của ứng dụng.
  3. Công nghệ và kiến trúc sử dụng (Kotlin, Jetpack Compose, Material 3, MVVM, StateFlow, SharedPreferences + JSON, Offline 100%, minSdk 24).
  4. Cấu trúc thư mục mã nguồn.
  5. Hướng dẫn mở và chạy dự án bằng Android Studio.
  6. Thông tin tác giả: **Panyasack Vilasack — MSSV: LAOS225001 — Lớp: K59.KTP.K01**.

Hãy tạo đầy đủ toàn bộ các file cấu hình Gradle, `AndroidManifest.xml`, các file mã nguồn Kotlin được tổ chức sạch sẽ theo gói (`data`, `ui/theme`, `ui/screens`, `ui/components`, `viewmodel`), file tài nguyên (`strings.xml`, `themes.xml`) và `README.md` để dự án có thể build và chạy ngay không lỗi.
```

### 1.3. Hình ảnh

<img src="images/01-y-tuong-prompt.png" width="700" alt="Trao đổi với AI trong Google AI Studio Playground để tinh chỉnh prompt">

*Hình 01 — Google AI Studio Playground: người dùng gửi ý tưởng, AI trả lời bằng một prompt hoàn chỉnh để dán thẳng vào AI Studio Build.*

<img src="images/01a-y-tuong-nguoi-dung.png" width="700" alt="Tin nhắn ý tưởng ban đầu của người dùng trong Playground">

*Hình 01a — Tin nhắn ý tưởng ban đầu của người dùng trong Playground.*

<img src="images/01b-prompt-da-tinh-chinh.png" width="700" alt="Prompt hoàn chỉnh do AI trả lời trong Playground">

*Hình 01b — Prompt hoàn chỉnh do AI trả lời (nội dung đầy đủ ở mục 1.2).*

---

## Bước 2. Sinh mã nguồn bằng Google AI Studio

### 2.1. Gửi prompt vào AI Studio chế độ Build

- Mở **Google AI Studio → Build → New app → "Build an Android app"**, dán nguyên văn prompt hoàn chỉnh ở mục 1.2.
- **Lần gửi đầu tiên:** AI Studio (Gemini Helium, *Ran for 20s*) trả lời rằng môi trường dự án chưa sẵn sàng:

  > "Hiện môi trường dự án (không gian lưu trữ và biên dịch) chưa sẵn sàng nên mình chưa thể đọc, tạo hoặc biên dịch các file mã nguồn cho ứng dụng Sổ Chi Tiêu. Bạn vui lòng tải lại trang hoặc thử gửi lại yêu cầu sau giây lát để hệ thống khởi tạo lại môi trường, mình sẽ triển khai đầy đủ dự án ngay."

- **Gửi lại tin nhắn thứ hai:** `Môi trường dự án đã sẵn sàng chưa? Hãy tiếp tục và triển khai đầy đủ dự án ứng dụng Android Sổ Chi Tiêu theo đúng prompt ở trên.`
- Kết quả: **Gemini Helium • Ran for 5m 14s** — AI sinh đầy đủ dự án và tự đổi tên ứng dụng thành **"Sổ Chi Tiêu"** (mô tả: *"Ứng dụng quản lý chi tiêu cá nhân offline 100% — Kotlin + Jetpack Compose Material 3"*). URL ứng dụng: <https://aistudio.google.com/apps/d6e79ee3-90bb-4a3a-afee-d7efa6713035>

Kết quả AI Studio tạo ra (đã kiểm tra khi mở ZIP):

- Mã nguồn Kotlin theo mô hình MVVM: `MainActivity.kt`, `data/` (`TransactionModels.kt`, `FormatUtils.kt`, `TransactionRepository.kt`), `viewmodel/ExpenseViewModel.kt`, `ui/theme/`, `ui/components/`, `ui/screens/` (`OverviewScreen.kt`, `StatisticsScreen.kt`).
- Giao diện Material 3 tiếng Việt, font **Be Vietnam Pro** đóng gói cục bộ trong `res/font/`, bộ icon ứng dụng đầy đủ, 8 giao dịch mẫu ở lần mở đầu tiên.
- Lưu trữ `SharedPreferences` + `org.json`; các thư viện Room, Firebase, Retrofit, Moshi… đã bị comment/loại bỏ khỏi `build.gradle.kts`; `AndroidManifest.xml` không khai báo quyền `INTERNET`.
- Cấu hình: AGP 9.1.1, Kotlin 2.4.21, Gradle 9.3.1, Compose BOM 2026.06.01, `compileSdk`/`targetSdk` 37, `minSdk` 24, `applicationId` `com.laos225001.sochitieu`.
- Có sẵn `README.md` tiếng Việt (8,8 KB) với đầy đủ thông tin tác giả **Panyasack Vilasack — MSSV LAOS225001 — Lớp K59.KTP.K01**.
- Ngoài ra còn có các bài kiểm thử đơn vị/Robolectric trong `app/src/test/` (AI Studio cho biết đã biên dịch và chạy qua trong môi trường của nó).

<img src="images/02-aistudio-sinh-code.png" width="750" alt="Google AI Studio Build sinh mã nguồn ứng dụng Sổ Chi Tiêu thành công, kèm preview">

*Hình 02 — Google AI Studio (Build): Gemini Helium chạy 5m14s, sinh xong dự án; khung Preview bên phải hiển thị ứng dụng "Sổ Chi Tiêu" đang hoạt động với 8 giao dịch mẫu.*

<img src="images/02b-aistudio-code.png" width="750" alt="Tab Code của AI Studio với cây tệp dự án và metadata.json">

*Hình 02b — Tab Code của AI Studio: cây tệp dự án (`app`, `gradle`, `build.gradle.kts`, `gradlew`, `metadata.json`, `README.md`, `settings.gradle.kts`…) và `metadata.json`.*

### 2.2. Đưa mã nguồn lên GitHub

- Tạo repo **Public**: `TEE0419_BaiTap2_QuanLyChiTieu_LAOS225001` trên tài khoản GitHub `vilasackaiy`.
- Trong AI Studio chọn **Export → Download ZIP** để tải toàn bộ mã nguồn (tệp ZIP 781.450 byte, 55 tệp), giải nén và sao chép vào thư mục repo đã clone.
  - Lý do không bấm nút "Push to GitHub" trực tiếp trong AI Studio: repo đích đã được tạo trước và cần kiểm tra, bổ sung `.gitignore`, chỉnh `README.md`, thêm ảnh minh họa cùng `gradlew.bat` trước khi push; việc push bằng Git giúp chủ động kiểm soát toàn bộ nội dung.
- Bổ sung vào repo:
  - `README.md`: thêm mục **Ý tưởng**, thông tin học phần/GitHub/repo/nhật ký và mục **Hình ảnh minh họa**.
  - `.gitignore`: bỏ qua `.idea/`, `local.properties`, `debug.keystore` (không đưa khóa ký và cấu hình máy cá nhân lên repo).
  - `gradlew.bat` + `gradle/wrapper/gradle-wrapper.jar` (xem Bước 3).
- Commit đầu tiên trên nhánh `main`: `d8b7c39` — *"Bai tap 2: Vibe coding ung dung So Chi Tieu bang Google AI Studio"* (tác giả `aiy1814`), sau đó `git push -u origin main`.

<img src="images/03-push-github.png" width="750" alt="Trang repo GitHub Public sau khi push commit đầu tiên">

*Hình 03 — Repo GitHub ở chế độ Public sau khi push: nhánh `main`, 1 commit (`d8b7c39`), đầy đủ thư mục `app`, `gradle`, `images`, `.gitignore`, `README.md` và phần About mô tả dự án.*

---

## Bước 3. Biên dịch bằng Android Studio

### 3.1. Môi trường và clone mã nguồn

- Máy: Windows, RAM 8 GB; **Android Studio 2026.2.3 Patch 1** (dùng sẵn JDK đi kèm — JetBrains Runtime), Android SDK Platform 36 & 37.0, Build-Tools 36.0.0 & 37.0.0.
- Thư mục làm việc là bản clone của repo trên máy, tạo bằng `git clone https://github.com/vilasackaiy/TEE0419_BaiTap2_QuanLyChiTieu_LAOS225001`; sau khi push (Bước 2) thư mục này được mở trực tiếp trong Android Studio để đồng bộ và build.

### 3.2. Các vấn đề gặp phải khi build từ ZIP của AI Studio và cách xử lý

| # | Vấn đề thực tế | Cách xử lý |
|---|---|---|
| 1 | Gói ZIP AI Studio **không có `gradlew.bat`** (chỉ có `gradlew` cho Linux/macOS) nên không chạy được `gradlew.bat` trên Windows. | Build lần đầu bằng **Git Bash** (`./gradlew :app:assembleDebug`) với `JAVA_HOME` trỏ tới JBR của Android Studio → thành công (xem 3.3). Sau đó tạo lại wrapper đầy đủ bằng Gradle 9.3.1: `gradle wrapper --gradle-version 9.3.1` → sinh `gradlew.bat`, `gradlew`, `gradle/wrapper/gradle-wrapper.jar`; đã kiểm tra `gradlew.bat :app:assembleDebug` → `BUILD SUCCESSFUL`. |
| 2 | Gói ZIP **không có `debug.keystore`** để ký APK debug. | Tạo bằng `keytool` (JBR): `keytool -genkeypair -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"`. File `debug.keystore` và `local.properties` (`sdk.dir=...`) được để trong `.gitignore`, không commit. |
| 3 | Plugin Google Services cảnh báo `File google-services.json is missing`. | Không dùng Firebase nên không tạo file này; dự án đặt `missingGoogleServicesStrategy = WARN` nên build vẫn thành công, cảnh báo không ảnh hưởng APK. |
| 4 | Kotlin cảnh báo `Icons.Rounded.ReceiptLong` và `Icons.Rounded.TrendingUp` đã deprecated. | Chỉ là cảnh báo (gợi ý dùng `Icons.AutoMirrored.Rounded...`), không ảnh hưởng biên dịch và chạy; giữ nguyên mã nguồn do AI Studio sinh. |

### 3.3. Kết quả biên dịch

- **Build dòng lệnh (Git Bash):** `./gradlew :app:assembleDebug --console=plain` → `BUILD SUCCESSFUL in 7m 17s` (39 tác vụ), sinh `app/build/outputs/apk/debug/app-debug.apk` (19.074.261 byte).
- **Build trong Android Studio:**
  1. Mở Android Studio → **Open** → chọn thư mục `TEE0419_BaiTap2_QuanLyChiTieu_LAOS225001` → **Trust Project**.
  2. Gradle sync thành công (dùng JDK JBR đi kèm và Android SDK khai báo trong `local.properties`).
  3. Mở **Find Action** (`Ctrl+Shift+A`), gõ `Build APK` → chọn hành động **Generate APKs** (trong bản Android Studio 2026.2.3, hành động này chạy `assembleDebug` cùng các tác vụ build đi kèm).
  4. Kết quả: thông báo **"Generate APKs — Build completed successfully for 1 module. Module 'SoChiTieu.app': locate or analyze the APK."** và **"Gradle build finished in 2 m 36 s 18 ms"**.

<img src="images/04-android-studio-build.png" width="750" alt="Android Studio build thành công APK cho module SoChiTieu.app">

*Hình 04 — Android Studio: dự án đã sync, README.md đang mở và thông báo Generate APKs "Build completed successfully for 1 module".*

---

## Bước 4. Chạy thử ứng dụng trên máy ảo Android

### 4.1. Chuẩn bị máy ảo (Android Emulator)

- Trong Setup Wizard của Android Studio đã cài sẵn AVD **`Medium_Phone_API_37.0`**: thiết bị `medium_phone`, **Android 17 (API 37)**, Google APIs Play Store, màn hình 1080×2400 (420 dpi), RAM 2048 MB, ảnh hệ thống `system-images;android-37.0;google_apis_playstore;x86_64`.
- Ban đầu có thử tạo thêm AVD nhẹ hơn `SoChiTieu_API36` với ảnh `android-36;default;x86_64`, nhưng ảnh này thiếu tệp `kernel-ranchu` nên emulator báo lỗi *"This AVD's configuration is missing a kernel file! Please ensure the file "kernel-ranchu" is in the same location as your system image."* → đã xóa AVD đó và dùng `Medium_Phone_API_37.0`.
- Khởi động emulator: `emulator -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim -gpu auto -no-audio`. Emulator dùng tăng tốc **WHPX (Windows Hypervisor Platform)** báo hoạt động bình thường; máy chỉ có 7.831 MB RAM khả dụng (đề nghị 16.384 MB) nên cảnh báo *Compatibility Warnings* hiện ra khi khởi động — đã chọn tiếp tục và đóng Android Studio để giải phóng RAM.
- Boot xong: `adb devices` → `emulator-5554  device`; `sys.boot_completed = 1`; `ro.build.version.release = 17`; `wm size = 1080x2400`.

### 4.2. Cài đặt và khởi chạy

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk      # -> Success
adb shell am start -W -n com.laos225001.sochitieu/.MainActivity
# -> Status: ok, LaunchState: COLD, TotalTime: 14797 (lần đầu), 8406 (lần mở lại)
```

- Lần mở đầu tiên, hệ thống máy ảo hiện hộp thoại *"Digital Wellbeing isn't responding"* (ứng dụng hệ thống của Google, không liên quan đến Sổ Chi Tiêu) → chọn **Wait**; sau đó ứng dụng hiển thị bình thường.

<img src="images/05-app-chay-tren-dien-thoai.png" width="750" alt="Ứng dụng Sổ Chi Tiêu đang chạy trong cửa sổ Android Emulator trên máy tính">

*Hình 05 — Ứng dụng "Sổ Chi Tiêu" đang chạy trên máy ảo Android (`Android Emulator - Medium_Phone_API_37.0:5554`), cửa sổ emulator ở phía trước, trang repo GitHub ở phía sau.*

<img src="images/05b-app-tong-quan.png" width="270" alt="Ảnh chụp màn hình Tổng quan của ứng dụng Sổ Chi Tiêu">

*Hình 05b — Ảnh chụp trực tiếp màn hình máy ảo (1080×2400): màn hình **Tổng quan** với badge "Offline", bộ chọn "Tháng 12/2026", thẻ số dư còn lại 2.265.000 ₫, tổng thu nhập 4.700.000 ₫, tổng chi tiêu 2.435.000 ₫, "Đã chi 51,8% thu nhập", thanh tìm kiếm và danh sách 8 giao dịch mẫu nhóm theo ngày.*

### 4.3. Kiểm thử các chức năng chính (thao tác thật trên máy ảo qua `adb`)

| Chức năng | Thao tác thực tế | Kết quả quan sát được |
|---|---|---|
| **Thêm giao dịch** | Bấm nút nổi `+` → form "Thêm giao dịch mới": chọn *Chi tiêu*, nhập `35000` (hiện `= 35.000 ₫`), chọn hạng mục *Đi lại*, ghi chú `Ve xe buyt`, ngày mặc định *Hôm nay, 30/12/2026* → bấm **Lưu**. | Giao dịch "Đi lại — Ve xe buyt · 18:28 — **-35.000 ₫**" xuất hiện đầu danh sách ngày hôm nay. Số dư còn lại **2.265.000 → 2.230.000 ₫**, Tổng chi tiêu **2.435.000 → 2.470.000 ₫**, tỷ lệ chi **51,8% → 52,6%**. |
| **Tìm kiếm** | Gõ `buyt` vào thanh tìm kiếm. | Danh sách chỉ còn đúng giao dịch vừa thêm; bấm `X` để xóa từ khóa và hiện lại toàn bộ. |
| **Chỉnh sửa** | Chạm vào giao dịch "Ve xe buyt" → form "Chỉnh sửa giao dịch" hiện đúng dữ liệu cũ → đổi số tiền thành `40000` → bấm **Cập nhật**. | Dòng giao dịch đổi thành **-40.000 ₫**; Số dư còn lại **2.225.000 ₫**, Tổng chi tiêu **2.475.000 ₫**, tỷ lệ chi **52,7%**. |
| **Xóa** | Bấm biểu tượng thùng rác → hộp thoại "Xóa giao dịch này? Bạn có chắc chắn muốn xóa khoản Đi lại (40.000 ₫)? Thao tác này không thể hoàn tác." → bấm **Xóa**. | Giao dịch bị xóa khỏi danh sách; số liệu trở về **2.265.000 ₫ / 2.435.000 ₫** (51,8%). |
| **Chọn ngày** | Trong form thêm giao dịch, chạm vào ô "Ngày giao dịch". | Mở hộp thoại lịch Material 3 ("Select date", tháng 12/2026, ngày 30 được chọn sẵn) với nút **Hủy / Chọn**; bấm Hủy để đóng. |
| **Thống kê** | Chuyển sang tab **Thống kê**. | "So sánh Thu – Chi": Thu nhập 4.700.000 ₫ / Chi tiêu 2.435.000 ₫; "Tổng chi tiêu tháng **2.435.000 ₫** — 6 khoản chi"; "Trung bình/khoản 405.833 ₫"; "Chi nhiều nhất: Tiền trợ (73,9%)"; biểu đồ thanh ngang theo hạng mục: Tiền trợ 1.800.000 ₫ (73,9%), Mua sắm 240.000 ₫ (9,9%), Học tập 185.000 ₫… |
| **Lưu trữ offline** | `adb shell am force-stop com.laos225001.sochitieu` rồi mở lại ứng dụng. | Dữ liệu vẫn còn nguyên (8 giao dịch mẫu, số dư 2.265.000 ₫); trong bộ nhớ ứng dụng có tệp `shared_prefs/so_chi_tieu_prefs.xml` (2.426 byte). `AndroidManifest.xml` không khai báo quyền `INTERNET`. |

<img src="images/05c-app-thong-ke.png" width="270" alt="Ảnh chụp màn hình Thống kê của ứng dụng Sổ Chi Tiêu">

*Hình 05c — Tab **Thống kê**: so sánh Thu – Chi, tổng chi tiêu tháng, số khoản chi, trung bình mỗi khoản, hạng mục chi nhiều nhất và biểu đồ thanh ngang theo hạng mục.*

<img src="images/05d-them-giao-dich.png" width="270" alt="Form thêm giao dịch đã nhập đủ thông tin">

*Hình 05d — Form **Thêm giao dịch mới** trước khi bấm Lưu: Chi tiêu, 35.000 ₫, hạng mục Đi lại, ghi chú "Ve xe buyt", ngày 30/12/2026.*

<img src="images/05e-chinh-sua-giao-dich.png" width="270" alt="Form chỉnh sửa giao dịch hiện dữ liệu cũ">

*Hình 05e — Form **Chỉnh sửa giao dịch** mở ra khi chạm vào giao dịch, hiển thị đúng dữ liệu cũ và hai nút Xóa / Cập nhật.*

<img src="images/05f-tim-kiem.png" width="270" alt="Kết quả tìm kiếm từ khóa buyt">

*Hình 05f — **Tìm kiếm** với từ khóa "buyt": chỉ còn giao dịch khớp.*

<img src="images/05g-xac-nhan-xoa.png" width="270" alt="Hộp thoại xác nhận xóa giao dịch">

*Hình 05g — Hộp thoại **xác nhận xóa** trước khi xóa giao dịch (Hủy / Xóa).*

---

## Kết quả đạt được và bài học kinh nghiệm

### Kết quả

- Repo GitHub **Public** chứa đầy đủ mã nguồn do Google AI Studio sinh ra, `README.md`, `nhatky.md` và toàn bộ ảnh minh họa trong `images/`.
- Ứng dụng **Sổ Chi Tiêu** biên dịch thành công bằng cả dòng lệnh (`gradlew`) lẫn Android Studio (**Generate APKs**), cho ra `app-debug.apk` (~19 MB).
- Ứng dụng cài đặt và chạy ổn định trên máy ảo Android 17 (API 37); các chức năng thêm, sửa, xóa, chọn ngày, tìm kiếm, thống kê theo tháng và lưu trữ offline đều hoạt động đúng như prompt.

### Bài học kinh nghiệm

1. **Prompt càng ràng buộc kỹ thuật rõ thì mã nguồn sinh ra càng sát yêu cầu:** nêu rõ `SharedPreferences + org.json`, cấm Room/Gson/Firebase/INTERNET, `minSdk 24`, `applicationId`, tên tác giả… giúp AI Studio không tự thêm thư viện ngoài.
2. **AI Studio có thể cần gửi lại yêu cầu:** lần gửi đầu tiên báo môi trường dự án chưa sẵn sàng; chỉ cần chờ và gửi lại là AI sinh đầy đủ dự án (5m14s).
3. **Gói ZIP của AI Studio chưa đủ để build ngay trên Windows:** thiếu `gradlew.bat` và `debug.keystore` — cần bổ sung wrapper (qua Git Bash hoặc `gradle wrapper`) và tạo khóa debug bằng `keytool`; không đưa các tệp máy cá nhân lên repo.
4. **Máy cấu hình thấp (RAM 8 GB) nên đóng Android Studio khi chạy emulator** để emulator boot và thao tác mượt hơn; các AVD dùng ảnh hệ thống không đầy đủ (thiếu `kernel-ranchu`) sẽ không khởi động được.
5. **Kiểm thử thật bằng thao tác trên máy ảo** (thêm → tìm → sửa → xóa → thống kê → mở lại ứng dụng) giúp phát hiện và xác nhận đúng hành vi, số liệu cập nhật tức thì trên giao diện.

### Danh mục ảnh minh họa trong thư mục `images/`

| Tệp | Nội dung |
|---|---|
| `01-y-tuong-prompt.png` | Trao đổi với AI trong Google AI Studio Playground để tinh chỉnh prompt (Bước 1) |
| `01a-y-tuong-nguoi-dung.png` | Tin nhắn ý tưởng ban đầu của người dùng |
| `01b-prompt-da-tinh-chinh.png` | Prompt hoàn chỉnh do AI trả lời |
| `02-aistudio-sinh-code.png` | AI Studio Build sinh mã nguồn xong kèm preview ứng dụng (Bước 2) |
| `02b-aistudio-code.png` | Tab Code của AI Studio với cây tệp dự án |
| `03-push-github.png` | Trang repo GitHub Public sau khi push commit đầu tiên |
| `04-android-studio-build.png` | Android Studio build thành công APK (Bước 3) |
| `05-app-chay-tren-dien-thoai.png` | Ứng dụng chạy trên máy ảo Android trong cửa sổ Android Emulator (Bước 4) |
| `05b-app-tong-quan.png` | Ảnh chụp màn hình Tổng quan của ứng dụng |
| `05c-app-thong-ke.png` | Ảnh chụp màn hình Thống kê của ứng dụng |
| `05d-them-giao-dich.png` | Form thêm giao dịch đã nhập thông tin |
| `05e-chinh-sua-giao-dich.png` | Form chỉnh sửa giao dịch |
| `05f-tim-kiem.png` | Kết quả tìm kiếm theo ghi chú |
| `05g-xac-nhan-xoa.png` | Hộp thoại xác nhận xóa giao dịch |
