# 5.Approval-workflow-Springboot — ApprovalFlow Application

Full-stack approval workflow exercise with a Spring Boot + MongoDB backend (`src/`) and a React + Vite frontend (`frontend/`).

## Live URLs

- **Frontend (Vercel)**: https://approval-workflow-frontend-eosin.vercel.app
- **Backend API (Render)**: https://approval-workflow-app.onrender.com

## Project Structure

- [`frontend/`](./frontend/) — Stage 9 React 19 + Vite frontend for the Stage 5 HttpOnly-cookie + CSRF Approval Workflow API, with a Vercel serverless `/api/*` proxy (`api/proxy.js`) and SPA routing (`vercel.json`).
- [`src/`](./src/) — Spring Boot + MongoDB backend project.

## Frontend Quick Start

```bash
cd frontend
npm install
npm run dev
```

For full frontend details, environment configuration, and sample accounts, see [`frontend/README.md`](./frontend/README.md).
