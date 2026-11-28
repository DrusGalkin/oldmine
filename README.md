# Oldmine

Сайт проекта о старом Minecraft: React 19 + Vite, существующие Go-сервисы Auth / Skins / Gateway, PostgreSQL и Redis.

## Быстрый просмотр сайта

```powershell
cd frontend
npm install
npm run dev
```

Открыть http://localhost:5173. Главная доступна без backend. Регистрация и кабинет используют настоящий API, а не имитацию в localStorage. Без работающих сервисов формы показывают ошибку. Сборка: `npm run build`.

## Запуск функций кабинета

1. Запустить Docker Desktop, затем из корня `docker compose up -d postgres redis`.
2. Скопировать `.env.example` в `.env` в `backend/auth`, `backend/skins`, `backend/migrator`. Настроить подключение к одной базе. Не коммитить `.env`.
3. Из `backend/migrator` выполнить `$env:STATE='up'; go run ./cmd`.
4. В отдельных терминалах из `backend/auth` и `backend/skins` выполнить `go run ./cmd`, из `backend/gateway` — `go run .`.
5. Запустить frontend. Vite проксирует `/api` и `/MinecraftSkins` на gateway, порт 4000. Auth: 8123, Skins: 8122, Auth gRPC: 50051.

Если в существующей базе есть повторяющиеся email, ники или записи `paid_for`, сначала разобрать дубликаты: новые уникальные индексы намеренно не удаляют пользовательские данные. Проверить успешное применение миграции `website_payments` перед включением платежей.

`frontend/.env`: `VITE_SERVER_ADDRESS` — настоящий адрес Minecraft-сервера. Пока адрес не указан, сайт показывает «Скоро открытие». Версия игры не выдумывается: её следует добавить в инструкции подключения после выбора версии сервером.

## ЮKassa

Настройки только в `backend/auth/.env`:

- `YOOKASSA_SHOP_ID`, `YOOKASSA_SECRET_KEY` — реквизиты магазина.
- `PASS_PRICE_RUB` — цена в полных рублях с двумя десятичными знаками, например `300.00`.
- `SITE_URL` — HTTPS origin сайта без завершающего `/`.
- `COOKIE_SECURE=true` — для HTTPS-размещения.
- `YOOKASSA_ALLOW_TEST=true` — только в тестовом окружении с тестовым магазином; для рабочего магазина `false`.
- `YOOKASSA_RECEIPT_ENABLED` и `YOOKASSA_VAT_CODE` — настройки чеков согласно конфигурации магазина. Если нужны чеки, включить и указать соответствующий код НДС.
- `PAYMENTS_ENABLED=true` — включать после проверки магазина, оферты, возвратов и допуска игроков на Minecraft-сервер.

В ЮKassa настроить уведомления `payment.succeeded` и `payment.canceled` на `https://ВАШ-ДОМЕН/api/auth/payment/webhook`. Публичный reverse proxy должен направлять `/api/*` и `/MinecraftSkins/*` на Gateway, остальное — на собранный `frontend/dist`.

Заказ сохраняется в PostgreSQL до запроса к ЮKassa. Повторная попытка использует тот же заказ и ключ идемпотентности. Webhook и ручная проверка получают актуальный платёж из API ЮKassa, проверяют владельца, сумму, валюту, тестовый режим и `paid`; затем атомарно выдают `paid_for`. Переход по return URL доступ не выдаёт. Кабинет получает актуальный доступ из БД. Неоплаченные заказы можно повторно открыть, отменённые — создать заново.

Покупка активирует **существующий в проекте признак доступа `paid_for`**. Minecraft-сервер или лаунчер должен проверять этот признак через Auth gRPC `PaymentVerification`. Без этого сайт не может ограничивать вход в сам игровой сервер. При запуске проверить этот сценарий целиком на тестовом игроке. Обработку возвратов и отзыв доступа согласовать отдельно до приёма реальных платежей.

После сетевого сбоя не удалять незавершённые заказы вручную: сначала сверить их с ЮKassa. Заказ без `provider_id`, оставшийся больше суток, требует сверки перед повторной попыткой, поскольку ЮKassa ограничивает срок действия ключа идемпотентности.

Документация: [быстрый старт ЮKassa](https://yookassa.ru/developers/payment-acceptance/getting-started/quick-start), [уведомления](https://yookassa.ru/developers/using-api/webhooks).

## Скины

PNG до 1 МБ, строго 64×32 или 64×64. Предпросмотр спереди в кабинете. Сервис Skins обрезает современный формат до 64×32 для старого Minecraft. Скины доступны через `/MinecraftSkins/Ник.png`. Нужна классическая модель Steve.

## Проверка

```powershell
cd frontend
npm run build
cd ../backend/auth
go test ./internal/payment ./internal/transport/http/... ./internal/repository/test
cd ../skins
go test ./internal/transport/http/...
```

Платёжные тесты используют mock PostgreSQL и локальный HTTP-сервер: проверяют несовпадение заказа, сумму/валюту, тестовый режим, неоплаченный статус, повторную выдачу и передачу ключа идемпотентности. Тесты не проводят настоящие платежи.
