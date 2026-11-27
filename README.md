# University Attendance Management

A Java 25 Vaadin Flow web application backed by Spring Boot for runtime, dependency injection and configuration. All data is stored in CSV files; there is no SQL database, Spring Security or JPA.

## Features

- Role-based sign-in for Admin, Teacher and Student with Vaadin-session authentication and route guards.
- Live QR attendance sessions with rotating tokens every 30 seconds and a five-second grace window.
- Six-digit fallback codes and keyboard-first roll call (`P`, `L`, `A`, `E`).
- Duplicate prevention on `(student_id, course_id, session_date)`.
- Safe-skip and recovery calculations, warning lists and chart dashboards.
- Authorised leave applications and cancellations for students, teachers and admins.
- Audited attendance corrections with reason capture and 14-day edit locks with admin override.
- Full account, enrollment, course, settings and audit administration.
- Role-scoped session calendar, search panels and alert summaries.
- Expanded CSV exports for audit, leave, sessions and per-student attendance.
- Light and dark themes persisted through an HttpOnly cookie with a synchronous Java restore and a `localStorage` fallback.
- Pure-Java SVG charts displayed with Vaadin `Html`; no chart add-on and no hand-written CSS/JS/HTML files.

## Technology

| Layer | Choice |
| --- | --- |
| Language | Java 25 (`maven.compiler.release=25`) |
| UI | Vaadin Flow `25.3.6` |
| Runtime | Spring Boot `4.1.3` |
| CSV | OpenCSV `5.12.0` |
| Passwords | jBCrypt `0.4` |
| QR | ZXing core + javase `3.5.4` |
| Tests | JUnit 5 via `spring-boot-starter-test` |

## Run locally

Maven is normally expected on `PATH`:

```powershell
mvn spring-boot:run
```

Open `http://localhost:8080`.

In this environment Maven was not on `PATH`, so the verified commands were:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
& 'C:\Users\Devyansh\AppData\Local\Temp\opencode\apache-maven-3.9.9\bin\mvn.cmd' spring-boot:run
```

The installed JDK is Java 25, which is also the project's compile and runtime target.

For a production jar:

```powershell
mvn -Pproduction package
java -jar target/attendance-management-1.0.0.jar
```

A jar built without `-Pproduction` still starts in Vaadin dev mode and needs `vaadin-dev` on the runtime classpath.

## Demo accounts

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Teacher | `teacher1` | `teacher123` |
| Student | `student1` | `student123` |

The admin account is seeded with `mustChangePassword=true`, so the first login opens the change-password screen. Change these passwords before using the app outside a demo.

## Environment variables

| Variable | Default | Purpose |
| --- | --- | --- |
| `PORT` | `8080` | HTTP port |
| `DATA_DIR` | `./data` | CSV storage directory |
| `APP_BASE_URL` | `http://localhost:8080` | Public base URL encoded in QR codes |
| `APP_TIMEZONE` | `Asia/Dubai` | Timezone for dates and QR sessions |
| `SESSION_COOKIE_SECURE` | `false` | Set to `true` when serving over HTTPS |

`application.properties` also supports Spring logging and cookie settings. Logging is written to `${DATA_DIR}/logs/application.log`.

Run exactly one application instance per `DATA_DIR`; `InstanceLock` rejects a second JVM sharing the same directory.

## Storage

CSV files are created in `DATA_DIR`:

- `users.csv`
- `courses.csv`
- `enrollments.csv`
- `sessions.csv`
- `attendance.csv`
- `leaves.csv`
- `audit.csv`
- `settings.csv`

`DataStore` keeps an in-memory cache, serialises writes with a `ReentrantReadWriteLock`, writes to a temporary file and moves it atomically. `BackupService` creates a daily backup and keeps the latest 14. `InstanceLock` prevents two JVMs from sharing the same `DATA_DIR`.

First-run seeding creates settings, 19 users, 5 courses, 75 enrollments and four weeks of weekday attendance records.

## Menu tree

```text
/login                         Public sign-in
/                              Redirects to role home or /login
/admin/dashboard               Admin overview and charts
/admin/users                   Account and course management
/admin/settings                Threshold, lock window and status rules
/admin/reports                 CSV exports and full ZIP backup
/admin/audit                   Audited actor actions and changes
/teacher/dashboard             Teacher overview
/teacher/live                  Start/stop QR session and live code
/teacher/roll-call             Keyboard-first roll call
/teacher/students              Student watchlist
/student/dashboard             Student overview
/mark                          Student QR/code mark screen
/leaves                        Student, teacher and admin leave management
/corrections                   Teacher and admin attendance corrections
/calendar                      Role-scoped session calendar
/change-password               Forced or manual password change
```

Every non-public route is annotated with `@RoleAllowed`; `RouteGuard` redirects anonymous users to `/login`, remembers the deep link and forwards it after sign-in. Users with `mustChangePassword=true` are confined to `/change-password`.

## Design notes

- `model`: abstract `User` with `Admin`, `Teacher` and `Student` subclasses; typed enums for roles, statuses and health.
- `repository`: generic `CsvRepository<T>` plus typed repositories and a shared `DataStore`.
- `service`: domain rules in `CalculatorService`, `LockRule`, `AuthService`, `AdminService`, `SessionService`, `AttendanceService`, `WarningService` and `ReportService`.
- `security`: annotation-driven route access and session-held authentication context.
- `ui/components`: reusable cards, badges, rings, dialogs, legends and empty states.
- `ui/charts`: Java-generated SVG strings with `<title>` tooltips and lightweight SVG animation.
- `Theme`: central palette, Lumo overrides and Java-emitted `localStorage` persistence. The login shake animation is emitted as a Java `<style>` string in `LoginView`.

## Tests

```powershell
mvn test
```

Current tests cover safe-skip/recovery maths, the 14-day lock rule, duplicate attendance uniqueness, CSV quote/comma round trips, reordered CSV headers, CSV formula injection escaping, mutable atomic CSV updates, leave record IDs, session expiry and uniqueness, auth auditing and admin validation rules.

## Verification status

- `mvn -DskipTests compile`: passing.
- `mvn test`: passing with 25/25 tests.
- `mvn package`: passing.
- `mvn -Pproduction -DskipTests package`: passing.
- `mvn spring-boot:run` startup smoke test: passing.
- Production jar startup smoke test on `PORT=8081` with a temporary `DATA_DIR`: passing; `/actuator/health` returned `{"status":"UP","storage":"UP"}`.
- No hand-written `.css`, `.js` or `.html` files were added.

## Publish online for free

The included `Dockerfile` builds the production jar with Java 25 and runs it with `DATA_DIR=/app/data`. Mount a volume at `/app/data` if you want CSV data to survive container restarts.

### Option A: Render free web service (quick demo)

1. Push this folder to a GitHub repository.
2. In `dashboard.render.com/register`, create a free account and choose **New > Web Service**.
3. Select the repository; Render detects the `Dockerfile`. Set instance type to **Free** and keep **1 instance**.
4. Add these environment variables:
   - `APP_BASE_URL=https://YOUR_SERVICE.onrender.com`
   - `APP_TIMEZONE=Asia/Dubai`
   - `SESSION_COOKIE_SECURE=true`
5. Deploy and open the `onrender.com` URL. Check `https://YOUR_SERVICE.onrender.com/actuator/health`.

Render's free plan has 512 MB RAM and 750 instance hours per workspace per month, gives a public URL with managed TLS, and sleeps after 15 minutes of inactivity. The first request after sleep takes about a minute. Free Render instances have no persistent disk, so CSV data can be lost on restart; use this only for a demo or backup/download data via **Admin > Reports**.

### Option B: Always-free VM with persistent storage (recommended for real use)

1. Create an Oracle Cloud Always Free ARM Ubuntu VM and open only the ports you need.
2. Install Docker, then run the image built from this repository:

```bash
docker build -t attendance-management .
mkdir -p /opt/attendance-data
docker run -d --name attendance --restart unless-stopped \
  -p 8080:8080 \
  -v /opt/attendance-data:/app/data \
  -e APP_BASE_URL=https://YOUR_PUBLIC_HOST \
  -e SESSION_COOKIE_SECURE=true \
  attendance-management
```

3. Put a free Cloudflare Tunnel or an Nginx reverse proxy with a free certificate in front of the VM so `APP_BASE_URL` uses HTTPS.
4. Back up `/opt/attendance-data` regularly.

This keeps CSV files on the VM's persistent storage and avoids the ephemeral-disk limitation of Render/Koyeb free dynos. Do not run more than one container against the same `/opt/attendance-data` directory.
"# OOP-project-attendance-" 
"# OOP-project-attendance-" 
