# Generate Excel Using Java

A Spring Boot REST API that generates `.xlsx` reports from country data and exposes public and authenticated endpoints. It includes JWT authentication, Google and GitHub OAuth2 login support, PostgreSQL integration, Apache POI Excel generation, Docker support, and a Gradle CI workflow.

## Features

- Generate Excel reports containing country data
- Export a single country or the complete country dataset
- Base64-encode generated Excel files in API responses
- JWT-based authentication
- Google and GitHub OAuth2 login
- PostgreSQL-backed user storage
- Docker and GitHub Actions support

## Technology Stack

- Java 17
- Spring Boot 3.5
- Spring Security and OAuth2
- Spring Data JPA
- PostgreSQL
- Apache POI
- JJWT
- Gradle
- Docker

## API Base URL

The configured server URL is:

```text
http://localhost:9009/api/v1
```

## Endpoints

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/public/health` | Public | Health check |
| `GET` | `/public/country` | Public | Get all countries |
| `POST` | `/auth/sign` | Public | Register a user |
| `POST` | `/auth/login` | Public | Authenticate and receive a JWT |
| `GET` | `/admin/country` | Authenticated | Get all countries |
| `GET` | `/admin/country/{countryId}` | Authenticated | Get a country by numeric ID |
| `GET` | `/admin/export` | Authenticated | Export all countries as a Base64-encoded `.xlsx` file |
| `GET` | `/admin/export/{countryCode}` | Authenticated | Export one country by code |

Send the JWT as a bearer token for authenticated endpoints:

```text
Authorization: Bearer <jwt>
```

### Authentication Examples

Register a user:

```bash
curl -X POST "http://localhost:9009/api/v1/auth/sign" \
  -H "Content-Type: application/json" \
  -d '{"username":"example@example.com","password":"password"}'
```

Log in:

```bash
curl -X POST "http://localhost:9009/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"example@example.com","password":"password"}'
```

The login response contains `jwt` and `userId`.

Export a report:

```bash
curl "http://localhost:9009/api/v1/admin/export" \
  -H "Authorization: Bearer <jwt>"
```

The export response includes the `.xlsx` extension and a Base64-encoded `stream`.

## Prerequisites

- Java 17
- PostgreSQL
- Docker, if running the application as a container

## PostgreSQL Setup

Create or start a PostgreSQL database matching `src/main/resources/application.properties`:

```text
Database: postgres
Username: postgres
Password: root
Port: 5432
```

You can start PostgreSQL with Docker:

```bash
docker run --name excel-postgres \
  -e POSTGRES_DB=postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=root \
  -p 5432:5432 \
  -d postgres:16
```

The application uses `spring.jpa.hibernate.ddl-auto=create`, so Hibernate recreates the schema when the application starts.

## Configuration

Update `src/main/resources/application.properties` before running locally.

For production or shared environments, use environment variables or an external configuration source instead of committing database passwords, JWT secrets, or OAuth2 credentials.

Google and GitHub OAuth2 client credentials in `src/main/resources/application.yml` must be replaced with real credentials. OAuth2 registration URLs are:

- `/oauth2/authorization/google`
- `/oauth2/authorization/github`

These paths must be opened under the `/api/v1` context path.

## Run Locally

```bash
./gradlew bootRun
```

The application will be available at `http://localhost:9009/api/v1`.

Run the test suite:

```bash
./gradlew test
```

Build the executable JAR:

```bash
./gradlew clean bootJar
```

The JAR is written to `build/libs/spring-boot-excel-auth-image.jar`.

## Run with Docker

Build the JAR and Docker image:

```bash
./gradlew clean bootJar
docker build -t spring-boot-excel-auth-image .
```

Run the container:

```bash
docker run --name excel-api \
  -p 9009:9009 \
  spring-boot-excel-auth-image
```

If PostgreSQL also runs in Docker, configure the application datasource with the PostgreSQL container hostname instead of `localhost`.

## Excel Export Behavior

Reports are generated with Apache POI and currently written to:

```text
E:\tmp\
```

Update `ExcelService` to use an appropriate path for the host operating system or replace this fixed path with configuration such as a Spring property.
