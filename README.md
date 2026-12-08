# TicketFlow

[![CI](https://github.com/arkhul/ticket-flow/actions/workflows/ci.yml/badge.svg)](https://github.com/arkhul/ticket-flow/actions/workflows/ci.yml)

System rezerwacji miejsc na małe i średnie wydarzenia: koncerty klubowe, warsztaty,
konferencje i spektakle. Ma działać poprawnie także wtedy, gdy setki osób jednocześnie
próbują kupić te same miejsca.

## Założenia

- Każde miejsce trafia do dokładnie jednej osoby, nawet przy równoczesnych kliknięciach.
- Nieopłacona rezerwacja po kilku minutach wraca do puli.
- Awaria płatności albo chwilowa utrata połączenia między usługami nie zostawia danych
  w niespójnym stanie.

## Stos technologiczny

- Java 21, Spring Boot 4, Maven
- PostgreSQL, Flyway, Spring Data JPA
- Testcontainers, Docker Compose, GitHub Actions
- Docelowo: RabbitMQ, Keycloak (OAuth2 Resource Server)

## Uruchomienie

Potrzebny jest tylko działający Docker (z Docker Compose). Nie trzeba instalować JDK ani Mavena:
aplikacja buduje się wewnątrz kontenera.

```bash
docker compose up
```

Pierwsze uruchomienie trwa kilka minut, bo Docker pobiera obrazy i buduje aplikację. Kolejne
starty korzystają z cache i są szybkie. Compose uruchamia pustą bazę PostgreSQL, czeka, aż będzie
gotowa, a potem startuje aplikację, która sama zakłada schemat bazy (Flyway).

Żeby uruchomić wszystko w tle i poczekać, aż usługi będą zdrowe:

```bash
docker compose up -d --wait
```

Sprawdzenie, czy aplikacja działa (odpowiedź powinna zawierać `"status":"UP"`):

```bash
curl http://localhost:8080/actuator/health
```

Zatrzymanie (dane w bazie zostają):

```bash
docker compose down
```

Zatrzymanie i usunięcie danych z bazy (następny start zaczyna od pustej bazy):

```bash
docker compose down -v
```

Jeśli port 8080 jest zajęty, skopiuj przykładowy plik ze zmiennymi:

```bash
cp .env.example .env
```

Potem w nowym pliku `.env` zmień `APP_PORT` (np. na `8081`) i uruchom Compose ponownie.
Compose czyta zmienne tylko z `.env`. Plik `.env.example` jest tylko wzorem i jego zmiany
nic nie dają. Przy innym porcie użyj go też w sprawdzeniu, np.
`curl http://localhost:8081/actuator/health`.

### Przeglądanie miejsc

Baza startuje z dwoma przykładowymi wydarzeniami: `1` (koncert klubowy) i `2` (konferencja).
Lista miejsc wydarzenia nie wymaga logowania:

```bash
curl http://localhost:8080/api/events/1/seats
```

Odpowiedź zawiera dane wydarzenia i listę miejsc. Każde miejsce ma pole `availability`.
Ta wartość jest tylko orientacyjna: miejsce może zniknąć chwilę po odczycie. Wiążącą odpowiedź
daje dopiero próba rezerwacji. Nieznane wydarzenie zwraca 404.

Gotowe zapytania (oba wydarzenia i nieznane wydarzenie) są w pliku `http/event-seats.http`.
W IntelliJ każde z nich uruchamia się jednym kliknięciem (HTTP Client). Przy innym porcie
(`APP_PORT`) zmień go w adresie.

### Tryb deweloperski

Aplikacja startuje razem z bazą PostgreSQL w kontenerze (Testcontainers), więc też potrzebny
jest działający Docker. W IntelliJ uruchom klasę `TestTicketFlowApplication`
(z `src/test/java`) albo z terminala:

```bash
./mvnw spring-boot:test-run
```

Samo `./mvnw spring-boot:run` nie zadziała, bo aplikacja potrzebuje bazy danych.

## Testy

Wszystkie testy, łącznie z testami integracyjnymi na prawdziwym PostgreSQL (wymaga Dockera):

```bash
./mvnw verify
```

Tylko szybkie testy, bez Dockera:

```bash
./mvnw test
```

> Projekt jest na wczesnym etapie rozwoju.
