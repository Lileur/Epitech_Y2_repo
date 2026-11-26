# SupportDesk - Routes

Réponses vérifiées avec `curl` sur l'app lancée en Docker.
Sans session, une route **user** ou **admin** renvoie `302 → /login`.

| Route | Accès | Paramètres | Description | Réponse |
|---|---|---|---|---|
| GET `/` | public | | Redirige vers `/login` | `302 → /login` |
| GET `/login` | public | | Affiche le formulaire de connexion | `200` |
| POST `/login` | public | `email`, `password` | Connecte l'utilisateur | succès `302 → /dashboard`, échec `302 → /login?error=1` |
| GET `/logout` | public | | Détruit la session | `302 → /login` |
| GET `/dashboard` | user | | Statistiques des tickets + 5 derniers tickets | `200` |
| GET `/tickets` | user | `view`, `status`, `priority`, `sort`, `dir` | Liste des tickets avec filtres et tri | `200` |
| POST `/tickets/search` | user | `search` | Recherche dans le titre et la description des tickets | `200` |
| GET `/tickets/:id` | user | `id` | Détail d'un ticket et ses commentaires | `200` ou `404` |
| GET `/tickets/:id/export` | user | `id` | Télécharge le ticket en fichier texte | `200` ou `404` |
| POST `/tickets/:id/comment` | user | `id`, `content` | Ajoute un commentaire au ticket | `302 → /tickets/:id` |
| GET `/profile` | user | | Affiche le profil | `200` |
| POST `/profile` | user | `display_name`, `theme` | Modifie le nom affiché et le thème | `302 → /profile` |
| GET `/kb/` | user | | Liste des articles de la base de connaissances | `200` (`/kb` sans slash : `301 → /kb/`) |
| GET `/kb/view` | user | `doc` | Affiche un article (nom du fichier dans `doc`) | `200` ou `404` |
| GET `/admin` | admin | | Liste des utilisateurs | `200`, `403` pour un user |
| POST `/admin/fetch` | admin | `url` | Le serveur télécharge l'URL donnée et affiche le contenu | `200`, `403` pour un user |
| GET `/metrics` | public | | Métriques au format Prometheus (voir plus bas) | `200` |

## Métriques (`GET /metrics`)

| Nom | Type | Labels |
|---|---|---|
| `http_requests_total` | counter | `method`, `route`, `status` |
| `auth_attempts_total` | counter | `result` (`success` / `failure`) |
| `http_request_duration_seconds` | histogram | `method`, `route`, `status` |

`route` est la route générique (`/tickets/:id`), `unmatched` pour une page inexistante, `static` pour un fichier statique.

## Endpoints critiques

| Route | Pourquoi |
|---|---|
| POST `/login` | Aucune limite de tentatives (brute force). Un échec renvoie `302`, pas `401` |
| GET `/tickets` | `status`, `priority` et `sort` sont collés dans la requête SQL (injection SQL) |
| POST `/tickets/search` | `search` est collé dans la requête SQL (injection SQL) |
| GET `/tickets/:id/export` | Aucune vérification du propriétaire : un user exporte le ticket d'un autre (IDOR) |
| GET `/kb/view` | `doc` est utilisé tel quel comme chemin de fichier (path traversal) |
| POST `/admin/fetch` | Le serveur appelle n'importe quelle URL (SSRF) |
| POST `/profile` | `display_name` est affiché sans échappement (XSS) |
| POST `/tickets/:id/comment` | `content` est affiché sans échappement (XSS) |
