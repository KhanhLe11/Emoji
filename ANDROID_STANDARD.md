# Android Standard – Lutech Base Project

> **Nguồn gốc & đồng bộ:** Tài liệu này là bản tóm tắt chuẩn code của team, rút từ bộ rule review
> `ai-review-rules/.ai/*.md` (AI PR Review) và `BASE_PROJECT_GUIDE.md`. Khi sửa một rule, **sửa cả hai
> nơi** để AI Review (pipeline) và skill `android-wf` (self-review trước PR, đọc bản sao
> `lutech-rules/` của `.ai/`) không lệch nhau. Khi hai nơi lệch nhau, `ai-review-rules/.ai/` là chuẩn.
>
> **Cách dùng:** Mỗi mục gồm **Rules** (bắt buộc làm đúng) và **PR smells** (dấu hiệu sai cần sửa trước
> khi mở PR). Khi self-review, đánh dấu ✅/❌ từng mục A → M trong PR Checklist.
>
> **Mức độ lỗi:** BLOCKER / MAJOR / MINOR / SUGGESTION (quy đổi: Critical/P0 → BLOCKER,
> Important/P1 → MAJOR, Minor/P2 → MINOR).

---

## A. Module Structure

**Rules**
- Một module `app`, package gốc `com.lutech.base` (đổi theo từng sản phẩm).
- Màn hình chia theo feature trong `ui/<feature>/`: `<Feature>Screen`, `<Feature>ViewModel`, `<Feature>UiState`, `<Feature>UiAction`, `<Feature>UiEffect` (nếu có side-effect).
- Composable riêng của 1 feature đặt trong `ui/<feature>/component/`. `component/` (top-level) chỉ dành cho composable dùng chung nhiều feature (`AppButton`, `AppTopBar`…).
- Tầng dữ liệu: `data/api/` (Retrofit service, model), `data/local/` (Room `database/`, `dao/`, `model/`, `mapper/`, `prefs/`, `repository/`), `data/remote/` (`RemoteConfigManager`, `Secrets.kt`).
- `domain/usecase/` là **tùy chọn**, chỉ tạo khi có business logic thật.
- Koin module trong `di/`; Navigation 3 trong `navigation/`.

**PR smells**
- Composable riêng của 1 feature đặt ở `component/` top-level (hoặc ngược lại).
- Tạo package `feature/` hoặc module mới không theo cấu trúc trên.

## B. MVVM & State

**Rules**
- `UiState` là `data class` immutable (toàn bộ `val`), expose qua `StateFlow<UiState>`; **một UiState cho một màn hình**.
- Dữ liệu bất đồng bộ trong UiState bọc bằng sealed `Result<T>` (`Loading` / `Success` / `Error`).
- Một cờ Boolean đơn lẻ chỉ để hiển thị tiến trình (`isRefreshing`, `isSaving`) là hợp lệ.
- `UiAction` là `sealed interface`; UI chỉ gọi `viewModel.onAction(action)`.
- One-shot event (Navigation, Toast, Snackbar) qua `UiEffect`: `Channel(Channel.BUFFERED)` + `receiveAsFlow()` (base dùng) hoặc `SharedFlow` — cả hai đều hợp lệ.
- Cập nhật state bằng `MutableStateFlow.update {}` (atomic). Chuỗi "đọc → suspend/I/O → ghi" trên state dùng chung phải có `Mutex`.
- ViewModel không giữ `Context`, `View`, `Activity`, `Fragment` (trừ `ApplicationContext` inject qua DI).

**PR smells**
- Nhiều `MutableStateFlow` song song cho một màn hình.
- Nhiều Boolean cho các trạng thái loại trừ nhau (`isLoading` + `isError` + `isEmpty`) thay vì `Result<T>`.
- UiState có field `var`.

## C. Data Layer (Repository & UseCase)

**Rules**
- Repository là lớp duy nhất quyết định nguồn dữ liệu (local/remote), khuyến khích trả về `Result<T>`.
- **Interface Repository là tùy chọn.** Nên có khi: nhiều hàm/xử lý phức tạp hoặc dùng chung nhiều feature; nhiều implementation/nguồn dữ liệu; cần fake (test, `@Preview`, demo); có contract callback/listener. Repository đơn giản viết thẳng `class XxxRepository`. Thiếu interface tối đa là SUGGESTION, chỉ khi diff có bằng chứng (ví dụ fake được copy từ class).
- ViewModel inject `UseCase` (khi có business logic) hoặc `Repository` (màn passthrough) — interface nếu có, không thì class cụ thể.
- UseCase: đặt ở `domain/usecase/`, tên `{Verb}{Concept}UseCase`, pure Kotlin (không import `android.*`), Koin `factory { }`.
- I/O trong Repository chạy trên `Dispatchers.IO` (`withContext` / `flowOn`); gộp nhiều flow bằng `combine` / `zip` / `flatMapLatest`.
- Room: thay đổi field phải viết Migration; lọc dữ liệu bằng SQL `WHERE` trong DAO, không `.filter {}` trên bộ nhớ.
- UI không dùng thẳng model Network (DTO) hoặc Entity: chuyển đổi qua Mapper (`data/local/mapper/`).
- Hợp đồng dữ liệu: đổi tên/xóa event, param analytics hoặc đổi tên/kiểu key Remote Config phải được duyệt và ghi trong PR (bản đã phát hành vẫn dùng tên cũ). Đổi key/định dạng dữ liệu đã lưu (DataStore, SharedPreferences, Room) phải giữ đọc được dữ liệu cũ hoặc có migration; lần phát hành đầu (chưa có dữ liệu cũ) không cần migration.

**PR smells**
- ViewModel inject trực tiếp `ApiService` / Retrofit service / `Dao`.
- Đã có interface nhưng ViewModel inject `...RepositoryImpl`.
- UseCase chỉ một dòng gọi thẳng `repository.x(...)`; UseCase đặt trong `ui/` hoặc import `android.*`.
- Lấy toàn bộ bảng rồi `.filter {}` trên bộ nhớ.
- Đổi tên event analytics / key Remote Config / key dữ liệu đã lưu mà PR không ghi đã duyệt hoặc không có migration.

## D. Navigation (Navigation 3)

**Rules**
- `Destination` là sealed `NavKey`; `Navigator` (`push` / `replace` / `replaceAll` / `pop`) do UI (`AppNavDisplay` / Route) sở hữu.
- ViewModel chỉ gửi `UiEffect.Navigate(destination)`, hoặc Route nhận callback (`onNavigateNext = { navigator.replace(Destination.Home) }`).
- Screen tracking chỉ áp dụng cho màn Compose điều hướng bằng Navigation 3. Activity, màn View-based (XML) hoặc repo nhiều Activity: Firebase tự track màn hình, không kiểm `screen_view` / `screenName`.
- Mỗi `Destination` khai báo `screenName` = tên composable của màn (vd. `LanguageScreen`); `screen_view` được log tự động bởi `TrackScreenViews` (`navigation/ScreenTracking.kt`) trong `AppNavDisplay`.
- Dialog, bottom sheet, tab, pager Compose không nằm trong back stack: tự log `screen_view` trong `LaunchedEffect`, tên theo cùng quy ước (`<Tên>Screen` / `<Tên>Dialog`).

**PR smells**
- ViewModel giữ/inject `Navigator` / `NavController`, gọi `navigator.push(...)`, `navController.navigate(...)`, `startActivity(...)`.
- Màn có `Destination` tự gọi track màn hình (log trùng với `TrackScreenViews`); `screenName` lấy từ class name (R8 đổi tên ở bản release) hoặc trùng với màn khác (MAJOR).
- Dialog / bottom sheet / tab / pager Compose mới không log `screen_view` (MINOR).

## E. Dependency Injection (Koin)

**Rules**
- ViewModel, Repository, UseCase, Database, Service khởi tạo qua Koin và đăng ký trong `di/`.
- Inject ViewModel: `by viewModel()` (Activity/Fragment), `koinViewModel()` (Compose; có tham số: `koinViewModel { parametersOf(id) }`).
- Không dùng Dagger/Hilt (`@Inject`, `@HiltViewModel`).

**PR smells**
- Khởi tạo thủ công `SampleRepository(...)` / `MyViewModel()` / `ViewModelProvider` bỏ qua Koin.

## F. Threading & Coroutines

**Rules**
- Main thread chỉ cho UI; File, Room, SharedPreferences, Network, Bitmap chạy trên IO.
- Dùng `viewModelScope`; coroutine trong ViewModel có `try-catch` (rethrow `CancellationException`) hoặc `CoroutineExceptionHandler`.
- Flow collect trong ViewModel (`stateIn`, `shareIn`, `launchIn`, `collect`) có `.catch { }` và emit `Result.Error`. Thiếu `.catch`: MAJOR khi nguồn có thể lỗi lúc dùng bình thường (API/network, file, parse JSON, Remote Config, `mapLatest`/`flatMapLatest` sang request); MINOR khi chỉ observe Room/DataStore hoặc không thấy nguồn trong diff; không cảnh báo khi Repository đã trả `Flow<Result<T>>` có `.catch`. Flow một nguồn: `.catch` sau `map`, trước `stateIn`; pipeline `flatMapLatest`/`mapLatest`: `.catch` bên trong lambda để lỗi không làm dừng Flow ngoài.
- Callback bất đồng bộ gọi tới ViewModel/UI kiểm tra `isFinishing` / `isDestroyed` (Activity) hoặc `isAdded` (Fragment).
- List bị thêm/xóa từ nhiều thread phải đồng bộ (ví dụ `CopyOnWriteArrayList`).
- Bitmap: không truyền qua Intent (lưu file tạm, truyền URI/path); không cache Bitmap nặng hoặc giữ tham chiếu static; Bitmap lớn phải resize/`recycle()`.
- Collect Flow ở View bằng `repeatOnLifecycle` / `flowWithLifecycle`; Compose dùng `collectAsStateWithLifecycle()`.
- Foreground Service: gọi `startForeground()` ngay sau `startForegroundService()`, bọc `try-catch`.

**PR smells**
- `GlobalScope`, `runBlocking` trong ViewModel/Composable.
- `commit()` / `apply()` SharedPreferences liên tục trên Main thread.
- Fetch dữ liệu thủ công trong `onResume()` thay vì observe `Flow`.
- `stateIn` / `shareIn` không có `.catch` trên Flow gọi network.
- `intent.putExtra(..., bitmap)` (gây `TransactionTooLargeException`).

## G. Jetpack Compose

**Rules**
- Screen stateless: nhận `uiState` (hoặc field cần dùng) + lambda; Route collect state và truyền xuống.
- Composable con chỉ nhận đúng field và lambda nó dùng — không truyền ViewModel hay cả UiState xuống dưới Route.
- Side effect dùng `LaunchedEffect` / `DisposableEffect`; key của effect phủ mọi giá trị effect dùng; effect sống lâu gọi callback qua `rememberUpdatedState`.
- Tài nguyên đăng ký trong composable (listener, observer, player, sensor) giải phóng trong `onDispose`.
- Performance (chỉ áp dụng khi gặp đúng trigger): tính toán nặng trên collection đưa vào ViewModel hoặc `remember(<đủ input>)`; lazy list có thêm/xóa dùng `key = { it.id }`; list nhiều loại item khai báo `contentType`; giá trị animation cho alpha/scale/màu đọc trong `graphicsLayer { }` / `drawBehind { }`; `derivedStateOf` chỉ khi input đổi nhanh hơn UI cần.
- Lambda inline là hợp lệ (strong skipping, Kotlin ≥ 2.0.20).
- Ảnh lớn/remote load bằng Coil (`AsyncImage`).
- Dùng lại `component/` (`AppButton`, `AppTopBar`…); màu từ `MaterialTheme.colorScheme.*`; chữ từ `stringResource()`; `@Preview` bọc trong `BaseProjectTheme`.
- Ảnh có ý nghĩa phải có `contentDescription`; ảnh trang trí dùng `contentDescription = null` có chủ đích.

**PR smells**
- **Backwards write** (ghi state ngay sau khi đọc trong cùng composition) → recompose vô hạn (BLOCKER).
- `collectAsState()` cho Flow của ViewModel; inject Repository/UseCase vào composable.
- Gọi hàm có side effect (tracking, API, load ads) trực tiếp trong thân composable.
- Copy Material3 thô thay vì dùng `component/`; `Color(0xFF…)`; `Text("…")`.
- `DisposableEffect` với `onDispose { }` rỗng sau khi đăng ký listener.

## H. Views / XML (ViewBinding)

**Rules**
- Activity View-based kế thừa `BaseAppActivity`; Compose kế thừa `BaseAppComposeActivity`.
- Dùng delegate `viewBinding()` (`ActivityViewBindingDelegate` / `FragmentViewBindingDelegate`); không tự giữ `binding` mà không quản lý lifecycle.
- Layout phẳng bằng `ConstraintLayout` (không lồng quá sâu); `tools:context` cho layout Activity/Fragment; `tools:listitem` cho `RecyclerView`.
- `RecyclerView` dùng `ListAdapter` + `DiffUtil` + `submitList()`.
- Gợi ý thêm layout landscape cho Activity/Fragment chính khi layout gốc nằm trong PR (SUGGESTION).

**PR smells**
- Chuỗi hiển thị hardcode trong XML; mã màu Hex đã có trong `colors.xml` mà vẫn hardcode.
- `notifyDataSetChanged()` bừa bãi.
- Fragment sửa `onDestroyView` nhưng quên gỡ listener (`OnPageChangeCallback`, `OnScrollListener`).

## I. Ads & Remote Config (Lutech Ads SDK)

**Rules**
- Khởi tạo **1 lần** tại `MyApplication.onCreate()`: `AdjustManager.init()`, `BillingHelper.setSubKeys().setInAppKeys()`, `AdsManager.initBilling()`.
- `AdsManager.loadDataAndShowAds(...)` chỉ gọi ở Splash (và `BaseAppActivity.onAppKilled()` → `loadAndShowAds()` khi khôi phục app).
- Show Interstitial/Reward qua 1 trong 3 luồng: `BaseAppActivity` → `showAds(...)`; Compose: `BaseAppComposeActivity` + bọc `AdsProvider` + `activity.showInterstitialAds(...)` / `showReward(...)`; hoặc `InterstitialAdsManager` / `RewardAdsManager.showAds(...)`.
- Màn Compose tại `MainActivity` bắt buộc bọc `AdsProvider`.
- Ad Unit ID đặt trong `res/xml/ads_config_defaults.xml`, điều khiển qua Firebase Remote Config.
- SDK đã tự skip/ẩn ads khi user Premium (Interstitial, App Open, Banner, Native `TemplateView`, PiP, Reward) — không cần tự kiểm.

**PR smells**
- Gọi thẳng Google Mobile Ads API (`InterstitialAd.load`, `RewardedAd.show`…) thay vì qua SDK.
- Bọc `if (!isUpgraded)` trước lời gọi show/load ads của SDK chỉ để chặn ads (MINOR). Ngoại lệ: Reward cần xử lý dialog riêng, UI không do SDK quản lý (nút Remove Ads, badge VIP), mở khóa tính năng Premium.
- Hardcode Ad Unit ID; gọi `showAds` ngoài Main thread.

## J. Billing (IAP)

**Rules**
- `BillingHelper` là singleton duy nhất quản lý `BillingClient`; observe `BillingHelper.isPremium` (StateFlow) để UI tự cập nhật.
- Product ID lấy từ cấu hình tập trung (`ads/` / `Constants`), không hardcode rải rác.
- Lắng nghe `billingEvent` để báo lỗi cụ thể (`USER_CANCELED`, `ITEM_ALREADY_OWNED`…).
- Gọi `BillingHelper.clearListener()` khi Activity destroy (Activity kế thừa `BaseActivity` của module ads đã được clear sẵn).

**PR smells**
- Cache `isUpgraded()` vào biến local lâu dài.
- Hiển thị nút "Mua" khi `isPremium == true`.
- Can thiệp thủ công `PurchasesUpdatedListener` (SDK đã quản lý acknowledge).

## K. Security & Release Safety

**Rules**
- Base URL, secret, password đặt trong `native-lib.cpp`, truy cập qua `Secrets.kt` — không hardcode trong Kotlin/Java/XML.
- Link Privacy/Terms và link chứa `lutech` fetch từ Firebase Remote Config (link trong `.c` / `.cpp` được phép).
- Tách `app_id` debug/release; không dùng App ID thật khi phát triển.
- Class Secrets / JNI bridge / class truy cập qua reflection giữ bằng `@Keep` hoặc keep rule.
- Model parse bằng **Gson** (API / Remote Config): **mọi field** có `@SerializedName("json_key")` (ưu tiên) **hoặc** class có `@Keep` / keep rule; field nullable hoặc có giá trị mặc định. Moshi codegen không cần `@Keep`.
- Release build bật `isMinifyEnabled = true`.
- `FileProvider` giữ `exported="false"` và có `grantUriPermissions="true"`; path mới trong file paths phải có lý do, không dùng `root-path` / path rộng hơn mức cần.
- Ngoại lệ: biến/hàm gọi từ class `Secrets` mặc định an toàn; `applovinToken` được truyền trực tiếp dạng String; `finishAffinity()` / `confirmDialog` trong `onCustomBackPressed` của `HomeActivity` / `MainActivity` là hợp lệ.

**PR smells**
- Model Gson thiếu `@SerializedName` và không có `@Keep` (MAJOR — bản release parse ra `null`/mặc định).
- Field của model Gson (API / Remote Config) khai báo non-null không có giá trị mặc định (MINOR).
- Đọc JSON nghiệp vụ từ `res/raw` (trừ Lottie và `ads_config.json`).

## L. Code Style & Resources

**Rules**
- Kotlin: `PascalCase` class, `camelCase` hàm/biến, `UPPER_SNAKE_CASE` hằng số; 4 spaces; KDoc cho public API / logic phức tạp.
- Ưu tiên `?.let` / `?:` / `checkNotNull` thay `!!`; `by lazy` thay `lateinit` bừa bãi; String template thay `+`.
- Không magic number (dùng `const val` / Enum); `if-else` không lồng quá 3 cấp (guard clause).
- Hạn chế `enum class` (cảnh báo, không cấm); có thể thay bằng `@IntDef` hoặc hằng số.
- Log qua `Timber` / `AppLog`, không `Log.d/e` trực tiếp.
- Ảnh: ưu tiên vector; ảnh raster bắt buộc WebP (kể cả launcher/9-patch).
- Chuỗi hiển thị trong `strings.xml`; xóa resource, import, code không dùng trước khi commit.

**PR smells**
- Ảnh PNG/JPG mới (BLOCKER), `!!` bừa bãi, unused import, `Log.d` trực tiếp.

## M. Git, PR & Verification

**Rules**
- Branch: `feature/…`, `fix/…`, `hotfix/…`, `refactor/…`.
- Commit / PR title: `type: Mô tả` (`feat`, `fix`, `refactor`, `docs`, `build`, `test`, `chore`, `perf`); không có ticket prefix trừ khi sản phẩm tự quy định.
- Atomic PR: mỗi PR một feature/màn hình/task; tạo PR ngay khi xong một đơn vị công việc.
- Dependency: thêm/nâng version trong `build.gradle(.kts)` / `libs.versions.toml` phải ghi trong PR đã kiểm tra giải pháp sẵn có, đã được duyệt, đã kiểm tra thư viện kéo theo (ngoại lệ: bump do SDK Lutech yêu cầu và đã ghi lý do). Không xóa dependency chỉ vì "không thấy import".
- Verification: `./gradlew :app:assembleDebug` + chạy trên emulator/thiết bị (happy path + các trường hợp liên quan: offline/error, xoay màn hình/process death, font lớn, dark mode…) có bằng chứng. Team không viết unit test cho từng thay đổi.
- Static analysis: chạy `./gradlew :app:detekt` **chỉ khi project đã cấu hình detekt** (có plugin hoặc `config/detekt/detekt.yml`). Base project hiện **chưa** có detekt (chưa có bản ổn định hỗ trợ Kotlin 2.4) — ghi "detekt: chưa cấu hình", không phải lỗi; không tự thêm detekt trong PR tính năng.
- Tạo app mới từ base: đổi package/tên app bằng `./gradlew renameProject -PnewPackage=… -PappName="…"` (xem `BASE_PROJECT_GUIDE.md` → Bước 1), không đổi tay.
- Mức chặn PR: lỗi BLOCKER/MAJOR chặn PR; lỗi MINOR/SUGGESTION được liệt kê để sửa nhưng không chặn.
- Kết luận review: chấm Kiến trúc / Hiệu năng / Clean Code theo thang 10 và ghi `Result: REQUEST_CHANGES` khi còn ít nhất 1 lỗi BLOCKER/MAJOR, ngược lại `Result: APPROVED`.
- AI PR Review tự chạy qua `bitbucket-pipelines.yml` (xem `AI_PR_REVIEW_SETUP.md`).

**PR smells**
- Commit message chung chung (`update`, `fix`); PR gộp nhiều feature.
- "Đã test trên máy" mà không nêu đã kiểm những trường hợp nào.
- Tự thêm API key / token vào code commit.
- Thêm dependency mới mà PR không nêu lý do và người duyệt.
