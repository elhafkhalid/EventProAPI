//package com.ex.eventpro_api.config;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    // 1. On déclare le PasswordEncoder (BCrypt) - Jour 3.3
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    // 2. On configure la chaîne de filtres - Jour 3.1
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                // Désactiver CSRF (car API REST stateless sans cookie - Jour 3.4)
//                // Justification : Basic Auth n'utilise pas de cookie, donc le navigateur
//                // n'envoie pas d'identifiants automatiquement lors d'une attaque cross-site.
//                .csrf(csrf -> csrf.disable())
//
//                // Configurer les sessions en STATELESS (pas de session HTTP - Jour 3.5)
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//
//                // Configurer les autorisations (on le fera en détail à l'étape 4.5)
//                .authorizeHttpRequests(auth -> auth
//                        .anyRequest().authenticated() // Pour l'instant, tout nécessite une authentification
//                )
//
//                // Activer HTTP Basic avec le realm EventPro - Jour 3.2
//                .httpBasic(basic -> basic.realmName("EventPro"));
//
//        return http.build();
//    }
//}