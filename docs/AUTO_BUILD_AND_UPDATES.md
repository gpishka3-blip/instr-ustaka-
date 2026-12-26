# Автоматическая сборка и обновления

## Что происходит
- Push в ветку `main` запускает GitHub Actions.
- CI запускает unit-тесты и собирает подписанный Release APK.
- GitHub Release создаётся с тегом `v1.0.<номер запуска>`.
- В приложении: Главная → Обновление приложения → Проверить обновления.
- Если найдена новая версия, кнопка открывает APK из GitHub Releases. Android попросит подтвердить установку.

## Однократная настройка подписи
Ключ подписи должен быть постоянным для всех будущих обновлений. Потеря ключа означает, что Android не сможет обновлять уже установленное приложение поверх старого.

Создай keystore на доверенном компьютере с установленным JDK:
```bash
keytool -genkeypair -v -keystore ustaka-release.jks -alias ustaka -keyalg RSA -keysize 2048 -validity 10000
```
Сохрани файл и пароли в безопасном месте. Не добавляй keystore в Git.

Преобразуй файл в Base64:
- Linux/macOS: `base64 -w 0 ustaka-release.jks`
- PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("ustaka-release.jks"))`

В GitHub открой Settings → Secrets and variables → Actions и создай:
- `ANDROID_KEYSTORE_BASE64` — Base64 всего файла keystore
- `ANDROID_KEYSTORE_PASSWORD` — пароль keystore
- `ANDROID_KEY_ALIAS` — `ustaka` (или выбранный alias)
- `ANDROID_KEY_PASSWORD` — пароль ключа

## Репозиторий
1. Создай приватный или публичный GitHub repository.
2. Загрузи содержимое папки `ustaka-toolbox` в корень репозитория (включая `.github`).
3. Включи Actions, если GitHub попросит разрешение.
4. Добавь четыре Secrets выше.
5. Сделай push в `main` или запусти Actions → Android build and release → Run workflow.

## Важные ограничения
- Нужен стабильный signing keystore; не генерируй новый для каждого релиза.
- Авто-проверка сейчас сравнивает числовую версию `1.0.N` с последним GitHub Release и предлагает скачать APK.
- Установка APK требует системного подтверждения Android; это не бесшумное обновление.
- Репозиторий должен быть доступен для чтения без авторизации приложением. Для приватного репозитория потребуется отдельная безопасная схема доступа к API и загрузкам.
- Сборка может выявить ошибки зависимостей или исходников. Успешная сборка подтверждается только зелёным workflow.
