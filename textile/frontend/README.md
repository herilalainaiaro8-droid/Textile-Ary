# Frontend Textile-Ary (Angular 20)

```bash
npm install
npm start        # http://localhost:4200  (proxy /api -> http://localhost:8080, voir proxy.conf.json)
npm run build    # production -> dist/frontend/browser
```
Structure : `src/app/core` (modèles, services API, auth, intercepteur, guards), `src/app/shared` (pipes, pager),
`src/app/pages` (une page = un composant). Le backend Spring Boot doit tourner sur le port 8080.
