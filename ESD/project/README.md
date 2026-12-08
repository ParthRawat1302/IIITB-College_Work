# Academic ERP — Faculty Details Modify

A focused implementation of **Use Case 3.2: Faculty Details Modify** for the Academic ERP project. An administrator can update faculty profiles, photographs, employee IDs, and existing course assignments. Faculty users can manage permitted details on their own profiles and view their assigned courses, but cannot change course assignments.

## Features

- Google OAuth 2.0 sign-in with server-side identity and role resolution.
- Admin faculty search and profile selection.
- Role-aware profile editing and photograph upload.
- Admin-only course assignment and reassignment using existing courses.
- Timetable-overlap checks in both the interface and backend.
- Transactional database updates, optimistic version checks, and controlled API errors.
- Local filesystem photograph storage; the database stores a generated filename rather than image data.

## Roles and permissions

The backend matches the signed-in Google email to `employees.email`. An employee whose title is `ADMIN` (case-insensitive) is an Admin; other linked employees are Normal Users.

| Capability | Admin | Normal User |
|---|---:|---:|
| View own profile and assigned courses | Yes | Yes |
| Search and edit any faculty record | Yes | No |
| Edit permitted profile fields and photograph | Yes | Own record only |
| Change employee ID or title | Yes | No |
| Add, remove, or reassign courses | Yes | No; courses are view-only |
| Create employees or courses | Not included | Not included |

Authorization is enforced by the Spring Boot backend as well as by the React interface.

## Technology

- **Frontend:** React and Vite
- **Backend:** Java 17 and Spring Boot 3.3
- **Authentication:** Spring Security and Google OAuth 2.0
- **Database:** H2, running locally in file-backed mode
- **Photographs:** Local filesystem

## Architecture

```text
Browser (React / Vite :5173)
            |
            | HTTP requests with session
            v
Spring Boot REST API (:8080)
       |                |
       v                v
H2 database       Photo files
```

The backend resolves the caller, enforces ownership and role rules, validates updates, and persists the data. The database schema follows the supplied ERP model: faculty identity remains in `employees`, and the existing `faculty_courses` table maps faculty to courses. No separate Faculty table is introduced.

### Course assignments and timetable conflicts

Only an Admin can change course assignments. The service validates that selected courses exist and are active, rejects duplicate selections, and checks their schedules for overlaps. Two schedules conflict when they fall on the same day and their time intervals overlap. The backend repeats the check even if the UI has already detected it.

Assignments are stored in `faculty_courses`; `courses.faculty` is synchronized to preserve the existing one-primary-faculty model. Employee-ID foreign keys use `ON UPDATE CASCADE` so linked rows remain consistent when an Admin changes an ID.

### Photograph handling

Supported uploads are JPG, PNG, and WEBP, up to 5 MB. Files are stored under `backend/uploads/faculty-photos`; only the generated filename is saved in `employees.photograph_path`. A replacement image is removed from disk only after the profile update succeeds.

## Project layout

```text
backend/
  src/main/java/       REST API, services, security, entities and repositories
  src/main/resources/  application configuration and SQL schema/seed data
frontend/
  src/                 React application and API client
  package.json         Frontend scripts and dependencies
build_project_report.py  Report-generation script
```

Key files:

- `backend/src/main/java/edu/academicerp/faculty/controller/FacultyController.java` — REST endpoints.
- `backend/src/main/java/edu/academicerp/faculty/service/FacultyService.java` — access checks, validation, and transactional updates.
- `backend/src/main/java/edu/academicerp/faculty/service/PhotoStorageService.java` — photo validation and storage.
- `backend/src/main/resources/schema.sql` — database tables, constraints, and indexes.
- `backend/src/main/resources/data.sql` — demonstration data.
- `frontend/src/App.jsx` — main user interface.
- `frontend/src/api.js` — frontend API calls.

## Requirements

- Java 17 or newer
- Maven
- Node.js and npm
- A Google OAuth 2.0 Web application client

## Configure Google OAuth

1. In Google Cloud Console, configure the OAuth consent screen and create a **Web application** OAuth client.
2. Add this authorized redirect URI to the client:

   ```text
   http://localhost:8080/login/oauth2/code/google
   ```

3. Create `backend/oauth-credentials.yml` with your own client credentials:

   ```yaml
   spring:
     security:
       oauth2:
         client:
           registration:
             google:
               client-id: YOUR_GOOGLE_CLIENT_ID
               client-secret: YOUR_GOOGLE_CLIENT_SECRET
               scope:
                 - openid
                 - profile
                 - email
   ```

   Replace both placeholders with values from Google Cloud Console. This credentials file is excluded by `.gitignore`; never commit it.

4. Ensure the Google account you use has a matching `employees.email` record in the database. The sample records are defined in `backend/src/main/resources/data.sql`.

## Run locally

Start the backend from the project root:

```powershell
cd backend
mvn spring-boot:run
```

In a second terminal, start the frontend:

```powershell
cd frontend
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173) and select **Sign in with Google**. The backend listens on port `8080`. Its H2 database is file-backed under `backend/data/`, relative to the backend working directory. SQL schema and seed scripts run during startup.

## Verification

Run the backend tests:

```powershell
cd backend
mvn test
```

Build the frontend for production:

```powershell
cd frontend
npm run build
```

## Data and security notes

- Do not commit `backend/oauth-credentials.yml`, `.env` files, local database files, uploaded photographs, or build outputs.
- Google sign-in authenticates the user; access to ERP records additionally requires a matching employee email.
- A Normal User can modify only their own record. Course assignment and reassignment are Admin-only.
- H2 and local photo storage are intended for this project setup; production deployment should use managed database and file-storage services.
