# Architecture

Browser → Nginx → React public/dashboard frontend.

- `/api/*` routes to Node.js, which owns authentication and JSON persistence.
- `/attendance/*` routes to Flask. Flask validates attendance/results and persists shared records through Node.js.
- `/academic/*` routes to Spring Boot. Spring validates and manages faculty, departments and courses through Node.js.

No SQL or NoSQL database is used. The Node.js service owns and persists the shared JSON data file.
