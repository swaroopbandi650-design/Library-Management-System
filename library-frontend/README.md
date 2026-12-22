# Library Management System — React Frontend

React 18 · Vite · Tailwind CSS 3 · React Router v6 · Axios

---

## Prerequisites
- Node.js 18+
- Spring Boot API running on http://localhost:8080

---

## Setup & Run

```bash
# 1. Install dependencies
npm install

# 2. Copy env file
copy .env.example .env

# 3. Start dev server
npm run dev
```

Open **http://localhost:5173** in your browser.

Default credentials: `admin` / `Admin@123`

---

## Environment Variables

| Variable       | Default                        | Description         |
|----------------|--------------------------------|---------------------|
| `VITE_API_URL` | `http://localhost:8080/api`    | Spring Boot API URL |

---

## Pages

| Page       | Route      | Description                                      |
|------------|------------|--------------------------------------------------|
| Login      | /login     | JWT login, stores token in localStorage          |
| Dashboard  | /          | Stats cards + recent issues table                |
| Books      | /books     | Search, Add, Edit, Delete books                  |
| Members    | /members   | Search, Add, Edit, Delete + issue history drawer |
| Issues     | /issues    | Issue books, return books, active issues table   |
| Overdue    | /overdue   | All overdue loans with fine calculation          |

---

## Folder Structure

```
src/
├── api/          axios.js, auth.js, books.js, members.js, issues.js, stats.js
├── components/   Layout, Sidebar, Modal, Badge, Spinner, EmptyState, ConfirmDialog, ProtectedRoute
├── context/      AuthContext, ToastContext
├── hooks/        useDebounce
└── pages/        Login, Dashboard, Books, Members, Issues, Overdue
```
