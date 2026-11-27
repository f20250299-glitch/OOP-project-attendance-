# AI Chat History

## Chat 1 - Original desktop request

**User request:** Build an OOP-focused University Attendance Management System as a Java Swing desktop app with CSV storage, QR attendance, teacher roll call, reports and clean class structure.

**Assistant direction:** Planned a layered Swing implementation with models, CSV repositories, services and views. No files were committed for this direction.

**Status:** Superseded by the next user request.

## Chat 2 - Current web request

**User request:** Replace the desktop idea with a modern Java 21 Vaadin Flow + Spring Boot web application. Constraints: exact listed dependencies, CSV-only storage, secure password handling, single instance, timezone control, QR rotation with grace, safe-skip/recovery formulas, 14-day locks with admin override, audit trail, dashboards with SaaS-style visuals, JSON-free Java SVG charts, no hand-written CSS/JS/HTML files, staged implementation and a stop after UI review.

**Assistant decisions:**

- Used Spring Boot only as runtime/DI/configuration; no Spring Security, JPA or SQL.
- Built the domain foundation first: enums, `User` hierarchy, typed models, exceptions and utilities.
- Implemented CSV repositories over a shared `DataStore` with read/write locks, atomic temp moves and first-run seeding.
- Centralised domain rules in services so UI views stay thin.
- Added JUnit tests for the numeric and storage invariants before UI work.
- Added Vaadin route guards with `@PublicRoute` and `@RoleAllowed`.
- Implemented reusable UI components and Java-generated SVG charts using Vaadin `Html` with a custom Jsoup safelist.
- Added `Theme` for palette tokens and Java-emitted `localStorage` persistence; `LoginView` emits its shake animation as a Java `<style>` string.
- Implemented the app shell, login flow, forced admin password change and role-specific views.

## Chat 3 - Progress summary

**User request:** “What did we do so far?”

**Assistant response:** Summarised completed domain/repository/service layers, passing tests, current Stage 4 UI work, compile blockers and the remaining next steps.

## Chat 4 - Continuation

**User request:** “Continue if you have next steps, or stop and ask for clarification if you are unsure how to proceed.”

**Assistant actions:**

- Fixed Vaadin 25 API differences (`com.vaadin.flow.component.Html`, `VaadinService.addUIInitListener`, `PasswordField` package, `VaadinIcon.QRCODE`, flex-wrap styling).
- Completed all reusable components and SVG charts.
- Added `LoginView`, `RootView`, `ChangePasswordView`, `MainLayout` and `RouteGuard` password-change enforcement.
- Added student, teacher and admin dashboards plus mark, live QR, roll call, watchlist, users, courses, settings and reports screens.
- Added `README.md` and this history file.
- Reran compile, tests and package.
- Smoke-tested `java -jar`, found Vaadin dev-mode dependency missing, added optional `vaadin-dev`, and documented `-Pproduction` for executable jars.
- Smoke-tested both `mvn spring-boot:run` and the production jar; both opened their HTTP port successfully.

## Chat 5 - Local UI review

**User request:** “run the server, i want to see software at localhost” and then “what's the login details”.

**Assistant actions:**

- Started the app on `http://localhost:8080` with `DATA_DIR=C:\Users\Devyansh\Documents\OOp\data`.
- Provided demo credentials: `admin` / `admin123`, `teacher1` / `teacher123` and `student1` / `student123`.
- Noted that the seeded admin must change the password on first login.

## Chat 6 - Functional completion

**User request:** “UI looks good, now make it fully functional”.

**Assistant actions:**

- Audited the application for unfinished routes, hardcoded behaviour, permission gaps and write races.
- Stopped the running server before changing source files.
- Made CSV writes atomic for read-modify-write updates and switched repository identity handling to stable row IDs and composite enrollment keys.
- Reworked `AttendanceService` and `SessionService` for duplicate-safe QR marking, QR link validation, token grace windows, leave workflows, corrections and course ownership checks.
- Reworked `AuthContext` and `RouteGuard` so stale sessions, inactive users and forced password changes resolve safely.
- Added `AdminService` with user, course, enrollment, settings, password reset, archive and audit workflows.
- Implemented admin user/course CRUD, settings validation, audit log, search links, alerts and role-specific navigation.
- Implemented teacher roll-call and live QR refinements, student dashboard query support and pasteable QR link handling.
- Added leave management, attendance correction and session calendar views.
- Expanded report exports to audit, leave, session and per-student CSV files.
- Fixed review findings: mutable CSV update rows, temporary password visibility, empty SVG charts, duplicate course codes, enrollment validation and stale authenticated actor reads in teacher views.
- Added tests for mutable atomic CSV updates and admin service validation/password behaviour.
- Reran tests, package and production package, then smoke-tested the production jar with `/actuator/health` returning `UP`.
- Updated `README.md` for the new routes, features and verification status.

## Current stopping point

Functional implementation and verification are complete. The app should be running locally at `http://localhost:8080` for final review.
