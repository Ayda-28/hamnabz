**English** | [فارسی](README.fa.md)

---

# Hamnabz | هم‌نبض

[![CI](https://github.com/Ayda-28/hamnabz/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Ayda-28/hamnabz/actions/workflows/ci.yml)

An online appointment booking system for cardiologists (pilot city: Isfahan).
A Software Engineering course project.

Patients find a cardiologist, see their available time slots and book an appointment. Doctors and secretaries manage working hours, and the system administrator reviews doctors' registration requests.

## Features (v1.0.0)

- **Patient:** sign up and log in, search doctors, view free slots, book and cancel appointments (up to 24 hours before), record medical information, revoke a doctor's access, notifications
- **Doctor:** registration request, working hours and appointments, records of related patients, visits and prescriptions, secretary management
- **Secretary:** schedule and appointments of their own doctor, with no access to medical information
- **Administrator:** approve, reject and deactivate doctor accounts

## Technologies

Java 17, Spring Boot 3.5 (Web, Security, Data JPA, Validation), Hibernate, MySQL 8, Flyway, JWT, JUnit 5 / Mockito / MockMvc, HTML/CSS/JavaScript, Python (Requests + Pytest for API tests), Maven (the Maven Wrapper is included in the project).

## Prerequisites

- **JDK 17 or later** (recommended: Eclipse Temurin 17)
- **MySQL Server 8.x** (and MySQL Workbench to inspect the tables; optional)
- **Git**
- **IntelliJ IDEA** (the Community edition is enough) or any Java IDE
- **Python 3** (only for running the automated API tests; optional)
- A separate Maven installation is not needed (`mvnw` is included in the project).

## Step-by-step setup

**1. Get the project**

```bash
git clone https://github.com/Ayda-28/hamnabz
cd hamnabz
git checkout main
```

**2. Prepare MySQL**

The MySQL service must be running (on Windows: Services, `MySQL80`, status Running). The application no longer creates the database or users itself. Run the following commands once as the `root` user (in MySQL Workbench or with `mysql -u root -p`), replacing `...` with passwords of your choice:

```sql
CREATE DATABASE hamnabz CHARACTER SET utf8mb4;
CREATE USER 'hamnabz_migrator'@'localhost' IDENTIFIED BY '...';
CREATE USER 'hamnabz_app'@'localhost' IDENTIFIED BY '...';
GRANT ALL ON hamnabz.* TO 'hamnabz_migrator'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON hamnabz.* TO 'hamnabz_app'@'localhost';
```

Two separate users are used to keep privileges minimal:

- User `hamnabz_migrator`: used only by Flyway (creating and changing tables and triggers).
- User `hamnabz_app`: the application connects to the database with this user at runtime. It can access data only, not change the schema.

The `audit_logs` table is made immutable at the database level by migration `V7` (triggers on `UPDATE` and `DELETE`). Therefore the `GRANT` above for `hamnabz_app` is the usual set of privileges and needs no exception for this table; any `UPDATE` or `DELETE` on it is rejected with an error.

> If running `V7` fails with an error like `You do not have the SUPER privilege and binary logging is enabled` (error 1419), run the following command once as `root` (for a local development system only) and start the application again: `SET GLOBAL log_bin_trust_function_creators = 1;`

**3. Create your personal configuration file**

In the `src/main/resources` folder, copy the file `application-example.properties` and name the copy `application-local.properties`. The database URL is already in that file and usually needs no change. Just fill in the passwords and the following values:

```properties
# Application user (the hamnabz_app user you created in step 2)
spring.datasource.username=hamnabz_app
spring.datasource.password=hamnabz_app-password

# Migration user for Flyway (the hamnabz_migrator user)
spring.flyway.user=hamnabz_migrator
spring.flyway.password=hamnabz_migrator-password

# System administrator account
admin.username=admin
admin.password=any-admin-password

# At least 32 English characters
jwt.secret=a-long-arbitrary-text-of-at-least-32-characters

# Allowed frontend origins (comma-separated if there is more than one)
app.cors.allowed-origins=http://localhost:8080
```

To run the Postman collection, make `admin.username` and `admin.password` match the credentials in the "Login - admin" request of the collection (or change that request to match your values).

**Generating `jwt.secret` from the terminal:** the value is used as plain text, so any random English string of at least 32 characters is enough.

```powershell
# Windows (PowerShell)
$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Fill($b); [Convert]::ToBase64String($b)
```

```bash
# Linux / macOS
openssl rand -base64 48
```

Put the output after `jwt.secret=` without spaces or quotation marks. After changing it, restart the application (previous tokens become invalid and you have to log in again).

**CORS configuration:** `app.cors.allowed-origins` lists the frontend origins allowed to call the backend from a browser. The default is `http://localhost:8080`. If you run the frontend on a different host or port, replace it with the frontend's exact origin (including `http://` or `https://` and the port, if any). For multiple origins, separate them with commas and do not add spaces.

> The file `application-local.properties` is in `.gitignore` and must **never** be committed (it contains your passwords). Do not put database passwords, the admin password or `jwt.secret` in `application.properties`, `application-example.properties` or any other file that gets committed. The example file must contain only empty values or placeholders.

> The values `admin.username`, `admin.password` and `jwt.secret`, as well as the passwords of both database users, are mandatory; the application will not start without them. If you see an `Access denied` error for `hamnabz_app` or `hamnabz_migrator`, check the passwords and the `GRANT` statements from step 2. If `jwt.secret` is empty or shorter than 32 characters, token creation fails and login fails for all users.

**4. Run**

- In IntelliJ: open `DemoApplication.java` and click the green ▶ button.

- Or in the terminal:

| Operating system | Command |
| --- | --- |
| Windows | `.\mvnw.cmd spring-boot:run` |
| Linux and macOS | `./mvnw spring-boot:run` |

In the log you should see that all migrations in the `db/migration` folder ran successfully, and finally `Started DemoApplication`.

**5. Open the website**

Open a browser and go to:

```
http://localhost:8080/frontend/index.html
```

Be sure to open it from this exact address (not from Live Server or directly from the file), because the frontend sends `/api` requests to the same server.

## Demo accounts

> Demo accounts are for local use only and are deactivated under the `prod` profile.

The password of **all** demo users is: `Demo@12345`

| Role | Username | Notes |
|---|---|---|
| Patient | National ID `1234567891` (Reza), `2345678003` (Fatemeh), `3456789009` (Amir); or phone number `09130000021` with the same password | Reza has several appointments and medical information |
| Doctor (approved) | `dr.rahimi`, `dr.karimi`, `dr.ahmadi` | |
| Doctor (pending approval) | `dr.pending` | For demonstrating the administrator's requests page |
| Secretary | `sec.zahra` (Dr. Rahimi), `sec.narges` (Dr. Karimi) | Part of the sample data (migration `V2`); they log in with the same demo password |
| System administrator | The value of `admin.username` | With the password you set in `admin.password` (created by the application) |

> **Secretaries:** secretary accounts come from the sample data, and each is linked only to their own doctor. To log in, select the "Secretary" role and sign in with the username above and the demo password.

Demo appointments are shifted 30 days into the future by migration `V9` so that they can be booked. If the dates ever become outdated, drop the database and create it again.

### Dropping the database and running again

Since the application no longer creates the database itself, you must do this as `root`:

1. Drop and recreate the database:

```sql
DROP DATABASE hamnabz;
CREATE DATABASE hamnabz CHARACTER SET utf8mb4;
```

2. Run the application again so that Flyway applies all migrations starting from `V1`.

The privileges of `hamnabz_app` and `hamnabz_migrator` on `hamnabz.*` are not lost when the database is dropped, so you do not need to run the `GRANT` statements again.

## API documentation (Swagger)

While the application is running:

- UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI file (JSON): `http://localhost:8080/v3/api-docs`

To save the JSON to `docs/api/openapi.json` (in PowerShell use `curl.exe`, because `curl` is an alias for Invoke-WebRequest):

```powershell
curl.exe -s http://localhost:8080/v3/api-docs -o docs/api/openapi.json
```

To test protected endpoints, first get a token from `/api/auth/login`, then click Authorize and enter the token **without** the word `Bearer`.

## Deploying to a server

Set `SPRING_PROFILES_ACTIVE=prod`. This disables Swagger and deactivates the demo accounts. Use a separate, empty database and also set:

- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
- `SPRING_FLYWAY_USER`, `SPRING_FLYWAY_PASSWORD`
- `ADMIN_USERNAME`, `ADMIN_PASSWORD` (a strong password; the admin account is created on first run)
- `JWT_SECRET` (random, at least 32 characters)
- `APP_CORS_ALLOWED_ORIGINS` (the HTTPS address of the site)

## Tests and code coverage report

```bash
.\mvnw.cmd test      # unit tests (JUnit 5 / Mockito); SpringBootTest tests need MySQL and the local configuration
.\mvnw.cmd verify    # tests + JaCoCo coverage report
```

- The code coverage report is generated at `target/site/jacoco/index.html` after `./mvnw verify` (NFR-35).
- Automated API tests (Python): run the application, then:

```bash
pip install -r tests/api/requirements.txt
# Optional: for admin-specific tests
#   set ADMIN_USERNAME and ADMIN_PASSWORD to admin.username and admin.password
pytest tests/api -v
```

## Continuous integration (CI)

The file `.github/workflows/ci.yml` runs on every push and pull request to the `develop` and `main` branches: it starts a `mysql:8` service and JDK 17, runs `./mvnw verify`, builds and starts the application, waits until it is ready (a `curl` loop on `/api/public/doctors`), and finally runs `pytest tests/api`. The JaCoCo report is stored as an artifact.

The application also reads its settings from environment variables (Spring maps them automatically to the corresponding properties):

| Environment variable | Property |
| --- | --- |
| `SPRING_DATASOURCE_URL` / `_USERNAME` / `_PASSWORD` | `spring.datasource.*` |
| `SPRING_FLYWAY_USER` / `SPRING_FLYWAY_PASSWORD` | `spring.flyway.user` / `.password` |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin.username` / `admin.password` |
| `JWT_SECRET` (at least 32 characters) | `jwt.secret` |

## Frontend

- The frontend files are located **only** in `src/main/resources/static/frontend`, and this is the version served by Spring.
- The backend communication layer is in `js/core/api.js` and must be loaded on every page after `config.js` and before `storage.js`.
- The login token is kept in `sessionStorage` and is cleared on logout.
- After any change to the frontend files, restart the application (the files are served from `target/classes`) and refresh the browser with Ctrl+Shift+R.
- All pages (patient, doctor, secretary and administrator) work through the API and no data is stored in the browser; the only thing in `sessionStorage` is the login token.