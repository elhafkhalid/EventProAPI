package com.ex.eventpro_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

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

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 👇 LA MATRICE ADAPTÉE À TES ENDPOINTS 👇
                .authorizeHttpRequests(auth -> auth
                        // 1. Consultation publique (Anonyme)
                        // Note: adapte "/api/events/**" si tes endpoints sont différents
                        .requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()

                        // 2. Gestion des événements (ORGANISATEUR ou ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/events").hasAnyRole("ORGANISATEUR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/events/**").hasAnyRole("ORGANISATEUR", "ADMIN")

                        // 3. Réservations (CLIENT ou ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/reservations").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reservations/**").hasAnyRole("CLIENT", "ADMIN")

                        // 4. Paiements et Remboursements (CLIENT ou ADMIN)
                        .requestMatchers("/api/payments/**").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers("/api/refunds/**").hasAnyRole("CLIENT", "ADMIN")

                        // 5. Check-in (AGENT_CONTROLE ou ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/check-in").hasAnyRole("AGENT_CONTROLE", "ADMIN")

                        // 6. Administration (ADMIN uniquement)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // 7. Tout le reste (ex: /api/auth/me)
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> basic.realmName("EventPro"));

        return http.build();
    }
}