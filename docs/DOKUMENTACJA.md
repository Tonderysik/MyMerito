# MyMerito – dokumentacja projektu

## 1. Skład zespołu

| Imię i nazwisko    | Numer albumu | Zakres prac                                                                                                               |
|--------------------|--------------|---------------------------------------------------------------------------------------------------------------------------|
| Krystian Tonderys  | 78611        | Wybór technologii i architektura rozwiązania, implementacja backendu, integracja aplikacji moblinej z API, testy backendu |
| Bartłomiej Reszka  | 78236        | Testy funkcjonalne aplikacji mobilnej na emulatorze, uruchomienie testów i weyfikacja endpointów                          |
| Rafał Dawidczyk    | 68909        | Przygotowanie testów i wyników, wykonanie i opisanie screenów.                                                            |


## 2. Zastosowane technologie

### Backend

| Technologia | Wersja |
|---|---|
| Kotlin (JVM) | 2.4.21 |
| JDK | 21 |
| Gradle | 9.6.0 |
| Ktor (serwer Netty, ContentNegotiation, StatusPages, CallLogging) | 3.6.2 |
| kotlinx.serialization | dostarczana z Ktor 3.6.2 |
| Exposed | 1.6.1 |
| H2 Database | 2.4.240 |
| Logback | 1.6.8 |

### Aplikacja mobilna

| Technologia | Wersja |
|---|---|
| Android: minSdk / targetSdk | 24 / 37 |
| Android Gradle Plugin | 9.4.1 |
| Kotlin | 2.2.10 |
| Jetpack Compose (BOM) | 2026.02.01 |
| Navigation Compose | 2.8.0 |
| Lifecycle ViewModel / Runtime Compose | 2.9.4 |
| Retrofit + konwerter kotlinx.serialization | 3.0.0 |
| OkHttp logging-interceptor | 4.12.0 |
| kotlinx.serialization | 1.9.0 |
| kotlinx.coroutines | 1.10.2 |

### Testy

| Technologia | Wersja |
|---|---|
| Ktor testApplication (`ktor-server-test-host`) | 3.6.2 |
| kotlin.test | 2.4.21 |
| JUnit 4 | 4.13.2 |
| kotlinx-coroutines-test | 1.10.2 |
| Compose UI Test | z Compose BOM 2026.02.01 |
| AndroidX JUnit / Espresso | 1.3.0 / 3.7.0 |

## 3. Architektura

```mermaid
flowchart TD
    subgraph app["Aplikacja Android"]
        UI["UI (Compose)<br/>GradesScreen, ScheduleScreen"]
        VM["ViewModel<br/>StateFlow z UiState"]
        REPO["Repository<br/>GradesRepository, ScheduleRepository"]
        RF["Retrofit + OkHttp<br/>ApiService"]
        UI -->|akcje użytkownika| VM
        VM -->|UiState| UI
        VM --> REPO --> RF
    end
    subgraph backend["Backend Ktor (port 8080)"]
        API["REST API<br/>routes"]
        BR["repository"]
        EX["db (Exposed)"]
        API --> BR --> EX
    end
    RF -->|HTTP / JSON| API
    EX --> H2[("H2 – plik backend/data")]
```

### Backend (`backend/`)

Osobny projekt Gradle, niezależny od buildu aplikacji.

| Pakiet | Odpowiedzialność |
|---|---|
| `routes/` | endpointy HTTP, odczyt parametrów, kody odpowiedzi |
| `repository/` | operacje CRUD i liczenie średniej ważonej |
| `db/` | tabele Exposed, inicjalizacja bazy, dane startowe |
| `model/` | modele i DTO wraz z walidacją |
| `plugins/` | serializacja, obsługa błędów (StatusPages), logowanie żądań |

Dane startowe są wstawiane tylko przy tworzeniu bazy, więc zmiany użytkownika przetrwają restart serwera.

### Aplikacja (`app/`)

Przepływ danych: **UI → ViewModel → Repository → Retrofit → REST API → Exposed → H2**.

| Element | Odpowiedzialność |
|---|---|
| `GradesScreen`, `ScheduleScreen`, `ui/` | widoki, dialogi, stany ładowania i błędu |
| `ui/grades`, `ui/schedule` | ViewModele; stan `UiState` (Loading, Success, Error) w `StateFlow` |
| `data/repository` | interfejsy repozytoriów i implementacje sieciowe (w testach zastępowane fałszywymi) |
| `data/remote` | `ApiService` (Retrofit) i DTO |

Adres serwera znajduje się w `BuildConfig.API_BASE_URL`. Ruch HTTP bez szyfrowania jest dozwolony tylko do `10.0.2.2` i `localhost`. Na Androidzie 17 aplikacja prosi o uprawnienie `ACCESS_LOCAL_NETWORK`.

Ekrany logowania i przewodnika po kampusie nie korzystają z backendu. Logowanie jest tylko makietą, a API nie wymaga uwierzytelniania.

## 4. Endpointy

| Metoda | Ścieżka | Opis | Kody odpowiedzi |
|---|---|---|---|
| GET | `/api/health` | status serwera | 200 |
| GET | `/api/grades` | lista ocen | 200, 500 |
| GET | `/api/grades/{id}` | pojedyncza ocena | 200, 400, 404, 500 |
| POST | `/api/grades` | dodanie oceny | 201, 400, 500 |
| PUT | `/api/grades/{id}` | edycja oceny | 200, 400, 404, 500 |
| DELETE | `/api/grades/{id}` | usunięcie oceny | 204, 400, 404, 500 |
| GET | `/api/grades/summary` | średnia ważona ECTS i suma ECTS | 200, 500 |
| GET | `/api/schedule` | plan zajęć (według daty i godziny) | 200, 500 |
| GET | `/api/schedule/{id}` | pojedyncze zajęcia | 200, 400, 404, 500 |
| POST | `/api/schedule` | dodanie zajęć | 201, 400, 500 |
| PUT | `/api/schedule/{id}` | edycja zajęć | 200, 400, 404, 500 |
| DELETE | `/api/schedule/{id}` | usunięcie zajęć | 204, 400, 404, 500 |

Nieznana ścieżka lub nieobsługiwana metoda zwraca 404.

### Walidacja

- ocena: 2.0, 3.0, 3.5, 4.0, 4.5 lub 5.0; ECTS: 1–30; semestr: co najmniej 1
- pola tekstowe: niepuste, najwyżej 200 znaków
- godziny w formacie `HH:mm`, koniec później niż początek; data w formacie `yyyy-MM-dd`

## 5. Przykładowe żądania i odpowiedzi

Komplet żądań znajduje się w `backend/requests.http`.

### Dodanie oceny

```http
POST /api/grades
Content-Type: application/json

{"subject":"Sieci","grade":4.0,"ects":5,"semester":1}
```

`201 Created`

```json
{"id":5,"subject":"Sieci","grade":4.0,"ects":5,"semester":1}
```

### Podsumowanie (dla danych startowych)

`GET /api/grades/summary` → `200 OK`

```json
{"average":4.69,"totalEcts":18}
```

### Dodanie zajęć

```http
POST /api/schedule
Content-Type: application/json

{"startTime":"09:00","endTime":"10:30","title":"Sem","room":"101","lecturer":"dr Z","date":"2026-12-13"}
```

`201 Created`

```json
{"id":4,"startTime":"09:00","endTime":"10:30","title":"Sem","room":"101","lecturer":"dr Z","date":"2026-12-13"}
```

### Błędy

`GET /api/grades/abc` → `400 Bad Request`

```json
{"error":"Nieprawidłowe id – wymagana liczba całkowita","status":400}
```

`GET /api/grades/999` → `404 Not Found`

```json
{"error":"Nie znaleziono oceny o id 999","status":404}
```

`POST /api/grades` z oceną 7.0 → `400 Bad Request`

```json
{"error":"Nieprawidłowa ocena. Dozwolone: 2.0, 3.0, 3.5, 4.0, 4.5, 5.0","status":400}
```

`POST /api/grades` z uszkodzonym JSON-em → `400 Bad Request`

```json
{"error":"Błędny format JSON lub brak wymaganego pola","status":400}
```

## 6. Testy

Wyniki pochodzą z uruchomienia 07.12.2026. Testy UI wykonano na emulatorze Pixel 8 (Android 17).

### 6.1. Backend

Testy integracyjne endpointów na osobnej bazie H2 w pamięci. Obsługa błędu 500 nie jest objęta testami.

Wynik: **19 z 19 zaliczonych**.

| Klasa | Przypadek testowy | Wynik |
|---|---|---|
| GradeRoutesTest | GET po id zwraca ocene | zaliczony |
| GradeRoutesTest | PUT zmienia ocene | zaliczony |
| GradeRoutesTest | summary uwzglednia nowa ocene | zaliczony |
| GradeRoutesTest | summary liczy srednia wazona danych startowych | zaliczony |
| GradeRoutesTest | ocena 7 zwraca 400 | zaliczony |
| GradeRoutesTest | summary dla pustej listy zwraca zera | zaliczony |
| GradeRoutesTest | DELETE usuwa ocene i zwraca 204 | zaliczony |
| GradeRoutesTest | ujemne ECTS zwraca 400 | zaliczony |
| GradeRoutesTest | id abc zwraca 400 | zaliczony |
| GradeRoutesTest | POST dodaje ocene i zwraca 201 | zaliczony |
| GradeRoutesTest | nieistniejace id zwraca 404 | zaliczony |
| GradeRoutesTest | zepsuty JSON zwraca 400 | zaliczony |
| GradeRoutesTest | pusty przedmiot zwraca 400 | zaliczony |
| GradeRoutesTest | GET zwraca dane startowe | zaliczony |
| ScheduleRoutesTest | POST PUT DELETE dzialaja poprawnie | zaliczony |
| ScheduleRoutesTest | health zwraca UP | zaliczony |
| ScheduleRoutesTest | bledne dane zajec zwracaja 400 | zaliczony |
| ScheduleRoutesTest | bledne id zwraca 404 lub 400 | zaliczony |
| ScheduleRoutesTest | GET zwraca plan i pojedyncze zajecia | zaliczony |

### 6.2. Testy jednostkowe aplikacji

ViewModele z fałszywym repozytorium i walidacja formularza.

Wynik: **12 z 12 zaliczonych**.

| Klasa | Przypadek testowy | Wynik |
|---|---|---|
| GradeFormTest | bledne pola blokuja zapis | zaliczony |
| GradeFormTest | poprawny formularz tworzy zadanie | zaliczony |
| GradesViewModelTest | srednia jest pobierana i formatowana | zaliczony |
| GradesViewModelTest | ponowienie po bledzie pobiera dane | zaliczony |
| GradesViewModelTest | blad 400 z API trafia do komunikatu Snackbara | zaliczony |
| GradesViewModelTest | po dodaniu lista i srednia sie odswiezaja | zaliczony |
| GradesViewModelTest | blad sieci daje stan Error | zaliczony |
| GradesViewModelTest | po edycji lista sie odswieza | zaliczony |
| GradesViewModelTest | stan przechodzi z Loading do Success | zaliczony |
| GradesViewModelTest | po usunieciu lista i srednia sie odswiezaja | zaliczony |
| ScheduleViewModelTest | blad sieci daje stan Error | zaliczony |
| ScheduleViewModelTest | stan przechodzi z Loading do Success | zaliczony |

### 6.3. Testy UI (Compose)

Ekran ocen z fałszywym repozytorium.

Wynik: **4 z 4 zaliczonych**.

| Klasa | Przypadek testowy | Wynik |
|---|---|---|
| GradesScreenTest | bladIPonowienie | zaliczony |
| GradesScreenTest | poSukcesieWidacListeIsrednia | zaliczony |
| GradesScreenTest | widacWskaznikLadowania | zaliczony |
| GradesScreenTest | dodanieOcenyPrzezDialog | zaliczony |

## 7. Instrukcja uruchomienia

Wymagania: JDK 21, Android Studio z Android SDK 37, emulator lub telefon.

### Backend

```bash
cd backend
./gradlew run
```

Serwer działa pod adresem `http://localhost:8080` (sprawdzenie: `/api/health`). Słucha na wszystkich interfejsach i nie ma logowania, dlatego należy go uruchamiać tylko w zaufanej sieci. Aby przywrócić dane startowe, zatrzymaj serwer i usuń folder `backend/data`.

### Aplikacja

1. Uruchom backend.
2. Otwórz katalog główny w Android Studio i zsynchronizuj Gradle.
3. Uruchom aplikację na emulatorze i zezwól na dostęp do urządzeń w pobliżu.
4. Na ekranie logowania naciśnij „Zaloguj się”.

Telefon fizyczny:

- przez USB: ustaw w `app/build.gradle.kts` adres `http://localhost:8080/` i wykonaj `adb reverse tcp:8080 tcp:8080`,
- przez Wi-Fi: ustaw adres `http://IP_KOMPUTERA:8080/` i dopisz to IP w `app/src/main/res/xml/network_security_config.xml`.

### Testy

```bash
cd backend && ./gradlew clean test && cd ..
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest   # wymaga włączonego emulatora
```

## 8. Screeny do wykonania

### Backend i API

[SCREEN: terminal z uruchomionym serwerem (`./gradlew run`)]

[SCREEN: GET /api/health]

[SCREEN: GET /api/grades – lista ocen]

[SCREEN: POST /api/grades – odpowiedź 201]

[SCREEN: PUT /api/grades/{id} – odpowiedź 200]

[SCREEN: DELETE /api/grades/{id} – odpowiedź 204]

[SCREEN: GET /api/grades/summary]

[SCREEN: GET /api/schedule]

[SCREEN: błąd 404]

[SCREEN: błąd 400 – id „abc”]

[SCREEN: błąd 400 – ocena 7.0]

[SCREEN: błąd 400 – uszkodzony JSON]

### Aplikacja

[SCREEN: ekran logowania]

[SCREEN: ekran główny]

[SCREEN: pytanie o dostęp do urządzeń w pobliżu]

[SCREEN: lista ocen ze średnią]

[SCREEN: dialog „Nowa ocena”]

[SCREEN: dialog z błędami walidacji]

[SCREEN: lista i średnia po dodaniu oceny]

[SCREEN: edycja oceny]

[SCREEN: potwierdzenie usunięcia]

[SCREEN: plan zajęć]

[SCREEN: błąd połączenia z przyciskiem „Spróbuj ponownie” (zatrzymany backend)]

### Testy

[SCREEN: raport testów backendu – backend/build/reports/tests/test/index.html]

[SCREEN: raport testów jednostkowych – app/build/reports/tests/testDebugUnitTest/index.html]

[SCREEN: raport testów UI – app/build/reports/androidTests/connected/debug/index.html]
