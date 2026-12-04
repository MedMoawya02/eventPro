
---

# 📄 L3 — `docs/security/04-basic-authentication.md`

```markdown
# Chapitre 4 — HTTP Basic Authentication

## 3.1. Configuration moderne de Spring Security
- `SecurityFilterChain` : Point d'entrée de la configuration.
- `HttpSecurity` : Objet de construction de la sécurité HTTP.
- `authorizeHttpRequests()` : Définit les règles d'accès.
- `requestMatchers()` : Cible des URLs spécifiques.
- `csrf()` : Active/désactive la protection CSRF.
- `cors()` : Active/désactive la configuration CORS.
- `sessionManagement()` : Gère la politique de session (ex: STATELESS).
- `httpBasic()` : Active l'authentification HTTP Basic.
- `exceptionHandling()` : Personnalise la gestion des erreurs (401/403).

## 3.2. HTTP Basic Authentication
- **Définition** : Mécanisme défini par la RFC 7617. Le client envoie ses identifiants dans le header `Authorization: Basic <base64(username:password)>`.
- **Encodage Base64** : C'est un encodage, pas un chiffrement. Il est trivialement réversible. `admin:Admin@123` devient `YWRtaW46QWRtaW5AMTIz`.
- **BasicAuthenticationFilter** : Filtre Spring Security qui intercepte ce header, décode le Base64, et délègue l'authentification au `AuthenticationManager`.
- **Challenge `WWW-Authenticate`** : Si l'authentification échoue ou est absente, le serveur répond avec un code 401 et le header `WWW-Authenticate: Basic realm="EventPro"`.
- **Importance de HTTPS** : Indispensable car le Base64 ne protège pas les identifiants en transit.

## 3.3. Gestion des mots de passe
- **PasswordEncoder** : Interface Spring Security.
- **BCryptPasswordEncoder** : Utilise l'algorithme BCrypt (salage automatique + facteur de coût).
- **Salage (Salting)** : Ajout de données aléatoires avant hachage pour empêcher les attaques par table de hachage (Rainbow Tables).
- **Facteur de coût** : Ralentit volontairement le hachage pour contrer le brute force.
- **Comparaison** : MD5/SHA-256 sont obsolètes (trop rapides). BCrypt et Argon2 sont recommandés.
- **DelegatingPasswordEncoder** : Permet de stocker le préfixe de l'algorithme (ex: `{bcrypt}$2a$10$...`).

## 3.4. CSRF et CORS (Partie CSRF)
- **CSRF** : Un attaquant force le navigateur d'une victime à exécuter une requête non désirée sur EventPro.
- **CsrfFilter** : Filtre Spring qui vérifie la présence d'un token CSRF sur les requêtes mutatives (POST, PUT, DELETE).
- **Synchronizer Token Pattern** : Le serveur génère un token unique par session, le client le renvoie dans le header ou le corps.
- **Désactivation pour API REST stateless** : Puisque HTTP Basic ne s'appuie pas sur des cookies de session, l'attaque CSRF est inopérante. On désactive donc CSRF pour l'API (`http.csrf(csrf -> csrf.disable())`).