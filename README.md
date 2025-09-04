
# 🏨 Hotel Reservation System

An end-to-end **Hotel Reservation Platform** built with **Spring Boot**, **Angular**, and **PostgreSQL**.
Users can browse hotels/rooms, check availability, make bookings, pay via **Stripe**, and download **PDF invoices**. Admins manage hotels, rooms, and reservations.

---

## Features

* 🔐 JWT authentication & role-based authorization (Admin/User)
* 🏨 Hotel & room CRUD
* 📅 Real-time availability & conflict checks
* 💳 Stripe PaymentIntent integration
* 📄 Automatic PDF invoicing after successful payment

---

## Tech Stack

**Frontend:** Angular, Angular Material, TypeScript
**Backend:** Java, Spring Boot, Spring Security, Spring Data JPA (Hibernate)
**Database:** PostgreSQL • **Payments:** Stripe • **Auth:** JWT • **PDF:** PDFBox/OpenPDF

---

## Project Structure

```
otelrezervasyon/
├── backend/      # Spring Boot API, security, business logic
├── frontend/     # Angular UI (components, services)
└── docs/         # Extra docs (optional)
```

---

## Quickstart

### 1) Clone

```bash
git clone https://github.com/your-username/otelrezervasyon.git
cd otelrezervasyon
```

### 2) Database (Docker)

```bash
cat > docker-compose.yml <<'YAML'
version: "3.9"
services:
  db:
    image: postgres:14
    environment:
      POSTGRES_DB: hotel
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports: ["5432:5432"]
    volumes: [pgdata:/var/lib/postgresql/data]
volumes: { pgdata: {} }
YAML

docker compose up -d
```

### 3) Backend

Create `backend/src/main/resources/application.yml`:

```yaml
server:
  port: 8080
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/hotel
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    open-in-view: false
jwt:
  secret: change-me-please
  expiration: 86400000
stripe:
  secret-key: sk_test_xxx
```

Run:

```bash
cd backend
./mvnw spring-boot:run
```

### 4) Frontend

Set `frontend/src/environments/environment.ts`:

```ts
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api',
  stripePublicKey: 'pk_test_xxx'
};
```

Run:

```bash
cd ../frontend
npm install
ng serve --open
```

---

## Environment Variables

* **Backend:** `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`, `STRIPE_SECRET_KEY`
* **Frontend:** `apiBaseUrl`, `stripePublicKey`

> Don’t commit secrets—use env vars for CI/CD & production.

---

## 📄 License

This project is released under the **MIT License**. See the `LICENSE` file for details.

---

## ✍️ Author

**MKaaNa** (repository owner)
