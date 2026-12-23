# Dựng khung dự án EmojiBattery – Implementation Plan

> **For agentic workers:** Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Biến template XML thành khung Compose theo spec, build được debug + release và chạy được trên emulator.

**Architecture:** Một module `app`, MVVM + Koin. Ba Activity (`SplashActivity`, `MainActivity`, `WelcomeBackActivity`); tính năng sau này là `Destination` của Navigation 3 trong `MainActivity`.

**Tech Stack:** Kotlin, Compose/Material3, Navigation 3, Koin, Room, DataStore, Retrofit, Coil, Lottie, NDK.

**Spec:** `docs/superpowers/specs/2026-12-22-project-structure-platform-spec.md`

## Global Constraints

- Package `com.at1consult.emojibattery`; giữ AGP 9.3.3, Gradle 9.5.0, compileSdk 37.1, targetSdk 37, minSdk 24, JVM 11.
- Phiên bản thư viện theo mục 5 của spec; xung đột thì hạ thư viện gây lỗi và báo lại.
- Không Firebase, không Lutech Ads SDK, không XML layout.
- Project chưa phải git repo và chưa được yêu cầu tạo: không có bước commit.
- `LT_Dependency_Approval — New dependency approved`: danh sách ở mục 5 đã duyệt 2026-12-22. `lifecycle-process` 2.11.1 thêm sau đó, cùng nhóm Lifecycle đã duyệt; hiện `AppForegroundTracker` dùng.
- `LT_Screen_States — Loading, empty and error states`: Main có đủ ba trạng thái, lỗi có nút thử lại.
- `Theme_Support — Light and dark theme`: theo chế độ hệ thống.
- `State_Preservation / Config_Changes`: back stack và chữ trong dialog giữ qua xoay và process death.
- `Touch_Target_Size — 48dp touch targets`: mọi nút ≥ 48dp.
- `UI_Secondary_Elements`: nội dung và nút rộng tối đa 600dp.
- `Network_Security_Configuration / Network_Security_Traffic`: cấm cleartext.
- QA test tags: theo `qa-test-tags/README.md`; 100% mode: `scan_testtags.py --new-app`.
  Splash → `screen_splash`; Main → `screen_home`, `loading`, `list_main`, `feat_main_add_btn`, `feat_main_retry_btn`, `feat_main_item_<id>`, `feat_main_edit_btn_<id>`, `feat_main_delete_btn_<id>`, `feat_main_name_dialog`, `feat_main_name_input`, `feat_main_save_btn`, `feat_main_cancel_btn`; Welcome back → `feat_welcomeback_root`, `feat_welcomeback_continue_btn`.

---

### Task 1: Nền tảng (Gradle, tài nguyên, theme, base)

**Files:** Modify `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `res/values/*`, `res/values-night/themes.xml`. Create `common/Result.kt`, `common/base/BaseAppComposeActivity.kt`, `component/*`, `ui/theme/*`, `utils/*`, `ads/ConfigName.kt`, `res/xml/network_security_config.xml`. Delete `res/layout/activity_main.xml`, `MainActivity.kt` ở package gốc.

**Interfaces – Produces:** `sealed interface Result<out T> { Loading; Success(data); Error(throwable) }`; `BaseAppComposeActivity` với `@Composable abstract fun ScreenContent()`; `BaseProjectTheme`, `AppButton`, `AppTopBar`, `AppLogo`, `CollectEffect`; `TestTags`.

- [x] Khai báo thư viện, plugin, R8, Compose, NDK/CMake.
- [x] Theme XML nền tảng sáng/tối, chuỗi, icon vector.
- [x] Các file Kotlin ở mục Files.

### Task 2: Data

**Files:** Create `cpp/CMakeLists.txt`, `cpp/native-lib.cpp`, `data/**` theo cây thư mục của spec, `di/MainModule.kt`.

**Interfaces – Produces:** `Secrets.getBaseUrl(): String`; `MyDataStore.isOnboardingCompleted: Flow<Boolean>`, `suspend setOnboardingCompleted(Boolean)`; `SampleRepository.observeSamples(): Flow<Result<List<Sample>>>`, `suspend insert(name)`, `suspend update(id, name)`, `suspend delete(id)`.

- [x] JNI: `Java_com_at1consult_emojibattery_data_remote_Secrets_getBaseUrl` trả `https://example.com/`.
- [x] Room, DataStore, Retrofit (timeout 30 giây), repository chạy trên `Dispatchers.IO`.
- [x] Đăng ký Koin.
- [x] Quyền `INTERNET`. **Need:** gọi API. **Permission-free way:** không có, Retrofit bắt buộc cần. **If kept:** quyền thường, không cần hỏi người dùng.

### Task 3: Giao diện

**Files:** Create `app/MyApplication.kt`, `navigation/**`, `ui/splash/**`, `ui/main/**`, `ui/welcomeback/**`. Modify `AndroidManifest.xml`.

**Interfaces – Consumes:** mọi thứ từ Task 1 và 2.

- [x] Navigation 3: `Destination.Main`, `Navigator`, `AppNavDisplay`, `TrackScreenViews`.
- [x] Splash → `MainActivity`, tự đóng.
- [x] Main: thêm/sửa/xoá, ba trạng thái, Snackbar, dialog nhập tên.
- [x] Welcome back: dựng `WelcomeBackActivity` và `WelcomeBackScreen`; bấm Tiếp tục hoặc Back thì đóng.
- [ ] Logic mở Welcome back: làm sau (bản đầu đã gỡ).
- [x] `./gradlew :app:assembleDebug :app:assembleRelease` → `BUILD SUCCESSFUL`.
- [ ] Kiểm trên thiết bị theo mục 10 của spec (người dùng tự thực hiện).
