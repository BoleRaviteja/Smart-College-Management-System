# Smart College Management System

A browser-based college management project with five integrated technologies.

## Components

- `public-site/`: HTML, CSS and Vanilla JavaScript public college website
- `frontend/`: React and Vite authenticated dashboard
- `services/node-api/`: Node.js and Express API gateway, authentication and JSON data storage
- `services/flask-service/`: Python and Flask attendance and examination service
- `services/spring-service/`: Java 21 and Spring Boot faculty, department and course service
- `data/college.json`: Shared fictional seed data

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Admin | admin@northbridge.edu | Admin@123 |
| Faculty | faculty@northbridge.edu | Faculty@123 |
| Student | student@northbridge.edu | Student@123 |

## Run locally on Windows

Start Node.js on port 3000:

```powershell
cd "d:\Smart College Management System\services\node-api"
npm install
npm start
```

Start Flask on port 5000:

```powershell
cd "d:\Smart College Management System"
py -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r services\flask-service\requirements.txt
python services\flask-service\app.py
```

Start Spring Boot on port 8080:

```powershell
cd "d:\Smart College Management System\services\spring-service"
mvn spring-boot:run
```

Start React on port 5173:

```powershell
cd "d:\Smart College Management System\frontend"
npm install
npm run dev -- --port 5173
```

Start the public website on port 8097:

```powershell
cd "d:\Smart College Management System"
py -m http.server 8097 --directory public-site
```

Open:

- React dashboard: http://localhost:5173
- Public website: http://localhost:8097
- Node API: http://localhost:3000/api/health
- Flask API: http://localhost:5000/api/health
- Spring API: http://localhost:8080/api/health

Set `NODE_API_URL` for Flask and Spring when running them as separate services. The default is `http://localhost:3000`.
