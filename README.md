# EstateConnect

A full-stack real estate platform where users browse properties and send inquiries and feedback, and admins manage listings, users and analytics.

**Stack:** Java 17 · Spring Boot 3 · Spring Security · Spring Data JPA (Hibernate) · MySQL 8 · Angular 16 · TypeScript

## Features

- **Authentication and authorization:** stateless auth with signed JWTs (HS512), passwords hashed with BCrypt, role-based access control (`ADMIN` / `USER`) on both the API and Angular route guards
- **Google sign-in** through OAuth 2.0 / OpenID Connect
- **Password reset** using single-use, expiring tokens sent by email (Gmail SMTP), with a log fallback for local development
- **Property management:** admins add, edit and delete listings; users browse them
- **Search, filtering and pagination** built with JPA Specifications (keyword, field and date-range filters)
- **Inquiries and feedback:** users raise inquiries on properties and leave feedback; admins review and respond
- **AI feedback analysis:** each new feedback gets a sentiment score and theme tags from Google Gemini, with a keyword-based fallback when the API is unavailable
- **Excel export** of admin data with Apache POI
- **Admin dashboard** with summary statistics
- **Cross-cutting concerns:** global exception handling with custom exceptions, AOP-based request logging, and caching of property reads with Spring Cache

## Project structure

```
springapp/    Spring Boot REST API (controllers, services, repositories, security config)
angularapp/   Angular 16 frontend (components, services, guards, JWT interceptor)
```

## Running locally

**Requirements:** JDK 17, Maven, MySQL 8, Node 18, Angular CLI 16

1. **Configure the backend.** Set the environment variables listed in `.env.example`. At minimum:
   - `DB_USERNAME`, `DB_PASSWORD`: your local MySQL credentials. The `estateconnect` database is created automatically.
   - `JWT_SECRET`: any random string of 64 or more characters.

   Google sign-in, Gemini analysis and email are optional. The app runs without them.

2. **Start the backend** (http://localhost:8080):
   ```bash
   cd springapp
   ./mvnw spring-boot:run
   ```

3. **Start the frontend** (http://localhost:8081):
   ```bash
   cd angularapp
   npm install
   ng serve --port 8081
   ```
   The backend URL is set in `angularapp/src/app/shared/api.config.ts`.

## Team

Built by a team of 7 during a Java full-stack training programme. Repository maintained by Keshore T ([@Keshore333](https://github.com/Keshore333)).

**My contributions:** JWT authentication (token generation, validation filter, entry point), admin user management (add admin), add property, password reset (forgot and reset, backend and frontend), search and pagination utilities (`SearchSpecifications`, `PageRequests`), shared validation rules, login and home pages, and the Angular auth guard.
