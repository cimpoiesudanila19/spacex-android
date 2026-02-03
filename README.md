# SpaceX

Список запусков SpaceX и экран деталей с вебкастом. Данные: [SpaceX API](https://github.com/r-spacex/SpaceX-API).

## Стек

Kotlin, Compose, Material 3, Hilt, Retrofit, OkHttp, Kotlin Serialization, Room, Navigation Compose, Glide.

## Структура

- **data** — api (SpaceXApi, DTO), db (Room), mapper, LaunchRepository
- **domain** — модель Launch
- **feature** — launches, details (Screen + ViewModel + State)
- **di** — AppModule

Offline-first: список из Room, refresh подтягивает API и пишет в БД. Сортировка по дате (dateUtcMillis DESC).

## Сборка

```bash
./gradlew assembleDebug
./gradlew :app:testDebugUnitTest
```

minSdk 21, JDK 11+.
