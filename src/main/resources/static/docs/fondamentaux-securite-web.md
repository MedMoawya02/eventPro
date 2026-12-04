# Chapitre 1 — Fondamentaux de la sécurité Web

## 1.1. Authentification et autorisation

**Authentification (AuthN)** : Processus consistant à vérifier l'identité d'une entité (utilisateur, service) qui cherche à accéder au système. Elle répond à la question « Qui êtes-vous ? ».
**Autorisation (AuthZ)** : Processus qui détermine les actions qu'une entité authentifiée est autorisée à effectuer sur des ressources spécifiques. Elle répond à la question « Que pouvez-vous faire ? ».

*Différence* : L'authentification contrôle l'entrée (porte d'entrée), l'autorisation contrôle les actions à l'intérieur (règles internes). L'authentification précède toujours l'autorisation.

### HTTP 401 vs HTTP 403
- **401 Unauthorized** : Problème d'**authentification**. Le client n'est pas authentifié ou les identifiants fournis sont invalides. Le serveur invite le client à s'authentifier (via le header `WWW-Authenticate`).
- **403 Forbidden** : Problème d'**autorisation**. Le client est authentifié avec succès, mais ses droits sont insuffisants pour accéder à la ressource demandée.

### Rôles, permissions et authorities
- **Authorities** : Terme générique pour tout droit accordé (ex: `READ_PRIVILEGES`).
- **Rôles** : Groupes grossiers d'autorisations (ex: `ROLE_ADMIN`). Sous Spring Security, ils sont préfixés par `ROLE_`.
- **Permissions** : Droits fins décrivant une action précise (ex: `EVENT_CREATE`).

### Principe du moindre privilège
Chaque utilisateur ou processus ne doit disposer que des droits strictement nécessaires pour accomplir sa tâche, et rien de plus. Cela limite la surface d'attaque et réduit l'impact en cas de compromission.

## 1.2. Principales attaques Web

| Attaque | Principe | Exemple EventPro | Protection |
|---------|----------|------------------|------------|
| **Brute Force** | Essais automatisés de mots de passe | Tentative sur `/api/v1/auth/login` | MFA, Rate Limiting, Captcha |
| **XSS** | Injection de script côté client | Commentaire malveillant volant le cookie | Échappement HTML, CSP |
| **CSRF** | Forcer un utilisateur connecté à exécuter une action | Image cachée appelant `DELETE /api/v1/events/1` | Token CSRF, attribut SameSite |
| **Session Fixation** | Forcer un ID de session connu | Lien avec `?jsessionid=XYZ` | Régénération de l'ID après login |
| **Session Hijacking** | Vol de l'ID de session | Sniffing sur Wi-Fi public | HTTPS, cookies Secure/HttpOnly |
| **BOLA (IDOR)** | Absence de vérification d'appartenance | `GET /api/v1/reservations/999` pour voir la résa d'autrui | Vérification de l'autorisation au niveau objet |

## 1.3. Sécurité des communications

- **HTTPS / TLS** : HTTPS est du HTTP encapsulé dans une couche de chiffrement TLS (Transport Layer Security). TLS assure la poignée de main (handshake) avec certificat, puis chiffre les échanges via une clé de session symétrique.
- **Confidentialité, Intégrité, Authenticité** :
    - *Confidentialité* : Personne d'autre que le destinataire ne peut lire le message.
    - *Intégrité* : Le message ne peut pas être altéré en transit.
    - *Authenticité* : Le serveur est bien celui qu'il prétend être.
- **HSTS** (HTTP Strict Transport Security) : Force le navigateur à utiliser exclusivement HTTPS pour un domaine donné, empêchant les attaques de type SSL Stripping.
- **Pourquoi HTTPS est indispensable pour HTTP Basic** : HTTP Basic transmet `username:password` encodé en Base64 (qui est un encodage réversible, PAS un chiffrement). Sans HTTPS, ces identifiants circulent en clair sur le réseau et sont triviaux à intercepter.

## 1.4. Sécurité des API REST

- **Pourquoi le frontend ne peut pas assurer la sécurité** : Le code frontend s'exécute dans le navigateur, un environnement contrôlé par l'utilisateur. Les contrôles (masquage de boutons, validation JS) sont contournables en utilisant Postman, cURL ou la console développeur. La sécurité doit être enforced côté backend.
- **Risques avec Postman/cURL** : Permettent de forger n'importe quelle requête (bypass des validations front, modification d'ID, ajout de champs non prévus comme `isAdmin: true`).
- **OWASP API Security Top 10 (2023)** :
    1. BOLA (Broken Object Level Authorization)
    2. Broken Authentication
    3. Broken Object Property Level Authorization
    4. Unrestricted Resource Consumption
    5. Broken Function Level Authorization
    6. Unrestricted Access to Sensitive Business Flows
    7. SSRF
    8. Security Misconfiguration
    9. Improper Inventory Management
    10. Unsafe Consumption of APIs
- **Defense in Depth (Défense en profondeur)** : Superposition de plusieurs couches de sécurité indépendantes (validation, autorisation, chiffrement, rate limiting) pour qu'aucune faille unique ne compromette l'ensemble du système.