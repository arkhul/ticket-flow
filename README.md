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

```bash
./mvnw spring-boot:run
```

Testy:

```bash
./mvnw test
```

> Projekt jest na wczesnym etapie rozwoju.
