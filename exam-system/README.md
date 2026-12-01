# Online Examination and Quiz Management System
Spring Boot 3 · Java 17 · MySQL · JPA/Hibernate · Spring Security + JWT · HTML/CSS/JS

## Run
1. Install Java 17+, Maven, MySQL. Edit DB username/password in `src/main/resources/application.properties` (database `examdb` is auto-created).
2. `mvn spring-boot:run`
3. Open http://localhost:8080
4. Admin login: `admin@exam.com` / `admin123`. Students register on the login page.

## Flow
Admin: create exam -> add questions (Questions button) -> students attempt -> view results.
Student: register/login -> start exam (timed, auto-submit at 0) -> auto-evaluated result -> history & leaderboard.

## REST API (send `Authorization: Bearer <token>`)
| Method | Path | Role |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | public |
| GET | /api/exams, /api/categories | any |
| POST/DELETE | /api/admin/categories[/{id}] | admin |
| POST/DELETE | /api/admin/exams[/{id}] | admin |
| GET/POST | /api/admin/exams/{id}/questions | admin |
| PUT/DELETE | /api/admin/questions/{id} | admin |
| GET | /api/admin/results | admin |
| POST | /api/attempts/start/{examId}, /api/attempts/{id}/submit | user |
| GET | /api/attempts/my, /api/attempts/leaderboard/{examId} | user |

Layers: Controller -> Service -> Repository -> JPA/Hibernate -> MySQL.
