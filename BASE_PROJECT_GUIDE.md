# 🚀 TÀI LIỆU HƯỚNG DẪN BỘ BASE PROJECT (BASE_PROJECT_GUIDE)

> **Dành cho:** Developer mới clone dự án & AI Agent phân tích / hỗ trợ viết code.
> **Công ty:** Lutech Android Team

---

## 📌 1. TỔNG QUAN DỰ ÁN (OVERVIEW)

Bộ **Base Project** này được xây dựng nhằm chuẩn hóa cấu trúc ứng dụng Android Native cho toàn bộ các sản phẩm của công ty. Dự án đã tích hợp sẵn:
- **Kiến trúc MVVM (Model-View-ViewModel)** kết hợp **Clean Architecture** linh hoạt.
- **Tích hợp sẵn Lutech Ads & Billing SDK (v1.0.5.19)**: Tự động hóa Ads (Splash, Interstitial, Native, Banner, Rewarded) & In-App Purchase (Sub/InApp/Lifetime), kết nối Adjust & Firebase tracking.
- **Jetpack Compose + Jetpack Navigation 3**: Sẵn sàng cho việc phát triển UI hiện đại.
- **Song song hỗ trợ Android Views (XML ViewBinding)** qua custom ViewBinding Delegates tránh memory leak.
- **Bảo mật NDK C++ (JNI)**: Giấu Base URL, Secret Key, Passwords trong thư viện Native.
- **Dependency Injection**: Koin 4.x nhẹ nhàng, dễ cấu hình.
- **Tự động hóa AI Review**: Tích hợp sẵn Bitbucket Pipelines với AI Auto PR Review.

---

## 🛠 2. TECH STACK & THƯ VIỆN CHÍNH

| Thành phần | Công nghệ / Thư viện | Ghi chú / Mục đích |
| :--- | :--- | :--- |
| **Language & JDK** | Kotlin (JVM 11) | `compileSdk 37`, `minSdk 24`, `targetSdk 37` |
| **UI Toolkit** | Jetpack Compose (BOM) & Material3 | UI chính cho màn hình mới |
| **Classic UI** | Android Views + ViewBinding Delegates | Hỗ trợ tương thích ngược & XML Layouts |
| **Navigation** | `androidx.navigation3` | Jetpack Navigation 3 Type-safe (`Navigator`, `Destination`) |
| **Architecture** | MVVM + Clean Architecture | `ViewModel`, `StateFlow`, `UiState` |
| **Dependency Injection** | Koin 4.x (`koin-android`, `koin-androidx-compose`) | Khởi tạo & quản lý dependencies |
| **Local Data** | Room DB (KSP) + DataStore & SharedPreferences | Room `SampleDatabase`, `AppPreferences`, `MyDataStore` |
| **Async / Stream** | Coroutines & Flow (`StateFlow`, `Channel`) | Thread-safe state mutation với `Mutex` |
| **Network** | Retrofit + Gson + Rx/AndroidNetworking | Gọi API RESTful |
| **Image & Animation** | Coil (Compose) / Glide (Views) & Lottie | Load hình ảnh & hoạt họa JSON |
| **Monetization & Ads** | Lutech Ads & IAP SDK (`libs.ads`) | Quản lý Quảng cáo, CMP, Billing Client |
| **Analytics & Tracking**| Adjust, TikTok, Firebase Analytics & RemoteConfig | Tracking doanh thu & cấu hình từ xa |
| **Native Security** | C++ NDK + CMake JNI (`native-lib.cpp`) | Giấu URL, Secret Passwords trong file `.so` |
| **CI/CD AI Review** | Bitbucket Pipelines | Auto AI PR Review khi mở Pull Request |

---

## 📂 3. CẤU TRÚC DỰ ÁN (PROJECT STRUCTURE)

Sơ đồ tổ chức gói mã nguồn chính tại `app/src/main/java/com/lutech/base/`:

```text
com.lutech.base/
├── ads/                    # Định nghĩa ID Sản phẩm Billing & Ads Config Name (ConfigName.kt)
├── app/                    # MyApplication: Entry-point chính, init Koin, Adjust, Billing, Ads, StrictMode
├── common/                 # Cấu trúc Base dùng chung
│   ├── base/               # BaseAppActivity, BaseAppComposeActivity, BaseFragment, BaseDialog, BaseAdapter
│   ├── delegate/           # ViewBinding Delegates (Activity, Fragment), PreferenceDelegate
│   ├── enums/              # Enum hệ thống
│   └── extension/          # Extension functions (Context, Activity, Dialog)
├── component/              # Jetpack Compose UI Components tái sử dụng (AppButton, AppTopBar)
├── data/                   # Tầng dữ liệu (Data Layer)
│   ├── api/                # Retrofit Services, DataState, DataResponse models
│   ├── local/              # Room DB (SampleDatabase, SampleDao), Preferences, Repositories
│   └── remote/             # RemoteConfigManager, Secrets.kt (JNI Native C++ Bridge)
├── di/                     # Module Koin (appModule, repositoryModule, viewModelModules, apiModule)
├── interfaces/             # Click Listeners & Callbacks
├── navigation/             # Navigation 3 (Navigator, NavigatorImpl, Destination, AppNavDisplay)
├── receiver/               # Broadcast Receivers (ShareAppReceiver)
├── service/                # Push Notification Service (MyFirebaseMessagingService)
├── ui/                     # Tầng giao diện (Presentation Layer - MVVM)
│   ├── main/               # MainScreen, SampleViewModel, MainUiState, MainUiAction, MainUiEffect
│   ├── splash/             # SplashScreen, SplashActivity, SplashRoute
│   ├── welcomeback/        # WelcomeBackActivity (Màn hình mở lại app từ background)
│   ├── theme/              # Color, Type, Theme (Compose Design Tokens)
│   └── adapter/            # RecyclerView Adapters (SampleAdapter)
├── utils/                  # Utility classes (Constants, Utils)
└── widget/                 # Custom Views (RoundedImageView, MovableText, Custom Dialogs)
```

Thư mục Native C++:
```text
app/src/main/cpp/
├── CMakeLists.txt          # Cấu hình biên dịch CMake
└── native-lib.cpp          # C++ JNI chứa BaseURL, Secret Passwords
```

---

## 📏 4. QUY TẮC PHÁT TRIỂN & CONVENTIONS BẮT BUỘC

### 4.1. Quy tắc MVVM Pattern (Presentation Layer)
Mọi màn hình mới phát triển theo MVVM phải tuân thủ nghiêm ngặt các thành phần:
1. **`UiState` (Immutable Data Class)**:
   - Đại diện cho toàn bộ trạng thái hiển thị của UI.
   - Bắt buộc truyền qua `StateFlow<UiState>`.
2. **`UiAction` (Sealed Interface/Class)**:
   - Đại diện cho sự kiện/tác động từ phía người dùng (e.g., `Insert`, `Update`, `Delete`).
   - Màn hình UI chỉ gọi đúng một hàm duy nhất: `viewModel.onAction(action)`.
3. **`UiEffect` (Sealed Interface/Class - One-time events)**:
   - Đại diện cho các sự kiện bắn 1 lần (Toast, Snackbar, Navigation Event).
   - Quản lý qua `Channel<UiEffect>(Channel.BUFFERED)` và quan sát bằng `repeatOnLifecycle`.
4. **Thread-Safety Mutation**:
   - Sử dụng `Mutex` khi thực hiện biến đổi dữ liệu bất đồng bộ trong ViewModel để tránh xung đột dữ liệu.

### 4.2. Quy tắc Dependency Injection (Koin)
- Mọi ViewModel, Repository, Database, Service mới phải được đăng ký trong `com.lutech.base.di`.
- Trên Compose, inject ViewModel thông qua `koinViewModel()` (ví dụ: `val viewModel: SampleViewModel = koinViewModel()`).

### 4.3. Quy tắc Ads & Billing SDK
- **Khởi tạo duy nhất**:
  - `AdjustManager.init()` và `BillingHelper.setSubKeys().setInAppKeys()` và `AdsManager.initBilling()` CHỈ ĐƯỢC GỌI 1 LẦN tại `MyApplication.onCreate()`.
- **Không Hardcode Ad Unit ID**:
  - Tất cả Ad IDs phải đặt trong `res/xml/ads_config_defaults.xml` và điều khiển qua Firebase Remote Config.
- **Thừa kế Activity**:
  - Đối với View-based: Tất cả Activity phải kế thừa `BaseAppActivity` để hỗ trợ hiển thị Interstitial, Reload data khi kết thúc quảng cáo và xử lý dialog mất mạng.
  - Đối với Compose-based: Kế thừa `BaseAppComposeActivity`.

### 4.4. Quy tắc ViewBinding & Fragment (Views-based)
- Không lưu trực tiếp biến `binding` trong Fragment hay Activity nếu không quản lý lifecycle.
- Bắt buộc sử dụng `ActivityViewBindingDelegate` và `FragmentViewBindingDelegate` (hàm tiện ích `viewBinding()`) để tự động giải phóng bộ nhớ khi UI bị huỷ (`onDestroyView`), tránh triệt để Memory Leak.

### 4.5. Quy tắc NDK Native Security (`Secrets.kt`)
- Các chuỗi nhạy cảm (Base URL, API Keys, Passwords) **tuyệt đối không để hardcode trong file Java/Kotlin**.
- Phải khai báo trong `native-lib.cpp` và gọi thông qua `Secrets.kt`.
- **Lưu ý quan trọng**: Khi đổi Package Name của app mới, phải đổi lại tên hàm C++ tương ứng (`Java_<package_name_thay_dau_cham_bang_dau_gach_duoi>_Secrets_...`).

### 4.6. Quy tắc Git & Pull Request (PR Review System)
- Dự án có sẵn hệ thống **AI Review tự động** cấu hình qua file `bitbucket-pipelines.yml` (xem chi tiết tại `AI_PR_REVIEW_SETUP.md`).
- **Atomic PR**: Mỗi PR chỉ nên làm 1 feature/screen độc lập. Không gộp quá nhiều công việc vào 1 PR lớn.
- Không tự ý thêm API Key/Token vào mã nguồn commit.

---

## 🚀 5. HƯỚNG DẪN DÀNH CHO MEMBER MỚI (STEP-BY-STEP CLONE & SETUP)

Khi bạn clone dự án Base này về để tạo một dự án App mới cho công ty, hãy làm theo các bước sau:

### Bước 1: Đổi Package Name & Tên App (tự động – `renameProject`)
1. Xem trước (không ghi file):
   ```bash
   ./gradlew renameProject -PnewPackage=com.company.myapp -PappName="My App" -PdryRun=true
   ```
2. Chạy thật:
   ```bash
   ./gradlew renameProject -PnewPackage=com.company.myapp -PappName="My App"
   ```
   Task tự đổi: `namespace` / `applicationId`, `package` + `import` trong code, di chuyển thư mục package (`main` / `test` / `androidTest`), tên hàm JNI trong `native-lib.cpp` (tự escape `_` → `_1` theo quy tắc JNI), keep rule ProGuard, `app_name`, `rootProject.name`. Cuối cùng tự kiểm tra còn sót `com.lutech.base` không (còn sót thì báo lỗi). Package SDK `com.lutech.ads` giữ nguyên.
3. Task chỉ chạy được trên project còn package `com.lutech.base` (chạy lần 2 sẽ tự dừng). Không có Gradle thì chạy trực tiếp: `java scripts/RenameProject.java --package com.company.myapp --app-name "My App"`.
4. Sau khi đổi: xoá `build/`, `app/build/`, `app/.cxx/`, Android Studio → File → Invalidate Caches.

### Bước 2: Cập nhật C++ Native Code JNI
1. Tên hàm JNI đã được `renameProject` đổi tự động (ví dụ `Java_com_lutech_base_data_remote_Secrets_getBaseUrl` → `Java_com_company_myapp_data_remote_Secrets_getBaseUrl`).
2. Cập nhật URL / Key bí mật tương ứng trong `app/src/main/cpp/native-lib.cpp`.
3. **Bắt buộc chạy app** và mở màn có gọi `Secrets` (Base URL): sai tên hàm JNI chỉ lộ lúc chạy (`UnsatisfiedLinkError`), build vẫn xanh.

### Bước 3: Đấu nối Firebase & Remote Config
1. Thay thế file `app/google-services.json` bằng file của dự án mới từ Firebase Console.
2. Cấu hình các biến Remote Config Ads tương ứng trên Firebase.

### Bước 4: Khởi tạo Adjust & Billing Keys
1. Mở `MyApplication.kt`.
2. Điền **Adjust App Token** & **Secret Keys**:
   ```kotlin
   AdjustManager.init(this, "YOUR_ADJUST_APP_TOKEN", "YOUR_SECRET", isDebugMode = BuildConfig.DEBUG)
   ```
3. Khai báo danh sách InApp & Subscription product IDs trong `BillingHelper`.

### Bước 5: Cấu hình Ad Unit IDs
1. Mở file `app/src/main/res/xml/ads_config_defaults.xml`.
2. Cập nhật các ID Quảng cáo AdMob mặc định (Splash, Interstitial, Banner, Native, Rewarded).

---

## 🤖 6. HƯỚNG DẪN DÀNH CHO AI AGENT (AI INDEXING & CODE GEN GUIDELINES)

Nếu bạn là một **AI Agent** đang rà soát dự án này để viết code hoặc refactor:

> Đọc `AGENTS.md` (hướng dẫn ngắn cho AI Agent) và `ANDROID_STANDARD.md` (chuẩn code của team, mục A → M) ở thư mục gốc trước khi bắt đầu.

1. **Kiến trúc UI**: Luôn ưu tiên Jetpack Compose + Material3 + Navigation 3 ngoại trừ trường hợp người dùng yêu cầu XML Views.
2. **Luồng dữ liệu**: Khi viết màn hình mới, hãy luôn tạo file theo bộ thành phần MVVM:
   - `[Feature]Screen.kt` (Stateless Composable)
   - `[Feature]ViewModel.kt`
   - `[Feature]UiState.kt`
   - `[Feature]UiAction.kt`
   - `[Feature]UiEffect.kt` (nếu có side-effects)
3. **Koin DI**: Khi thêm ViewModel/Repository mới, phải cập nhật file `com.lutech.base.di.MainModule.kt`.
4. **Tham chiếu code mẫu**:
   - MVVM & Navigation 3 Sample: Xem `com.lutech.base.ui.main` & `AppNavDisplay.kt`.
   - Room DB Sample: Xem `com.lutech.base.data.local.database.SampleDatabase`.
   - DataStore Sample: Xem `com.lutech.base.data.local.prefs.MyDataStore`.
   - ViewBinding Sample: Xem `com.lutech.base.ui.main.MainActivity` & `BaseAppActivity`.

---
*Tài liệu được biên soạn và duy trì bởi **Lutech Android Team**. Vui lòng cập nhật tài liệu này khi có thay đổi quan trọng về kiến trúc Base.*
