cd C:\Users\Asus\AndroidStudioProjects\UCP2
git init
git branch -m main

# 1. Init
git add .gitignore gradle/ gradlew gradlew.bat settings.gradle.kts
git commit -m "inisialisasi proyek Android Studio awal"

# 2. Config & Dependencies
git add build.gradle.kts app/build.gradle.kts gradle.properties gradle/libs.versions.toml
git commit -m "konfigurasi build.gradle dan dependensi Jetpack Compose"

# 3. Theme
git add app/src/main/java/com/example/ucp2/ui/theme/
git commit -m "konfigurasi warna, tipografi, dan tema Material 3"

# 4. Auth Models
git add app/src/main/java/com/example/ucp2/model/AuthModels.kt
git commit -m "pembuatan model data AuthRequest dan AuthResponse"

# 5. Katalog Models
git add app/src/main/java/com/example/ucp2/model/KatalogModels.kt
git commit -m "pembuatan model data Katalog dan operasi CRUD"

# 6. TokenManager
git add app/src/main/java/com/example/ucp2/data/local/TokenManager.kt
git commit -m "setup TokenManager untuk penyimpanan sesi JWT lokal"

# 7. Interceptor
git add app/src/main/java/com/example/ucp2/data/remote/AuthInterceptor.kt
git commit -m "implementasi AuthInterceptor untuk injeksi Bearer Token"

# 8. Retrofit
git add app/src/main/java/com/example/ucp2/data/remote/RetrofitClient.kt app/src/main/java/com/example/ucp2/data/remote/ApiService.kt
git commit -m "konfigurasi RetrofitClient dan endpoint ApiService"

# 9. Auth Repo
git add app/src/main/java/com/example/ucp2/data/repository/AuthRepository.kt
git commit -m "pembuatan AuthRepository untuk autentikasi API"

# 10. Katalog Repo
git add app/src/main/java/com/example/ucp2/data/repository/KatalogRepository.kt
git commit -m "pembuatan KatalogRepository untuk manajemen data hewan"

# 11. UiState
git add app/src/main/java/com/example/ucp2/viewmodel/UiState.kt
git commit -m "pembuatan class UiState untuk handle loading dan error UI"

# 12. Auth ViewModel
git add app/src/main/java/com/example/ucp2/viewmodel/AuthViewModel.kt
git commit -m "implementasi AuthViewModel untuk logika state login dan register"

# 13. Katalog ViewModel
git add app/src/main/java/com/example/ucp2/viewmodel/KatalogViewModel.kt
git commit -m "implementasi KatalogViewModel untuk state management hewan"

# 14. Components
git add app/src/main/java/com/example/ucp2/ui/components/
git commit -m "pembuatan komponen UI reusable (TopAppBar, LoadingView, ErrorView)"

# 15. Login & Register UI
git add app/src/main/java/com/example/ucp2/ui/screens/LoginScreen.kt app/src/main/java/com/example/ucp2/ui/screens/RegisterScreen.kt
git commit -m "pembuatan antarmuka LoginScreen dan RegisterScreen"

# 16. Home UI
git add app/src/main/java/com/example/ucp2/ui/screens/HomeScreen.kt
git commit -m "pembuatan antarmuka HomeScreen untuk menampilkan daftar hewan"

# 17. Detail & Form UI
git add app/src/main/java/com/example/ucp2/ui/screens/FormKatalogScreen.kt app/src/main/java/com/example/ucp2/ui/screens/DetailKatalogScreen.kt
git commit -m "pembuatan UI FormKatalogScreen dan DetailKatalogScreen"

# 18. Navigation
git add app/src/main/java/com/example/ucp2/ui/navigation/
git commit -m "setup Navigation Graph untuk routing antar halaman"

# 19. MainActivity
git add app/src/main/java/com/example/ucp2/MainActivity.kt
git commit -m "integrasi Navigation Compose di MainActivity"

# 20. Manifest & Resources
git add app/src/main/AndroidManifest.xml app/src/main/res/
git commit -m "update AndroidManifest dan resource icon aplikasi"

# 21. Final
git add .
git commit -m "finalisasi aplikasi, penyesuaian endpoint backend, dan perbaikan UI"

git remote add origin https://github.com/BimaEkaSetiawan/UCP2PAM_0089.git
