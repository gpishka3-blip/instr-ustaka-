# Автоматическая сборка и OTA-обновления с GitHub

## Как теперь работает обновление
1. Любой `push` в ветку `main` запускает GitHub Actions (`.github/workflows/android-release.yml`).
2. CI прогоняет unit-тесты (`testDebugUnitTest`), собирает APK (подписанный Release, если добавлены секреты подписи, либо Debug как временный запасной вариант).
3. Workflow автоматически формирует:
   - `ustaka-toolbox-v2.0.<run_number>.apk`
   - `SHA256SUMS.txt`
   - `update-manifest.json` (версия, `versionCode`, размер, `sha256`, ссылка)
4. Все файлы публикуются в **GitHub Releases** с тегом `v2.0.<run_number>`.
5. На телефоне приложение само проверяет GitHub Releases:
   - при запуске экрана «Главная»;
   - в фоне каждые **12 часов** через `WorkManager` (при наличии сети и разрешения уведомлений).
6. Когда выходит новая версия, нажимаешь **«Скачать и установить»** → приложение само скачивает APK с прогресс-баром, сверяет **SHA-256** и открывает системный установщик Android через `FileProvider`.

## Как подключить свой GitHub-репозиторий (1 раз)
1. Создай **публичный** репозиторий на GitHub (например, `username/USTAKA-TOOLBOX`).
   - Для публичного репозитория приложение скачивает обновления без токенов и авторизации.
   - Приватный репозиторий требует отдельного прокси-сервера.
2. Загрузи содержимое папки `ustaka-toolbox-v2` в корень репозитория (обязательно вместе со скрытой папкой `.github`).
3. Добавь постоянный ключ подписи (один раз!):
   ```bash
   keytool -genkeypair -v -keystore ustaka-release.jks -alias ustaka -keyalg RSA -keysize 2048 -validity 10000
   ```
   Закодируй в Base64:
   - Linux/macOS: `base64 -w 0 ustaka-release.jks`
   - PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("ustaka-release.jks"))`
4. В GitHub открой **Settings → Secrets and variables → Actions** и создай 4 секрета:
   - `ANDROID_KEYSTORE_BASE64`
   - `ANDROID_KEYSTORE_PASSWORD`
   - `ANDROID_KEY_ALIAS`
   - `ANDROID_KEY_PASSWORD`
5. Нажми **Actions → Android build and release → Run workflow** (или сделай `push` в `main`).
6. Установи первый APK из раздела **Releases** на телефон.
7. Если ты ставил сборку локально, в приложении открой **Главная → Обновления с GitHub → шестерёнка ⚙️** и укажи `твой_логин/USTAKA-TOOLBOX`. Если APK собран через GitHub Actions, репозиторий подставится автоматически через `BuildConfig.GITHUB_REPOSITORY`.

## Важно
- Android по правилам безопасности не разрешает бесшумную само-установку обычным приложениям: при первом обновлении система один раз попросит разрешить **«Установку из неизвестных источников»** для USTAKA TOOLBOX, а далее подтверждать установку кнопкой «Обновить».
- Никогда не меняй `ustaka-release.jks` между релизами — иначе Android откажется ставить новую версию поверх старой.
