# TicketFlow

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
- Docelowo: PostgreSQL i Flyway, RabbitMQ, Keycloak (OAuth2 Resource Server),
  Testcontainers, Docker Compose, GitHub Actions

## Uruchomienie

Do uruchomienia potrzebny jest działający Docker. Aplikacja startuje razem z bazą PostgreSQL
w kontenerze (Testcontainers). W IntelliJ uruchom klasę `TestTicketFlowApplication`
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

Tylko szybkie testy, bez Dockera (na razie żadnych nie ma):

```bash
./mvnw test
```

> Projekt jest na wczesnym etapie rozwoju.
