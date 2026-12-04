# Chapitre 2 — Architecture interne de Spring Security

## 2.1. Architecture des filtres
Spring Security s'appuie sur une chaîne de filtres Servlet :
- **DelegatingFilterProxy** : Pont entre le conteneur Servlet (Tomcat) et le contexte Spring. Il délègue l'appel au bean Spring de type Filter.
- **FilterChainProxy** : Bean Spring central de Spring Security. Il sélectionne le `SecurityFilterChain` approprié en fonction de la requête entrante.
- **SecurityFilterChain** : Contient la liste ordonnée des filtres à appliquer pour une requête donnée.
- **BasicAuthenticationFilter** : Traite les requêtes avec un header `Authorization: Basic ...`.
- **UsernamePasswordAuthenticationFilter** : Traite les soumissions de formulaire (POST /login) pour Form Login.
- **ExceptionTranslationFilter** : Capture les exceptions de sécurité (ex: `AccessDeniedException`, `AuthenticationException`) et redirige vers les gestionnaires adéquats (401 ou 403).
- **AuthorizationFilter** : Dernier filtre de la chaîne, il vérifie si l'utilisateur authentifié possède les droits requis pour l'URL demandée.

## 2.2. Architecture de l'authentification
- **Authentication** : Interface représentant l'utilisateur authentifié (principal, credentials, authorities).
- **AuthenticationManager** : Interface principale d'authentification.
- **ProviderManager** : Implémentation par défaut qui délègue à une liste d'`AuthenticationProvider`.
- **AuthenticationProvider** : Interface pour un mécanisme d'authentification spécifique.
- **DaoAuthenticationProvider** : Provider par défaut qui utilise un `UserDetailsService` et un `PasswordEncoder` pour valider les identifiants.
- **UserDetailsService** : Interface chargeant les données de l'utilisateur (retourne un `UserDetails`).
- **UserDetails** : Représente l'utilisateur (username, password, authorities, statut du compte).
- **PasswordEncoder** : Interface pour hacher et vérifier les mots de passe.
- **SecurityContextHolder** : Stocke le contexte de sécurité (le `SecurityContext` contenant l'`Authentication`) pour le thread courant.

*Flux* : Requête -> Filtre d'authentification -> AuthenticationManager -> ProviderManager -> DaoAuthenticationProvider -> UserDetailsService -> PasswordEncoder -> Succès : injection dans SecurityContextHolder.

## 2.3. Gestion des rôles et authorities
- **Role** : Autorité grossière (ex: `ROLE_ADMIN`).
- **GrantedAuthority** : Interface représentant une autorité.
- **Préfixe `ROLE_`** : Spring Security utilise ce préfixe par convention. `hasRole("ADMIN")` vérifie en interne `hasAuthority("ROLE_ADMIN")`.
- **`hasRole()` vs `hasAuthority()`** : `hasRole` ajoute automatiquement le préfixe `ROLE_` s'il n'est pas présent, tandis que `hasAuthority` exige la correspondance exacte.
- **Mapping EventPro** : `ADMIN` -> `ROLE_ADMIN`, `ORGANISATEUR` -> `ROLE_ORGANISATEUR`, etc.

## 2.4. Évolution de la configuration Spring Security
- **Ancienne approche (`WebSecurityConfigurerAdapter`)** : Héritage de la classe et surcharge de la méthode `configure(HttpSecurity)`. Dépréciée depuis Spring Security 5.7 et supprimée dans la 6.0.
- **Approche moderne** : Déclaration d'un bean `SecurityFilterChain` avec le DSL Lambda.
  ```java
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
      http
          .authorizeHttpRequests(auth -> auth
              .requestMatchers("/api/v1/events/**").permitAll()
              .anyRequest().authenticated()
          )
          .httpBasic(Customizer.withDefaults());
      return http.build();
  }