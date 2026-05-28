# DB Lock Strategies Benchmark

Готовый проект для сравнения 4 стратегий конкурентных переводов:

1. `PESSIMISTIC` — PostgreSQL `SELECT ... FOR UPDATE`
2. `OPTIMISTIC` — `@Version`, без retry на сервере
3. `REDLOCK` — Redis-backed lock через Redisson
4. `SERIALIZABLE` — PostgreSQL `SERIALIZABLE` + retry на сервере

## Структура

```text
project-root/
  docker-compose.yml
  spring-app/
  locust/
  monitoring/
    prometheus/
    grafana/
      dashboards/
      provisioning/
```

## Быстрый старт

Из корня репозитория:

```powershell
docker-compose up --build
```

После старта будут доступны:

- API: `http://localhost:8080`
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000` (`admin` / `admin`)

## REST API

Endpoint:

- `POST /api/{strategy}/transfers`

Поддерживаемые стратегии:

- `pessimistic`
- `optimistic`
- `redlock`
- `serializable`

Пример запроса:

```powershell
$headers = @{ "Idempotency-Key" = "manual-transfer-0001" }
$body = @{ fromId = 1; toId = 2; amount = "10.00" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/pessimistic/transfers" -Headers $headers -ContentType "application/json" -Body $body
```

## Метрики

Приложение экспортирует метрики через Actuator Prometheus endpoint:

- `transfer_latency_seconds{strategy="..."}`
- `transfer_retry_total{strategy="..."}`
- `transfer_rollback_total{strategy="..."}`

Для `transfer.latency` включены histogram и percentile `0.5`, `0.95`, `0.99`.

## Данные и идемпотентность

Flyway создаёт:

- `accounts`
- `idempotency_keys`

Инициализируются 10 аккаунтов с балансом `1000.00`.

Если `Idempotency-Key` уже есть в таблице `idempotency_keys`, запрос игнорируется без повторного применения перевода.

## Retry политика

- `SERIALIZABLE`: до 5 retry на сервере с exponential backoff
- `OPTIMISTIC`: retry только на клиенте в `Locust`
- `PESSIMISTIC`: без retry
- `REDLOCK`: без retry

## Нагрузочное тестирование через Locust

Сценарий полностью детерминированный и использует фиксированный список операций:

```python
TRANSFERS = [
    (1, 2, 10),
    (2, 3, 10),
    (3, 4, 10),
    (4, 5, 10),
]
```

### Установка зависимостей Locust

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r .\locust\requirements.txt
```

### Запуск headless для отдельной стратегии

#### PESSIMISTIC

```powershell
$env:LOCUST_HOST = "http://localhost:8080"
$env:STRATEGY = "pessimistic"
locust -f .\locust\locustfile.py --headless -u 50 -r 10 -t 2m
```

#### OPTIMISTIC

```powershell
$env:LOCUST_HOST = "http://localhost:8080"
$env:STRATEGY = "optimistic"
$env:OPTIMISTIC_CLIENT_RETRIES = "5"
locust -f .\locust\locustfile.py --headless -u 50 -r 10 -t 2m
```

#### REDLOCK

```powershell
$env:LOCUST_HOST = "http://localhost:8080"
$env:STRATEGY = "redlock"
locust -f .\locust\locustfile.py --headless -u 50 -r 10 -t 2m
```

#### SERIALIZABLE

```powershell
$env:LOCUST_HOST = "http://localhost:8080"
$env:STRATEGY = "serializable"
locust -f .\locust\locustfile.py --headless -u 50 -r 10 -t 2m
```

### Запуск Locust UI

```powershell
$env:LOCUST_HOST = "http://localhost:8080"
$env:STRATEGY = "pessimistic"
locust -f .\locust\locustfile.py
```

После этого UI будет доступен на `http://localhost:8089`.

## Локальная сборка и тесты приложения

```powershell
.\gradlew -p .\spring-app test
.\gradlew -p .\spring-app bootJar
```

## Полезно для повторяемых прогонов

Чтобы полностью сбросить БД, Redis и метрики между прогонами:

```powershell
docker-compose down -v
```

Затем снова:

```powershell
docker-compose up --build
```

## Что реализовано

- Strategy pattern через `Map<StrategyType, TransferStrategy>`
- вынесенная транзакционная логика в `TransferCoreService`
- отсутствие `@Transactional` в стратегиях
- идемпотентность через таблицу `idempotency_keys`
- Micrometer + Actuator + Prometheus + Grafana dashboard provisioning
- deterministic Locust сценарий
- initial data для 10 аккаунтов
