# CareerTrack source review

## Changes made in this prepared copy

- Externalized database credentials and server port; removed the committed `root/root` fallback password.
- Added a production profile bootstrap for the first administrator using `ADMIN_EMAIL` and `ADMIN_PASSWORD` environment variables.
- Disabled fictional demo-account and demo-record seeding when `SPRING_PROFILES_ACTIVE=prod`.
- Removed demo-password autofill from the production login page.
- Changed destructive actions and campus-drive application from GET to POST so Spring Security CSRF protection applies.
- Scoped skill, certification, preparation-session and notification updates/deletions to the signed-in student.
- Prevented create forms from binding a caller-supplied database ID.
- Added basic PDF signature validation and safer upload-directory creation.
- Added Docker and Render configuration, `.env.example`, `.dockerignore`, and updated Windows launcher and README.

## Validation performed in this environment

- Inspected the supplied ZIP and extracted 89 files.
- Checked all 23 Thymeleaf templates for balanced form tags.
- Checked destructive controller routes: delete and campus-drive apply routes now use POST.
- Checked that template delete/apply forms submit with POST and use Thymeleaf actions.
- Extracted inline JavaScript and ran `node --check` successfully on the extracted script.

## Validation not possible here

- Maven is not installed in this environment and external network access to Maven Central is unavailable. Therefore the Spring Boot project could not be compiled or started here.
- MySQL integration, real browser click-through, registration/login flows, file upload/download, and Render deployment have not been executed. Run the build and manual smoke tests described in README before using this with real student data.

## Deployment prerequisites

- A reachable MySQL 8 database (not included in the repository).
- Render or another Docker-capable host.
- Set `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_EMAIL`, and a strong `ADMIN_PASSWORD` (12+ characters).
- Attach persistent storage at `/var/data` for resume files, or change `UPLOAD_DIR` to a persistent volume path.

Spring Boot 2.7.18 is an older maintenance line. Plan an upgrade to a currently supported Spring Boot release before production use with real personal data.
