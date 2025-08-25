# eVote Frontend (React + Vite)

## Setup
1. Install dependencies:
```bash
npm install
```

2. Run dev server:
```bash
npm run dev
```

The dev server runs on http://localhost:3000 and proxies API calls to http://localhost:8080 (see vite.config.js).

## Notes
- The frontend expects the backend to live at http://localhost:8080.
- Login stores JWT in `localStorage` under `evote_token` and attaches it to API requests.
- Simple UI with login/register, voting, admin panel, and results.
