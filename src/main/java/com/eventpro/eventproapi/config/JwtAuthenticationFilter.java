package com.eventpro.eventproapi.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader=request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 1. Pas de header Bearer → on laisse passer (les règles décideront)
        if(authHeader!=null|| !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }

        // 2.Extraire token
        jwt=authHeader.substring(7);

        try {
            // 3.extraire l'email
            userEmail=jwtUtil.extractUsername(jwt);
        }catch (Exception e) {
            // Token malformé / signature invalide → on laisse passer sans auth
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Si l'utilisateur n'est pas déjà authentifié dans ce contexte
        if(userEmail!=null&& SecurityContextHolder.getContext().getAuthentication()==null){
            UserDetails userDetails=userDetailsService.loadUserByUsername(userEmail);
            // 5. Valider le token (expiration)
            if (jwtUtil.isTokenValid(jwt)) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 6. Placer l'authentification dans le contexte
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 7. Continuer la chaîne
        filterChain.doFilter(request, response);

        }
    }

