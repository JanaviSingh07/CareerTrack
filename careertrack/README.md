# CareerTrack – Smart Campus Placement & Career Tracker

A full-stack Java/Spring Boot application for students to organize placement preparation and for placement administrators to manage campus recruitment activity.

## Features

### Student portal
- Student registration and sign-in
- Dashboard and profile management
- Job application tracking and status updates
- Interview scheduling and status tracking
- PDF resume upload, download and primary-resume selection
- Skills and certification records
- Preparation session logging and aptitude quizzes
- Placement-readiness score and recommendations
- Campus drive browsing and application tracking
- In-app notifications

### Admin portal
- Placement overview dashboard
- Student directory and student detail view
- Campus drive publishing and management
- Placement announcements

## Technology

- Java 8-compatible source (recommended runtime: Java 17)
- Spring Boot 2.7.18, Spring MVC, Spring Security
- Spring Data JPA / Hibernate
- MySQL 8
- Thymeleaf, Bootstrap and Chart.js
- Maven

## Project layout

```text
careertrack/
├── pom.xml
├── Dockerfile
├── render.yaml
├── .env.example
├── README.md
├── careertrack-app.html        # Standalone front-end demonstration; uses local/demo data
└── src/main/
    ├── java/com/careertrack/
    │   ├── config/
    │   ├── controller/
    │   ├── entity/
    │   ├── repository/
    │   └── service/
    └── resources/
        ├── application.properties
        ├── schema.sql
        ├── static/
        └── templates/
```

## Requirements

- JDK 17 (recommended)
- Maven 3.8+
- MySQL 8 database

## Run locally

1. Create a MySQL database:

   ```sql
   CREATE DATABASE careertrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Set environment variables in your terminal. Windows PowerShell example:

   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/careertrack_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your-local-mysql-password"
   ```

3. Start the application:

   ```bash
   mvn spring-boot:run
   ```

4. Open http://localhost:8080.

The default (non-`prod`) profile seeds fictional sample student/admin accounts and sample records for local demonstration. Do not use those demo accounts for a public deployment. The login page does not expose demo-password autofill.

Local-only demo sign-in (default profile): `student@careertrack.com` / `student123` and `admin@careertrack.com` / `admin123`. These are demonstration credentials only; the production profile does not create these accounts.

## Production deployment

The production profile intentionally does not load demo users or sample records. Configure these environment variables on the hosting provider:

| Variable | Required | Description |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Yes | Set to `prod` |
| `DB_URL` | Yes | JDBC URL for your managed MySQL database |
| `DB_USERNAME` | Yes | Database username |
| `DB_PASSWORD` | Yes | Database password |
| `ADMIN_EMAIL` | Yes | Initial administrator email |
| `ADMIN_PASSWORD` | Yes | Initial administrator password (at least 12 characters) |
| `UPLOAD_DIR` | Recommended | Persistent directory for uploaded resumes |
| `PORT` | Optional | Hosting platform port; defaults to 8080 |

On first production startup, CareerTrack creates the administrator account if it does not already exist. Keep the admin password private. Resume files are stored on disk; configure a persistent disk/volume at `UPLOAD_DIR` or use object storage before deploying to an ephemeral container platform. A normal container filesystem may be erased during redeploys.

`careertrack-app.html` is a separate standalone browser demo. It does not connect to the Spring Boot database or provide the same server-side authentication/persistence. Use the Spring Boot application for the full-stack version.

## Security and data notes

- Never commit `.env`, credentials, production database exports, or real uploaded resumes.
- Use HTTPS in production.
- Use a strong, unique administrator password.
- Configure a persistent storage volume for resume uploads.
- Review database backups and retention before using real student data.
- This project uses Spring Boot 2.7.x; plan an upgrade to a currently supported Spring Boot release before production use with real personal data.

## GitHub

```bash
git init
git add .
git status
git commit -m "Prepare CareerTrack for GitHub and deployment"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/careertrack.git
git push -u origin main
```

## License

No license is included yet. Add a license file only after choosing the terms under which you want others to use the project.
