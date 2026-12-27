# TheMeal — تطبيق KMP + Compose Multiplatform للتعلم العملي 🍽️

تطبيق بسيط واحترافي مبني بـ **Kotlin Multiplatform (KMP)** و **Compose Multiplatform** بيعرض وصفات أكل من الإنترنت باستخدام [TheMealDB API](https://www.themealdb.com/api.php) (بدون API Key).

---

## التقنيات المستخدمة (Tech Stack)

| الطبقة | التقنية | السبب |
|---|---|---|
| **UI** | Compose Multiplatform (Material 3) | واجهة واحدة مشتركة بين Android و iOS |
| **Resources** | Compose Multiplatform Resources | أيقونات vector خفيفة ومشتركة بدون تضخم الحجم |
| **Networking** | Ktor Client (`OkHttp` / `Darwin`) | Networking متعدد المنصات باستخدام `expect`/`actual` |
| **Serialization** | Kotlinx Serialization | تحويل JSON إلى DTOs بأمان كامل |
| **State & Async** | Coroutines + `StateFlow` + ViewModel (UDF/MVI) | حالة واحدة واضحة (`HomeUiState`) + `debounce` للبحث + `Channel` للأحداث |
| **DI** | Koin 4 | حقن اعتماديات خفيف وسهل الفهم في KMP |
| **Navigation** | Navigation Compose (Type-safe routes) | تنقل بين الشاشات بـ `@Serializable` objects/classes |
| **Images** | Coil 3 (`coil-network-ktor3`) | تحميل الصور مع crossfade باستخدام Ktor |
| **Testing** | `kotlin.test` + `kotlinx-coroutines-test` + `ktor-client-mock` | اختبار الـ mappers والـ API والـ ViewModel بدون إنترنت |

---

## هيكل المشروع (Clean Architecture مبسطة)

```text
TheMeal/
├── androidApp/                 # نقطة تشغيل Android فقط (AGP 9 com.android.application)
├── iosApp/                     # مشروع Xcode بسيط بـ SwiftUI بيشغّل ComposeApp
└── composeApp/
    └── src/
        ├── commonMain/
        │   ├── composeResources/drawable/   # أيقونات vector مشتركة
        │   └── kotlin/com/themeal/
        │       ├── App.kt                   # نقطة البداية المشتركة (Coil + Koin + Theme + NavHost)
        │       ├── core/                    # AppResult, HttpClientFactory, Platform (expect/actual)
        │       ├── domain/                  # Models + Repository interface (بدون أي مكتبات خارجية)
        │       ├── data/                    # TheMealApi, DTOs, Mappers, MealRepositoryImpl
        │       ├── di/                      # Koin modules
        │       └── presentation/            # Theme, Navigation, Components, Home, Detail
        ├── androidMain/                     # OkHttp engine + Platform.android.kt
        ├── iosMain/                         # Darwin engine + Platform.ios.kt + MainViewController.kt
        └── commonTest/                      # MealMappersTest, TheMealApiTest, HomeViewModelTest
```

---

## التشغيل

### Android
افتح المجلد في **Android Studio** واضغط Run على `androidApp`، أو من الـ terminal:
```bash
./gradlew :androidApp:assembleDebug
```

### Unit Tests
```bash
./gradlew :composeApp:testAndroidHostTest
```

### iOS
افتح `iosApp/iosApp.xcodeproj` في **Xcode** واضغط Run على الـ Simulator (الـ build phase بيشغّل `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode` أوتوماتيك).

---

## المرحلة التانية المقترحة للتعلم 🚀
1. إضافة **Room KMP** لحفظ الوصفات المفضلة (**Favorites**) والعمل **Offline-first**.
2. إضافة فلتر حسب البلد (**Area/Cuisine**) باستخدام `filter.php?a=...`.
3. إضافة **DetailViewModelTest** وتغطية حالات الخطأ والـ Retry.
