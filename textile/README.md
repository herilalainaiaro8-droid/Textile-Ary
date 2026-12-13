# Textile SIO — Spring Boot + Angular

```
textile/
├── demo/       Backend Spring Boot 4 / Java 21 / MariaDB (API REST, port 8080)
└── frontend/   Frontend Angular 20 (port 4200)
```

## Prérequis
Java 21, MariaDB démarré (base `textile`), Node.js 20.19+ / 22.12+ / 24 et npm.

Renseigne les identifiants MariaDB via les variables d'environnement `DB_USERNAME` et
`DB_PASSWORD` avant de lancer le backend :

```bash
export DB_USERNAME=mon_utilisateur
export DB_PASSWORD=mon_mot_de_passe
```

## Lancement

### 1. Backend (terminal 1)
```bash
cd demo
./mvnw spring-boot:run          # Windows : mvnw.cmd spring-boot:run
```

### 2. Frontend (terminal 2)
```bash
cd frontend
npm install                     # une seule fois
npm start                       # = ng serve, avec proxy /api -> http://localhost:8080
```
Ouvrir http://localhost:4200

Comptes de démo : `admin/admin123`, `manager/manager123`, `operator/operator123`, `user/user123`.

## Build de production du frontend
```bash
cd frontend
npm run build                   # sortie : dist/frontend/browser
```
Le dossier généré doit être servi sur la même origine que l'API (reverse proxy `/api` -> Spring Boot),
ou copié dans `demo/src/main/resources/static/` pour être servi par Spring Boot directement.
