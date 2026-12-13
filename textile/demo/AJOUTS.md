# Projet 2 – Textile : ce qui a été ajouté

Application : Spring Boot 4 / Java 21 / MariaDB. Lancement : `./mvnw spring-boot:run`
(comptes de démo : admin/admin123, manager/manager123, operator/operator123, user/user123).

## Ce qui manquait par rapport au cahier des charges (et qui est maintenant fait)

| Cahier des charges | Ajout |
|---|---|
| Ligne de commande : prix unitaire, quantité produite | Champs `prixUnitaire` (figé à la commande) et `quantiteProduite` (répartie à la fin de la finition) ; montant total |
| `GET /api/orders/{id}/production` | Ajouté |
| Modifier une commande / interdire la modif. d'une commande livrée | `PUT /api/orders/{id}` (`UpdateOrderRequest`), `POST /api/orders/{id}/cancel` |
| Date prévisionnelle de livraison, durée prévue / réelle | Calculées (`DeliveryForecast`), exposées dans `OrderResponse` |
| Commandes susceptibles d'être livrées en retard | `GET /api/orders/at-risk`, section dashboard + page Retards |
| Étapes bloquées si la précédente n'est pas terminée | Étapes 2–4 créées `BLOQUEE`, débloquées automatiquement |
| Signaler les incohérences de quantité | `alertes` (pertes par étape, manque final) + `ecartQuantite` par étape |
| Contrôle qualité : non conforme = pas de livraison | Remarques enregistrées ; reprise de production (`POST /api/orders/{id}/production/rework`) |
| Spring Security multi-rôles | Comptes en base (`AppUser`, BCrypt) au lieu de la mémoire ; CRUD utilisateurs `/api/admin/users` et `/web/admin/users` (ADMIN) ; 401 sur l'API |
| Recherche / filtres / pagination / tri | + filtres `livraisonDu` / `livraisonAu`, tri et filtres côté web ; tri invalide -> 400 |
| Gestion d'erreurs | + JSON illisible, enum/date invalide, tri invalide -> 400 |
| Interface Thymeleaf | Pages `/web/orders/delayed`, `/web/quality`, `/web/deliveries`, statistiques enrichies, détail de commande complet |
| Tests | 30 tests unitaires (workflow, quantités, qualité, livraison, délais, utilisateurs) |

## Données existantes
`ddl-auto=update` ajoute les nouvelles colonnes/tables au démarrage. Les anciennes lignes sans prix figé retombent sur le prix du catalogue.

## Migration du frontend : Thymeleaf -> Angular
- Le frontend est maintenant dans `../frontend` (Angular 20, composants standalone, Bootstrap 5 + `style.css` d'origine).
- Supprimés : `controller/web/*`, `templates/*`, `static/css`, dépendances Thymeleaf. Le backend est une API REST pure.
- Ajouts backend : `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout` (session JSON/cookie, remplace le formulaire de login),
  `GET /api/orders/quality-queue|delivery-queue|delivered|responsables` (données qui n'existaient que côté Thymeleaf),
  CORS pour `http://localhost:4200`, handler 401 pour `AuthenticationException`.
- HTTP Basic reste actif pour `/api-tester.html`.
