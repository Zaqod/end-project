# GEMINI.md — Правила разработки и Архитектура Мода TikTok

## 1. Строгие правила для AI-агентов и разработчиков

1. **Изоляция фронтенда:**
   - Фронтенд-агент и разработчик клиентской части редактируют **ТОЛЬКО** файлы внутри директории `frontend/`.
   - Запрещено изменять код бэкенда (`backend/`) напрямую.

2. **Изоляция бэкенда:**
   - Бэкенд-агент и разработчик серверной части редактируют **ТОЛЬКО** файлы внутри директории `backend/`.
   - Запрещено изменять код фронтенда (`frontend/`) напрямую.

3. **Синхронизация через API Контракт:**
   - Все новые API-эндпоинты, изменения структур JSON, заголовков и кодов ответов **ОБЯЗАТЕЛЬНО** вносятся в раздел **"API Контракт"** этого файла (`GEMINI.md`).
   - Никаких скрытых или недокументированных параметров между `frontend/` и `backend/`. Любое изменение схемы сначала фиксируется в `GEMINI.md`, затем реализуется.

---

## 2. Обзор архитектуры проекта

Проект представляет собой модульный клиент / мод TikTok с разделением обязанностей:
- **`frontend/`**: Нативное Android-приложение (`.apk`) на **Kotlin + Jetpack Compose** (Gradle Kotlin DSL, `minSdk = 26`, `targetSdk = 35`). Интерфейс в стиле **Liquid Glass** (размытие фона, полупрозрачные стеклянные панели с бликами, тёмная тема с неоновыми акцентами), вертикальный видеоплеер на базе **Media3 (ExoPlayer)**, сетевой слой на **Retrofit** с настраиваемым адресом сервера (`http://10.0.2.2:8000/api/v1` для эмулятора или локальный IP по Wi-Fi для реального устройства).
- **`backend/`**: Высокопроизводительный сервер на **FastAPI (Python)**, обеспечивающий облачные функции:
  - Фоновый воркер продления «Огоньков» (Auto Streak Keeper 24/7).
  - Выдача и синхронизация пресетов подмены региона (MCC/MNC, SIM ISO, Timezone, Carrier).
  - Парсинг и проксирование медиапотоков TikTok без водяных знаков (видео, карусели, MP3).
  - Хранение настроек синхронизации мода и прокси-соединений.

---

## 3. API Контракт (Спецификация взаимодействия Frontend ↔ Backend)

Базовый URL:
- По умолчанию (Android-эмулятор): `http://10.0.2.2:8000/api/v1`
- Для локальной отладки / реального устройства по Wi-Fi: настраивается в меню мода (`http://<LOCAL_IP>:8000/api/v1`)
- Локальный сервер разработчика: `http://localhost:8000/api/v1`

### 3.1. Системные эндпоинты

#### `GET /api/v1/health`
Проверка состояния сервера и фоновых сервисов.
- **Ответ `200 OK`**:
```json
{
  "status": "online",
  "version": "1.0.0",
  "services": {
    "streak_worker": "running",
    "region_spoofer": "ready",
    "downloader": "ready"
  },
  "timestamp": "2026-11-28T14:00:00Z"
}
```

---

### 3.2. Подмена региона (Region Spoofer)

#### `GET /api/v1/region/presets`
Возвращает список доступных стран и готовых конфигураций SIM/MCC/MNC.
- **Ответ `200 OK`**:
```json
{
  "presets": [
    {
      "code": "US",
      "name": "США",
      "mcc": "310",
      "mnc": "260",
      "carrier": "T-Mobile US",
      "timezone": "America/New_York",
      "recommended_proxy_region": "us-east"
    },
    {
      "code": "KZ",
      "name": "Казахстан",
      "mcc": "401",
      "mnc": "01",
      "carrier": "Beeline KZ",
      "timezone": "Asia/Almaty",
      "recommended_proxy_region": "kz-ala"
    },
    {
      "code": "DE",
      "name": "Германия",
      "mcc": "262",
      "mnc": "01",
      "carrier": "Telekom.de",
      "timezone": "Europe/Berlin",
      "recommended_proxy_region": "eu-central"
    },
    {
      "code": "JP",
      "name": "Япония",
      "mcc": "440",
      "mnc": "20",
      "carrier": "SoftBank",
      "timezone": "Asia/Tokyo",
      "recommended_proxy_region": "ap-northeast"
    }
  ]
}
```

#### `POST /api/v1/region/apply`
Применение активного региона для сессии пользователя.
- **Тело запроса**:
```json
{
  "country_code": "US",
  "mcc": "310",
  "mnc": "260",
  "carrier": "T-Mobile US",
  "timezone": "America/New_York",
  "force_sim_state": true
}
```
- **Ответ `200 OK`**:
```json
{
  "success": true,
  "active_region": {
    "country_code": "US",
    "mcc_mnc": "310260",
    "timezone": "America/New_York"
  },
  "message": "Регион успешно подменён. TikTok API будет отдавать рекомендации выбранной страны."
}
```

---

### 3.3. Облачный «Огонёк» (Auto Streak Keeper 24/7)

Серверная часть хранит активные сессии огоньков и раз в сутки (до истечения 24-часового окна) автоматически отправляет пинг/сообщение/стикер выбранным друзьям.

#### `GET /api/v1/streaks`
Получить список активных серий огоньков, статус таймеров и флаг автопирования.
- **Ответ `200 OK`**:
```json
{
  "total_active_streaks": 3,
  "cloud_bot_enabled": true,
  "items": [
    {
      "friend_id": "user_77491",
      "nickname": "alisa_cyber",
      "avatar": "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
      "streak_days": 142,
      "expires_in_hours": 7.4,
      "auto_keep": true,
      "last_ping_status": "success",
      "last_ping_at": "2026-11-28T09:30:00Z"
    },
    {
      "friend_id": "user_10294",
      "nickname": "max_skate",
      "avatar": "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde",
      "streak_days": 49,
      "expires_in_hours": 3.1,
      "auto_keep": true,
      "last_ping_status": "pending",
      "last_ping_at": "2026-11-27T18:15:00Z"
    },
    {
      "friend_id": "user_88321",
      "nickname": "neon_beats",
      "avatar": "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61",
      "streak_days": 18,
      "expires_in_hours": 19.8,
      "auto_keep": false,
      "last_ping_status": "none",
      "last_ping_at": null
    }
  ]
}
```

#### `POST /api/v1/streaks/toggle`
Включение/выключение облачного автопродления для конкретного друга или глобально.
- **Тело запроса**:
```json
{
  "friend_id": "user_10294",
  "auto_keep": true
}
```
- **Ответ `200 OK`**:
```json
{
  "success": true,
  "friend_id": "user_10294",
  "auto_keep": true,
  "next_scheduled_ping": "2026-11-28T16:00:00Z"
}
```

#### `POST /api/v1/streaks/ping-now`
Принудительная отправка мгновенного огонька прямо сейчас через облако.
- **Тело запроса**:
```json
{
  "friend_id": "user_10294"
}
```
- **Ответ `200 OK`**:
```json
{
  "success": true,
  "friend_id": "user_10294",
  "streak_extended_to_days": 50,
  "new_expires_in_hours": 24.0,
  "timestamp": "2026-11-28T14:02:10Z"
}
```

---

### 3.4. Скачивание без водяных знаков (No Watermark Downloader)

#### `POST /api/v1/download/parse`
Парсинг ссылки на TikTok видео/карусель для извлечения чистых прямых ссылок.
- **Тело запроса**:
```json
{
  "url": "https://www.tiktok.com/@creator/video/73918291028381"
}
```
- **Ответ `200 OK`**:
```json
{
  "id": "73918291028381",
  "author": "@creator",
  "title": "Aesthetic Liquid Glass UI Concept",
  "cover_url": "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe",
  "type": "video",
  "download_options": {
    "video_no_watermark": {
      "url": "http://localhost:8000/api/v1/download/stream?type=video&id=73918291028381",
      "resolution": "1080x1920",
      "format": "mp4",
      "size_mb": 14.8
    },
    "video_watermarked": {
      "url": "http://localhost:8000/api/v1/download/stream?type=video_wm&id=73918291028381",
      "format": "mp4",
      "size_mb": 15.2
    },
    "audio_track": {
      "url": "http://localhost:8000/api/v1/download/stream?type=audio&id=73918291028381",
      "format": "mp3",
      "bitrate": "320kbps",
      "title": "Original Sound - Creator"
    },
    "photos": []
  }
}
```

---

### 3.5. Настройки мода и режим «Призрак» (Mod Settings & Ghost Mode)

#### `GET /api/v1/settings`
Получить сохранённые настройки мода.
- **Ответ `200 OK`**:
```json
{
  "ghost_mode": {
    "hide_read_receipts": true,
    "anonymous_profile_view": true,
    "anonymous_story_view": true
  },
  "content_filters": {
    "block_ads": true,
    "block_live_streams": true,
    "clean_screen_default": false
  },
  "player": {
    "default_speed": 1.0,
    "swipe_seek_sensitivity": "normal",
    "auto_scroll_enabled": false
  },
  "region": {
    "spoof_enabled": true,
    "active_country": "US"
  }
}
```

#### `PUT /api/v1/settings`
Обновить настройки мода.
- **Тело запроса**: Частичный или полный JSON с полями выше.
- **Ответ `200 OK`**:
```json
{
  "success": true,
  "settings": { ... }
}
```
