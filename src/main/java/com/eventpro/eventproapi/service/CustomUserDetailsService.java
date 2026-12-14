package com.eventpro.eventproapi.service;

import com.eventpro.eventproapi.entity.User;
import com.eventpro.eventproapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service("customUserDetailsService")
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println(">>> loadUserByUsername appelé avec : [" + username + "]");

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> {
                    System.out.println(">>> UTILISATEUR NON TROUVÉ : " + username);
                    return new UsernameNotFoundException("User not found: " + username);
                });

        System.out.println(">>> Password en base : [" + user.getPassword() + "]");
        System.out.println(">>> Longueur : " + user.getPassword().length());

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_CLIENT")
                .build();
    }
}