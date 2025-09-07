# Hotel Reservation API

Spring Boot backend for a hotel reservation system.

## Stack
Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL

## What it does
- Registration and login with JWT, admin and user roles
- Room management (admin)
- Reservations: create, view, update, cancel

PDF invoice generation exists as a service class but is not exposed through an endpoint yet. Payment is not part of this repository.

## Running it
Set `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET` (at least 32 characters), then run `./mvnw spring-boot:run`.
