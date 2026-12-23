# 6. Frontend Modules (React)

**Stack:** React 19 + Vite, React Router, Axios, Context API for the logged-in user. The Vite dev server forwards `/api` to the gateway (`http://localhost:8080`).

**Login handling:** the JWT is never stored in `localStorage`. It lives in an **HttpOnly cookie** that the browser sends automatically. On page load the app calls `GET /api/auth/me` to find out who is logged in.

| Module / page | Route | Roles | Main features |
|---|---|---|---|
| Login | `/login` | Public | Email + password, validation, error messages |
| Student registration | `/register` | Public | Profile + account form with full validation (roll number, email, CGPA 0-10, backlogs, year, password rules) |
| Student dashboard | `/dashboard` | S | Profile summary and verification status, eligible drives with **Apply**, my applications with status, notifications |
| My profile | `/profile` | S | Edit profile (warning that academic changes need re-verification) |
| Staff dashboard | `/dashboard` | A F | Counts: students, pending verifications, open drives, applications, placed |
| Students and verification | `/students` | A F | Search and filter by branch and status; verify or reject with remarks; Admin can delete |
| Companies | `/companies` | A (F, S view) | Add, edit, delete companies |
| Placement drives | `/drives` | A (F, S view) | Create and edit drives with eligibility rules, open or close them |
| Applications management | `/applications` | A F | Applicants of a drive; shortlist, select or reject with remarks |
| Reports | `/reports` | A F | Placement %, highest and average package, by branch and by company |
| User accounts | `/users` | A | Create FACULTY or ADMIN accounts, delete accounts |

**Shared pieces:**
- Navigation bar that shows only the pages the role may use
- Protected routes (redirect to login; "not allowed" page for the wrong role)
- Loading and error messages (401 → login page, 403 → message, 503 → "service unavailable, try again")

**Testing:** form validation tests with Vitest + React Testing Library (login, registration, drive form).
