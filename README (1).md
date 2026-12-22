# ERP System — Backend

A reactive REST API backend for an ERP platform, built with **Java 17**, **Spring Boot 3**, **Spring WebFlux**, and **PostgreSQL**. The application brings operational workflows—including patient management, appointments, consultations, therapies, follow-ups, medicines, payments, and reporting—into one backend.

> **Repository:** `erp-system-backend`  
> **Application name:** `erp-systems`

## What this project does

The backend exposes versioned REST endpoints for the main workflows of an ERP application.

### Core modules

| Module | Capabilities |
|---|---|
| Authentication | Authentication endpoints, JWT utilities, and Google OAuth2 client integration |
| Users & access control | User management, roles, permissions, and status management |
| Patients & case sheets | Patient records and case-sheet management |
| Appointments | Appointment creation and management |
| Doctors | Doctor records and availability management |
| Consultations | Consultation workflow management |
| Therapies | Therapy records, assignments, and therapy-session status |
| Follow-ups | Follow-up records and status updates |
| Packages | Package management |
| Medicine management | Medicine catalogue, purchases, inventory, issues, and reports |
| Payments & finance | Payment and revenue endpoints |
| Payroll & incentives | Payroll, incentive configuration, and incentive approvals |
| Dashboard & analytics | Dashboard, analytics, and daily reports |
| Tasks & notifications | Task tracking and notification endpoints |
| Website enquiries | Website appointment-enquiry submission and management |
| Social submissions | Social submission workflow management |

## Technology stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.2.5
- **API:** Spring WebFlux (reactive REST)
- **Database:** PostgreSQL
- **Data access:** Spring Data R2DBC
- **Security:** Spring Security, JWT, OAuth2 Client
- **Email:** Spring Boot Mail
- **Templating:** Apache Velocity
- **Object mapping:** MapStruct
- **Boilerplate reduction:** Lombok
- **Build:** Maven
- **API testing:** Postman collections included in the repository
- **Containerization:** Docker

## Architecture

The codebase is organized by responsibility:

```text
src/main/java/com/erp/system/
├── common/          # Shared utilities and support classes
├── config/          # Application, database, security and serialization config
├── constants/       # Application constants and message keys
├── controller/      # REST API controllers
├── exception/       # Exception handling
├── mapper/          # DTO/entity mapping
├── payload/         # Request and response models
├── persistence/
│   ├── entity/      # Database entities
│   ├── repository/  # Reactive repositories
│   └── custom/      # Custom persistence operations
└── service/         # Business logic, grouped by domain
```

The application follows a controller–service–persistence separation. Controllers expose HTTP endpoints, services coordinate business rules, and repositories handle database access through R2DBC.

## Getting started

### Prerequisites

- JDK 17 or later
- Maven 3.9+ (or use the included Maven Wrapper)
- PostgreSQL
- Git

### 1. Clone the repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd erp-system-backend
```

### 2. Configure environment variables

The application reads its database and integration settings from environment variables. Set the following values in your local environment or deployment platform:

| Variable | Purpose | Example |
|---|---|---|
| `PORT` | HTTP server port | `8084` |
| `SPRING_R2DBC_URL` | PostgreSQL R2DBC connection URL | `r2dbc:postgresql://localhost:5432/erp-system` |
| `SPRING_R2DBC_USERNAME` | Database username | `postgres` |
| `SPRING_R2DBC_PASSWORD` | Database password | Set your local password |
| `GOOGLE_CLIENT_ID` | Google OAuth2 client ID | From Google Cloud Console |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 client secret | From Google Cloud Console |
| `SPRING_MAIL_HOST` | SMTP host | `smtp.gmail.com` |
| `SPRING_MAIL_PORT` | SMTP port | `587` |
| `SPRING_MAIL_USERNAME` | SMTP account username | Your configured sender |
| `SPRING_MAIL_PASSWORD` | SMTP/app password | Set a secure app password |
| `APP_BASE_URL` | Frontend base URL | Your frontend URL |
| `OAUTH2_REDIRECT_URI` | Frontend OAuth2 callback URL | Your frontend callback URL |
| `SPRING_SQL_INIT_MODE` | Spring SQL initialization mode | `never` |

Do not commit real credentials, tokens, database passwords, or private keys. Keep secrets in environment variables or your hosting provider's secret manager.

### 3. Prepare the database

Create a PostgreSQL database and configure the R2DBC connection variables above.

SQL resources are available under:

```text
src/main/resources/Tables/
src/main/resources/UpdateTables/
src/main/resources/DropTables/
```

Review the SQL scripts and run the appropriate schema/setup scripts for your environment. The default SQL initialization mode is `never`, so do not assume the schema will be created automatically at startup.

### 4. Run the application

Using the Maven Wrapper:

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Or using Maven:

```bash
mvn spring-boot:run
```

The configured default application port is **8084**. It can be overridden with `PORT`.

### 5. Build the application

```bash
./mvnw clean package
```

Run the generated JAR:

```bash
java -jar target/system-0.0.1-SNAPSHOT.jar
```

## API overview

The API uses the `/api/v1` namespace. Controller route groups include:

```text
/api/v1/auth
/api/v1/users
/api/v1/patients
/api/v1/doctors
/api/v1/appointments
/api/v1/consultations
/api/v1/case-sheets
/api/v1/follow-ups
/api/v1/therapies
/api/v1/therapy-sessions
/api/v1/packages
/api/v1/medicines
/api/v1/payments
/api/v1/revenue
/api/v1/dashboard
/api/v1/analytics
/api/v1/daily-reports
/api/v1/tasks
```

Additional controller groups cover medicine inventory, purchases, issues and reports; role permissions; payroll; incentives; notifications; social submissions; and website appointment enquiries.

For exact request bodies, parameters, and example calls, import the Postman collections supplied in the repository into Postman. Endpoint details may evolve as the application changes.

## API testing with Postman

Postman collections are included at the repository root and under `src/main/resources/postman/`.

To get started:

1. Open Postman.
2. Select **Import**.
3. Import the relevant `.postman_collection.json` file.
4. Configure the collection variables and local/deployed API base URL.
5. Authenticate where required, then run the requests.

## Docker

A `Dockerfile` is included for container builds. Build the image from the repository root:

```bash
docker build -t erp-system-backend .
```

Run it with the required configuration supplied as environment variables:

```bash
docker run --rm -p 10000:10000 \
  -e PORT=10000 \
  -e SPRING_R2DBC_URL="r2dbc:postgresql://<HOST>:5432/<DATABASE>" \
  -e SPRING_R2DBC_USERNAME="<DB_USERNAME>" \
  -e SPRING_R2DBC_PASSWORD="<DB_PASSWORD>" \
  erp-system-backend
```

Provide the OAuth2 and SMTP variables as needed for the integrations you enable. Never place production secrets directly in the Dockerfile or source control.

## Configuration notes

- The application uses reactive WebFlux and R2DBC rather than the traditional blocking Spring MVC/JPA data-access stack.
- Google OAuth2 and SMTP settings are configured through environment variables.
- The frontend base URL and OAuth2 redirect URI are configurable.
- Database schema scripts are maintained in the resources directory; review them before applying changes to an existing database.

## Engineering highlights

- Domain-oriented organization of controllers and services.
- Reactive API and database access with Spring WebFlux and R2DBC.
- JWT-based security utilities and OAuth2 client integration.
- Separation of request/response payloads, mapping, business services, and persistence.
- Postman collections to support API exploration and testing.
- Dockerfile for container-based deployment.

## Future improvements

Potential areas to extend the project include:

- Automated integration tests for critical business workflows.
- OpenAPI/Swagger API documentation.
- Centralized observability with structured logs, metrics, and tracing.
- CI pipeline for build and test validation.
- Database migration/versioning strategy.

## Contributing

1. Create a feature branch.
2. Keep changes scoped to the relevant domain module.
3. Add or update tests for changed behavior.
4. Verify the Maven build.
5. Open a pull request with a clear summary and testing notes.

## Author

**Sudhiksha A**  
Java Full Stack Developer

- GitHub: [Sudhi3030](https://github.com/Sudhi3030)
- Portfolio: [sudhiksha-portfolio.vercel.app](https://sudhiksha-portfolio.vercel.app)

---

*This README describes the backend code and configuration present in this repository. Update the repository URL, deployment URL, and any environment-specific values before publishing.*
