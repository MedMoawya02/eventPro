package com.eventpro.eventproapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class UserConfig {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("Admin@123"))
                .roles("ADMIN")
                .build();

        UserDetails organisateur = User.builder()
                .username("organisateur")
                .password(passwordEncoder.encode("Orga@123"))
                .roles("ORGANISATEUR")
                .build();

        UserDetails agent = User.builder()
                .username("agent")
                .password(passwordEncoder.encode("Agent@123"))
                .roles("AGENT_CONTROLE")
                .build();

        UserDetails client = User.builder()
                .username("client")
                .password(passwordEncoder.encode("Client@123"))
                .roles("CLIENT")
                .build();

        return new InMemoryUserDetailsManager(admin, organisateur, agent, client);
    }
}