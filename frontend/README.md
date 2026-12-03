# CodeJudge Frontend

React 19 + Vite 8 + Tailwind CSS v4 frontend for the CodeJudge platform (Problems, Timed Labs, Monaco Coding Workspace, Submissions, Leaderboard, Instructor Studio, and Plagiarism/Integrity Dashboard).

## Scripts

```bash
npm install
npm run dev      # Start Vite dev server on http://localhost:5173
npm run lint     # Run oxlint across src/ and tests/
npm test         # Run Node unit/contract tests (tests/*.test.mjs)
npm run build    # Build production bundle into dist/
```

## Environment Variables

See `.env.example`:
- `VITE_API_BASE_URL` — Backend origin (default `http://localhost:8080`, set to `""` when proxied behind Nginx `/api/`).
- `VITE_DEMO_MODE` — Set to `'true'` to enable offline mock fallbacks when the backend is unreachable.

## Production Container Serving

- `Dockerfile` builds a multi-stage `nginxinc/nginx-unprivileged:1.27-alpine` image listening on port `8080`.
- `nginx.conf` proxies `/api/` and disables `proxy_buffering` only on `/api/submissions/*/stream` SSE routes, while `nginx-security-headers.conf` (`/etc/nginx/snippets/security-headers.conf`) preserves CSP and security headers across `server`, `/assets/`, and `/` location blocks.
