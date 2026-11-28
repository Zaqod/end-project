# Frontend — Native Android App (Kotlin + Jetpack Compose)

Нативный Android-клиент (`.apk`) для мода TikTok в эстетике **Liquid Glass**.

## 🛠 Стек технологий
- **Язык:** Kotlin 2.0+
- **UI:** Jetpack Compose + Material 3 + кастомный Glassmorphism / Blur (`RenderEffect` на Android 12+ и мягкие градиентные блики)
- **Сборка:** Gradle (Kotlin DSL), `minSdk = 26`, `targetSdk = 35`
- **Видеоплеер:** AndroidX Media3 (`ExoPlayer`) в вертикальном `VerticalPager`
- **Сеть:** Retrofit 2 + OkHttp + Gson (строго по API Контракту в [GEMINI.md](file:///c:/end-project/GEMINI.md))

## 📱 Реализованные экраны и фишки
1. **Лента (FeedScreen):**
   - Вертикальный свайп-плеер на `Media3 ExoPlayer`.
   - Выбор скорости (`0.5x` – `3.0x`), перемотка по таймлайну, **Auto-Scroll**, режим **«Чистый экран»**.
   - Двойной тап для лайка с анимацией сердца.
2. **Облачный «Огонёк» (StreaksScreen):**
   - Список серий с друзьями, живые таймеры обратного отсчёта до сгорания.
   - Тумблер 24/7 автопродления и кнопка мгновенного пинга («Огонёк сейчас»).
3. **Подмена региона (RegionScreen):**
   - Выбор страны (US, KZ, DE, JP, GB, TR), подмена SIM-кодов (MCC/MNC), оператора и часового пояса.
4. **Настройки мода и «Призрак» (ModSettingsScreen):**
   - **Ghost Mode:** скрытие статуса «Прочитано», анонимный просмотр профилей и Stories.
   - **Фильтры контента:** блокировка рекламы и LIVE-эфиров.
   - **Подключение к бэкенду:** настраиваемый адрес сервера (по умолчанию `http://10.0.2.2:8000/api/v1/` для эмулятора, можно указать локальный Wi-Fi IP `http://192.168.x.x:8000/api/v1/` для реального телефона).
5. **Скачивание без водяных знаков (DownloadBottomSheet):**
   - Парсинг видео через `/api/v1/download/parse` и сохранение MP4 (No Watermark), MP3 (320 kbps) или фото-карусели.

## 🚀 Сборка APK
1. Откройте папку `frontend/` в **Android Studio** (Ladybug / Meerkat или новее).
2. Дождитесь синхронизации Gradle.
3. Нажмите **Run** (на эмуляторе или реальном Android-устройстве) либо выберите **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
