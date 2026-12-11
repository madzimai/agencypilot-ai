
# AgencyPilot AI

A portfolio MVP for an AI-assisted marketing agency workspace. Built with React + Vite and Java 17 + Spring Boot.

## Features
- Agency dashboard with campaign overview and activity metrics
- AI social content draft generation (OpenAI Chat Completions API)
- Human approval workflow: approve, reject, and mark a draft published
- Demo fallback when no OpenAI key is configured
- Swagger/OpenAPI documentation and health endpoint

> This is a portfolio MVP. Campaigns and generated drafts are held in memory and reset when the backend restarts. Authentication, persistent database storage, real social publishing, Google Drive sync, and client-isolated memory are future milestones. The publish endpoint currently changes the draft status only; it does not publish to a social network.

## Run locally

### Backend (Java 17 + Maven)
```bash
cd backend
export OPENAI_API_KEY="your-api-key" # optional; without it the app returns a clearly labelled demo draft
mvn spring-boot:run
```
API: http://localhost:8080/api  
Swagger: http://localhost:8080/swagger-ui.html  
Health: http://localhost:8080/api/health

### Frontend (Node 20+)
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173. Set `VITE_API_URL` to your deployed API base plus `/api` when deploying.

## Deploy

### Backend on Render
1. Push this repository to GitHub.
2. In Render, create a **Web Service** from the repository.
3. Set **Root Directory** to `backend`.
4. Choose Docker runtime (Render detects `Dockerfile`).
5. Add environment variable `OPENAI_API_KEY` (optional for demo mode) and `OPENAI_MODEL` (default `gpt-4o-mini`).
6. Deploy. Confirm `https://YOUR-BACKEND.onrender.com/api/health` returns `{"status":"ok",...}`.

### Frontend on Vercel
1. Import the same GitHub repository into Vercel.
2. Set **Root Directory** to `frontend` and framework preset to Vite.
3. Add environment variable `VITE_API_URL=https://YOUR-BACKEND.onrender.com/api`.
4. Deploy.

For production, restrict CORS to the actual frontend domain, add authentication, move drafts/campaigns to PostgreSQL, and store API keys only as server-side environment variables.

