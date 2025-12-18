# IS Client (Vue 3)

Simple frontend for the Information System backend.

Run locally:

1. Install dependencies

```bash
cd client
npm install
```

2. Start dev server

```bash
npm run dev
```


The app expects the backend at `http://localhost:8080` by default. You can change it via `.env` (Vite loads it automatically):

```
cp .env.example .env
```

Then edit `VITE_API_BASE`, `VITE_API_USER`, `VITE_API_PASS` as needed.

Optional environment variables for development convenience (.env or shell):

- `VITE_API_USER` and `VITE_API_PASS` — if set, the client will attach a Basic Authorization header to requests.
- `VITE_API_BASE` — base URL for API, also used by Vite proxy.

Notes:
- The UI is minimal but now supports: list with page/size controls, create/edit modal with coordinates and two addresses, delete, client-side filter, and SSE subscription to `/organizations/events`.
- If the backend requires Basic Auth and you prefer not to use `VITE_API_USER`/`VITE_API_PASS`, configure a Vite proxy that injects auth headers, or login in the browser when prompted.
 
Authentication in the client:
- You can now login from the app: open `/login`, enter user and password. Credentials are stored in localStorage and a Basic Authorization header is attached to axios requests.
- To pre-fill credentials for dev, you may still use `VITE_API_USER` and `VITE_API_PASS`.
- SSE caveat: EventSource does not support custom Authorization headers. For development the Vite proxy or browser Basic prompt works. For production you should prefer cookie-based auth or WebSocket which supports headers.
