# MyMerito

Mobilny asystent studenta: aplikacja Android (Kotlin, Jetpack Compose) i backend REST (Ktor, Exposed, H2).

## Uruchomienie

1. Backend (port 8080, wymaga JDK 21):

   ```bash
   cd backend
   ./gradlew run
   ```

2. Aplikacja: otwórz katalog główny w Android Studio i uruchom na emulatorze. Zezwól na dostęp do urządzeń w pobliżu.

## Testy

```bash
cd backend && ./gradlew clean test && cd ..
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest   # wymaga włączonego emulatora
```

Pełny opis: [docs/DOKUMENTACJA.md](docs/DOKUMENTACJA.md).
