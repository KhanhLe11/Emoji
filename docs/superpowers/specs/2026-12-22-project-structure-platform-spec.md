# Thiết kế: Dựng khung dự án EmojiBattery (Compose, chưa Firebase)

- **Ngày:** 2026-12-22
- **Trạng thái:** đã duyệt 2026-12-22, có chỉnh: Splash và Welcome back là hai Activity riêng
- **Quy mô:** project (app mới)

## Brainstorm Session Info

- **Plugin version:** android-wf 1.7.5
- **Initial prompt:** bạn tiến hành phân tích @BASE_PROJECT_GUIDE.md và tiến hành setup cấu trúc dự án dự án này viết theo Jetpack Compose và chưa cần setup firebse bạn không cần nói về quá trình phân tích

> **Cập nhật 2026-12-22:** theo yêu cầu, đã xoá toàn bộ code mẫu (`Sample*`, MVVM mẫu của Main, test mẫu) và phần tracking màn hình (`ScreenTracking`, `screenName`). Main hiện là màn trống. Các đoạn bên dưới nói về màn mẫu, Room mẫu và `TrackScreenViews` chỉ còn giá trị tham khảo. Room vẫn có sẵn trong Gradle; tạo database khi có entity thật.

## 1. Mục đích

Biến template XML mặc định của Android Studio trong `new_app` thành khung dự án theo `BASE_PROJECT_GUIDE.md` và `ANDROID_STANDARD.md`, để các tính năng sau chỉ việc thêm vào. Lý do cụ thể hơn người dùng chưa nêu; đây là cách hiểu từ yêu cầu.

**Mục tiêu**
- Build debug và release thành công, app mở được Splash → Main.
- Có một màn mẫu MVVM đầy đủ, đúng chuẩn, để màn mới làm theo.
- Không cần key, token hay file cấu hình nào từ bên ngoài.

**Không làm trong đợt này**
- Firebase (google-services, FCM, Analytics, Crashlytics, Remote Config).
- Lutech Ads & Billing SDK, Adjust, TikTok.
- Language, Intro, Paywall, Settings và tính năng emoji battery.
- CI/CD, script `renameProject`.

**Cần tránh**
- Package rỗng hoặc class giả chỉ để "đủ cây thư mục" trong guide.
- Code XML/ViewBinding còn sót lại.

## 2. Ràng buộc

- Package, namespace, applicationId: `com.at1consult.emojibattery`. Tên app giữ `AT1EmojiBattery`.
- Giữ AGP 9.3.3, Gradle 9.5.0, compileSdk 37.1 (bộ Compose ở mục 5 yêu cầu), targetSdk 37, minSdk 24, JVM target 11 của template.
- Một module `app`. Không dùng Hilt/Dagger.
- Khi guide và `ANDROID_STANDARD.md` khác nhau, theo `ANDROID_STANDARD.md`.

## 3. Cấu trúc

```text
app/src/main/
├── cpp/
│   ├── CMakeLists.txt
│   └── native-lib.cpp              # base URL tạm
└── java/com/at1consult/emojibattery/
    ├── ads/ConfigName.kt           # chỗ dành cho tên vị trí ads / product ID, chưa có giá trị
    ├── app/                        # MyApplication (Timber, Koin), AppForegroundTracker
    ├── common/
    │   ├── Result.kt               # sealed Loading / Success / Error
    │   └── base/BaseAppComposeActivity.kt
    ├── component/                  # AppButton, AppTopBar
    ├── data/
    │   ├── api/                    # SampleApiService, model/SampleResponse
    │   ├── local/
    │   │   ├── database/SampleDatabase.kt
    │   │   ├── dao/SampleDao.kt
    │   │   ├── model/              # SampleEntity (Room), Sample (model cho UI)
    │   │   ├── mapper/SampleMapper.kt
    │   │   ├── prefs/MyDataStore.kt
    │   │   └── repository/SampleRepository.kt
    │   └── remote/Secrets.kt       # cầu nối JNI
    ├── di/MainModule.kt            # appModule, apiModule, repositoryModule, viewModelModules
    ├── navigation/                 # Destination, Navigator, NavigatorImpl, AppNavDisplay, ScreenTracking
    ├── ui/
    │   ├── splash/                 # SplashActivity, SplashRoute, SplashScreen, SplashViewModel, SplashUiEffect
    │   ├── welcomeback/            # WelcomeBackActivity, WelcomeBackScreen
    │   ├── main/                   # MainActivity, MainRoute, MainScreen, MainViewModel,
    │   │                           # MainUiState, MainUiAction, MainUiEffect, component/
    │   └── theme/                  # Color, Type, Theme (BaseProjectTheme)
    └── utils/                      # Constants, TestTags
```

**Có trong guide nhưng chưa tạo:** `service/` (FCM), `receiver/`, `interfaces/`, `widget/`, `ui/adapter/`, `common/delegate/`, `common/enums/`, `common/extension/`, `RemoteConfigManager`. Chúng phục vụ Firebase, ads, XML, hoặc hiện chưa có nội dung thật. Tạo khi có tính năng cần đến.

**Xoá khỏi template:** `activity_main.xml`, `MainActivity.kt` ở package gốc, các dependency `appcompat`, `constraintlayout`, `material` (View). Theme XML chuyển sang theme nền tảng `NoActionBar`, chỉ có bản sáng. Hai file test mẫu của Android Studio giữ nguyên.

## 4. Cách hoạt động

**Khởi động.** `MyApplication` khởi tạo Timber (chỉ bản debug) và Koin. Ở bản debug, nó gọi `Secrets.getBaseUrl()` một lần và log thành công/thất bại, không log giá trị, để lỗi sai tên hàm JNI lộ ra ngay khi mở app.

**Activity.** Ba Activity, đều kế thừa `BaseAppComposeActivity`: `SplashActivity` (launcher), `MainActivity`, `WelcomeBackActivity`. Lớp base kế thừa `ComponentActivity`, bật edge-to-edge, bọc nội dung bằng `BaseProjectTheme` và bật test tag cho QA. Các tính năng sau này là `Destination` trong `MainActivity`.

**Welcome back.** Hiện chỉ có giao diện: chưa nơi nào mở `WelcomeBackActivity`, logic mở màn này sẽ làm sau. Màn này hiện logo, lời chào và nút Tiếp tục; bấm nút hoặc Back thì đóng, trở về đúng chỗ cũ. Khi gắn Lutech Ads SDK: SDK tự mở màn này, và `WelcomeBackActivity` kế thừa lớp base của SDK.

**Navigation.** `Destination` là sealed interface `NavKey` có serialize, hiện có `Main`, mỗi cái khai báo `screenName`. Back stack giữ được qua xoay màn hình và khi hệ thống kill process. `Navigator` có `push`, `replace`, `replaceAll`, `pop`; chỉ tầng UI được dùng. `TrackScreenViews` hiện log qua Timber; khi có Firebase chỉ thay phần thân hàm này. Dialog tự log tên của nó vì không nằm trong back stack.

**Splash.** Hiện logo và tên app, đọc DataStore một lần rồi mở `MainActivity` và tự đóng. Đọc lỗi thì dùng giá trị mặc định và vẫn đi tiếp. Không chờ giả.

**Main (màn mẫu).** Danh sách item lưu trong Room, có thêm, sửa, xoá:

```text
┌──────────────────────────┐
│ AT1EmojiBattery          │
├──────────────────────────┤
│ Item 1          [✎] [🗑] │
│ Item 2          [✎] [🗑] │
│                          │
│        [ Thêm item ]     │
└──────────────────────────┘
```

- `MainUiState` là data class immutable, danh sách bọc trong `Result<T>`; có trạng thái loading, trống, và lỗi kèm nút thử lại.
- UI chỉ gọi `viewModel.onAction(action)`. Thông báo kết quả đi qua `MainUiEffect` (`Channel` buffered) và hiện bằng Snackbar.
- Thao tác ghi dùng `Mutex`; coroutine bắt lỗi và rethrow `CancellationException`.
- Thêm/sửa dùng một dialog nhập tên; chữ đang nhập được giữ khi xoay màn hình.

**Mạng.** Retrofit + OkHttp + Gson với timeout 30 giây, base URL lấy từ `Secrets`. `SampleApiService` là mẫu khai báo; chưa màn nào gọi vì URL đang là `https://example.com/`. Mọi field Gson có `@SerializedName`, nullable hoặc có giá trị mặc định.

**DataStore.** `MyDataStore` có key `onboarding_completed` (mặc định `false`), dành cho luồng Language/Intro sau này. Không tạo `AppPreferences` bằng SharedPreferences vì sẽ trùng vai trò.

**Release.** Bật R8 (tối ưu + rút gọn tài nguyên). Giữ `Secrets` bằng `@Keep`.

## 5. Phiên bản thư viện

Bản ổn định mới nhất tra trên Google Maven và Maven Central ngày 2026-12-22:

| Thư viện | Bản | Thư viện | Bản |
|---|---|---|---|
| Kotlin / Compose compiler | 2.4.21 | Koin BOM | 4.2.2 |
| KSP | 2.3.16 | Retrofit | 3.0.0 |
| Compose BOM | 2026.12.00 | OkHttp | 5.5.1 |
| Navigation 3 | 1.2.2 | Gson | 2.15.0 |
| Lifecycle | 2.11.1 | Coil 3 | 3.7.0 |
| Activity Compose | 1.13.1 | Lottie Compose | 6.7.1 |
| Room | 2.8.5 | kotlinx-serialization | 1.13.0 |
| DataStore | 1.3.0 | Coroutines | 1.11.0 |
| Timber | 5.0.1 | Lifecycle Process (cho `AppForegroundTracker`) | 2.11.1 |

Kotlin 2.5.0 là bản mới nhất nhưng R8 của AGP 9.3.3 không đọc được metadata của nó, nên dùng 2.4.21. Xung đột về sau: hạ thư viện gây lỗi xuống bản ổn định gần nhất; không tự nâng AGP hay Gradle.

NDK 28.2.13676358 và CMake 3.22.1 (đều đã cài trên máy).

## 6. Cách làm đã chọn

Người dùng chọn **A – chưa gắn Lutech Ads & Billing SDK**. Nội dung đầy đủ ở mục Approaches cuối tài liệu. Khi gắn SDK sau này cần sửa: `BaseAppComposeActivity`, `MyApplication`, `SplashActivity`, `WelcomeBackActivity`, `settings.gradle.kts`.

## 7. Để người làm tự quyết

- Bảng màu và kiểu chữ tạm (Material3 sáng/tối); sẽ thay khi có thiết kế.
- Cách chia commit, tên biến, bố cục chi tiết của màn mẫu.

## 8. Luồng app của team

- Splash và Main gắn tag `screen_splash`, `screen_home`; phần riêng dùng tag `feat_main_*` và `feat_welcomeback_*`.
- Welcome back chưa có logic mở. Khi làm: chỉ mở từ `MainActivity`, tức là sau khi người dùng đã qua Splash và (sau này) onboarding.
- Language đứng trước Intro, và các mặc định/câu hỏi khác về Language, Intro, Paywall, ads sẽ được chốt khi làm luồng mở app lần đầu.

## 9. App Quality

- `LT_Screen_States` — Loading, empty and error states → màn Main có đủ ba trạng thái, lỗi có nút thử lại.
- `Theme_Support` — Light and dark theme → Accepted exception, 2026-12-22: app chỉ có giao diện sáng, theo yêu cầu của người dùng; thanh hệ thống cố định kiểu sáng để icon luôn đọc được.
- `Visual_Contrast` — Text contrast → dùng cặp màu `on*` của Material3.
- `Back_Button_Nav` — Standard Back → Back ở Main thoát app, không quay lại Splash.
- `Fullscreen_Display`, `Responsive_adaptive_layouts` — không khoá hướng màn hình; nội dung giới hạn chiều rộng trên màn lớn.
- `LT_Network_Failure_Handling` — Network failures handled → client có timeout; phần thử lại và fallback áp dụng khi có màn gọi mạng.
- `LT_Page_Size_16KB` — 16 KB page size → NDK 28 căn lề 16 KB mặc định cho `native-lib`.
- `LT_Dependency_Approval` — New dependency approved → duyệt thiết kế này là duyệt danh sách ở mục 5.
- `App_Startup_Time` — Fast start → Splash không chờ giả.
- `Minimize_Permissions` — chỉ khai báo `INTERNET` (quyền thường, không hỏi người dùng), vì Retrofit không hoạt động nếu thiếu.
- Chưa thuộc đợt này: `LT_Privacy_Policy_Link` (làm cùng Settings, bắt buộc trước khi phát hành).

**Mục `ANDROID_STANDARD.md` áp dụng:** A, B, C, D, E, F, G, K, L, M. Không áp dụng: H (không có XML), I và J (chưa gắn SDK).

## 10. Kiểm chứng

**Build:** `./gradlew :app:assembleDebug` và `./gradlew :app:assembleRelease` đều thành công.

**Trên emulator (bản debug):**
1. Mở app: Splash rồi tới Main; Logcat báo `Secrets` nạp thành công.
2. Danh sách trống hiện trạng thái trống. Thêm, sửa, xoá item; mỗi thao tác có Snackbar.
3. Tắt hẳn app rồi mở lại: item vẫn còn.
4. Back ở Main thoát app. Ở Main bấm Home rồi mở lại: về thẳng Main, không hiện Welcome back (chưa có logic mở).
5. Xoay màn hình khi đang nhập trong dialog, rồi kill process và mở lại từ Recents: không crash, không mất chữ đang nhập.
6. Font 1.3 và kích thước tablet: chữ không bị cắt, đọc được. Bật dark mode của máy: app vẫn sáng, icon trên thanh trạng thái vẫn rõ.
7. TalkBack đọc đúng nút sửa và xoá.

**Bản release:** ký tạm bằng debug keystore, cài và lặp lại bước 1–2 để bắt lỗi do R8.

**Không kiểm:** offline (chưa màn nào gọi mạng); hiệu năng (chưa có danh sách dài hay ảnh).

## Brainstorm Q&A

### Clarifying Questions

**Q:** Còn một điểm cần bạn chọn: guide có sẵn Lutech Ads & Billing SDK, nhưng cấu hình ads của SDK được điều khiển qua Firebase Remote Config. Bạn chọn A hay B?
**A:** tôi chọn A như bạn đề xuất và tôi đã add thêm file @ANDROID_STANDARD.md bạn tiếp tục công việc

**Q:** Bạn có duyệt bản thiết kế này, gồm cả danh sách thư viện ở mục 5, để tôi lập kế hoạch rồi dựng khung trong `new_app` không?
**A:** 1/ hãy tạo Splash là Welcomeback là 2 Activity riêng 2/ đúng 3/ đúng 4/ đúng 5/ đúng 6/ đúng

### Approaches

**Option A — Chưa gắn SDK (đề xuất, đã chọn):** chỉ chừa sẵn package `ads/` và một base activity Compose riêng. Project build được ngay, không cần key. Đổi lại, khi có Firebase phải sửa base activity, `MyApplication` và Splash để gắn SDK.

**Option B — Gắn SDK luôn, dùng cấu hình ads mặc định trong app:** sau này ít phải sửa hơn. Đổi lại, bạn cần cung cấp key GitHub Packages và Adjust token. Tôi cũng chưa kiểm chứng SDK có chạy ổn khi thiếu `google-services.json` hay không.
