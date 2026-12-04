# Chapitre 5 — CSRF, CORS et Gestion des Sessions

## 3.4 (suite). CORS (Cross-Origin Resource Sharing)
- **Same-Origin Policy (SOP)** : Politique de sécurité du navigateur qui bloque les requêtes vers une origine différente (protocole, domaine, port).
- **CORS** : Mécanisme permettant de relâcher la SOP pour des origines de confiance (ex: autoriser `http://localhost:4200` à appeler `http://localhost:8080`).
- **Preflight (OPTIONS)** : Avant une requête complexe (ex: PUT, headers personnalisés), le navigateur envoie une requête `OPTIONS` pour vérifier les permissions.
- **Headers CORS** : `Access-Control-Allow-Origin`, `Access-Control-Allow-Methods`, `Access-Control-Allow-Headers`, `Access-Control-Allow-Credentials`.
- **CorsConfigurationSource** : Bean Spring permettant de configurer finement ces règles.

## 3.5. Gestion des sessions
- **HttpSession et JSESSIONID** : Spring utilise un cookie `JSESSIONID` pour identifier la session côté serveur. Ce cookie est généré et renvoyé à chaque requête.
- **Attributs de sécurité des cookies** :
    - `HttpOnly` : Empêche l'accès au cookie via JavaScript (protection XSS).
    - `Secure` : Le cookie n'est envoyé que via HTTPS.
    - `SameSite` : (Strict/Lax/None) Contrôle si le cookie est envoyé lors de requêtes cross-site (protection CSRF).
- **Session Fixation** : Spring Security régénère par défaut l'ID de session après une authentification réussie pour contrer cette attaque.
- **Remember-Me** : Mécanisme de connexion persistante basé sur un cookie.
- **Logout** : Invalide la session côté serveur et supprime le cookie JSESSIONID.
- **STATEFUL vs STATELESS** :
    - *Stateful* : Le serveur garde l'état de la session (via JSESSIONID).
    - *Stateless* : Le serveur ne garde aucun état. Chaque requête contient les identifiants (HTTP Basic) ou un token (JWT).