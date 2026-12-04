# Chapitre 6 — Form Login (Documentation)

## 3.6. Form Login
- **Principe** : Authentification basée sur une page web contenant un formulaire (username + password), soumise en POST.
- **DefaultLoginPageGeneratingFilter** : Filtre Spring Security qui génère automatiquement une page de login basique si aucune page personnalisée n'est définie.
- **UsernamePasswordAuthenticationFilter** : Intercepte le `POST /login`, extrait `username` et `password`, et délègue au `AuthenticationManager`.
- **AuthenticationManager et DaoAuthenticationProvider** : Valident les identifiants via le `UserDetailsService`.
- **Création du SecurityContext** : En cas de succès, le contexte est stocké dans la session HTTP via `HttpSessionSecurityContextRepository`.
- **Génération du cookie JSESSIONID** : Le serveur crée une session et renvoie le cookie au navigateur.
- **Gestion des erreurs** : Redirection vers `/login?error` si échec.
- **Redirections** :
    - `defaultSuccessUrl()` : Redirige après succès.
    - `failureUrl()` : Redirige après échec.
    - `successHandler()` / `failureHandler()` : Permettent une logique personnalisée.
- **Personnalisation** : `loginPage("/ma-page-login")` remplace la page par défaut.
- **CSRF** : Form Login nécessite l'activation de CSRF car il s'appuie sur les cookies de session.
- **LogoutFilter** : Gère la déconnexion, invalide la session et redirige.

## 3.7. Tableau comparatif : Basic Auth vs Form Login

| Critère | HTTP Basic | Form Login |
|---------|------------|------------|
| **Transmission** | Header `Authorization` (Base64) | Corps de la requête (formulaire POST) |
| **Authentification** | À chaque requête | Une seule fois (stockée en session) |
| **Sessions** | Stateless (recommandé) | Stateful (JSESSIONID) |
| **Stockage du contexte** | Non persistant | Session HTTP (`HttpSession`) |
| **Cookies** | Aucun | JSESSIONID |
| **CSRF** | Non applicable (si stateless) | Obligatoire |
| **Cas d'usage** | API REST, scripts, Postman | Applications Web traditionnelles |
| **Avantages** | Simple, standard, stateless | Expérience utilisateur (page de login), gestion session |
| **Limites** | Pas de déconnexion possible, identifiants à chaque requête | Vulnérable au CSRF, nécessite cookies |

## 3.8. Schémas explicatifs (Mermaid)

### Vérification des identifiants
```mermaid
sequenceDiagram
    participant Client
    participant AuthFilter
    participant AuthManager
    participant Provider
    participant UserDetailsService
    participant PasswordEncoder

    Client->>AuthFilter: POST /login (username, password)
    AuthFilter->>AuthManager: authenticate(token)
    AuthManager->>Provider: authenticate(token)
    Provider->>UserDetailsService: loadUserByUsername()
    UserDetailsService-->>Provider: UserDetails
    Provider->>PasswordEncoder: matches(raw, encoded)
    PasswordEncoder-->>Provider: true/false
    Provider-->>AuthManager: Authentication