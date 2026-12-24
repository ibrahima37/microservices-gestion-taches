package magestion.tache.tacheservice.gestionTache.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/categories", "/api/categories/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/categories", "/api/categories/**").hasAuthority("CREER_CATEGORIES")
                        .requestMatchers(HttpMethod.PUT, "/api/categories", "/api/categories/**").hasAuthority("MODIFIER_CATEGORIES")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories", "/api/categories/**").hasAuthority("SUPPRIMER_CATEGORIES")

                        .requestMatchers(HttpMethod.GET, "/api/taches/personne/**").hasAuthority("VOIR_MES_TACHES")

                        // Voir TOUTES les tâches : SUPER_ADMIN et ADMIN seulement
                        .requestMatchers(HttpMethod.GET, "/api/taches", "/api/taches/**").hasAnyAuthority("VOIR_TOUTES_TACHES")

                        // Créer / Modifier / Supprimer une tâche : SUPER_ADMIN et ADMIN seulement
                        .requestMatchers(HttpMethod.POST, "/api/taches", "/api/taches/**").hasAnyAuthority("CREER_TACHE")
                        .requestMatchers(HttpMethod.PUT, "/api/taches", "/api/taches/**").hasAuthority("MODIFIER_TACHES")
                        .requestMatchers(HttpMethod.DELETE, "/api/taches", "/api/taches/**").hasAuthority("SUPPRIMER_TACHES")

                        .requestMatchers(HttpMethod.PATCH, "/api/taches/*/attribution/**").hasAnyAuthority("ATTRIBUER_TACHE")
                        .requestMatchers(HttpMethod.PATCH, "/api/taches/*/reattribuer/**").hasAnyAuthority("RE_ATTRIBUER_TACHE")
                        // Changer le statut de SA tâche assignée : UTILISATEUR a ce droit ✅
                        .requestMatchers(HttpMethod.PATCH, "/api/taches/*/statut").hasAuthority("MODIFIER_STATUT_TACHES_ASSIGNEES")


                        .requestMatchers(HttpMethod.GET, "/api/rapports/mes-rapports", "/api/rapports/personne/**")
                        .hasAnyAuthority("VOIR_MES_RAPPORTS", "VOIR_TOUTES_RAPPORTS")

                        // Voir les rapports :SUPER_ADMIN et ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/rapports", "/api/rapports/**")
                        .hasAnyAuthority("VOIR_TOUTES_RAPPORTS")

                        // Écrire un rapport : UTILISATEUR a CREER_RAPPORT ✅
                        .requestMatchers(HttpMethod.POST, "/api/rapports", "/api/rapports/**").hasAuthority("CREER_RAPPORT")
                        .requestMatchers(HttpMethod.PUT, "/api/rapports", "/api/rapports/**").hasAuthority("MODIFIER_RAPPORT")
                        .requestMatchers(HttpMethod.DELETE, "/api/rapports", "/api/rapports/**").hasAuthority("SUPPRIMER_RAPPORTS")

                        .requestMatchers(HttpMethod.GET, "/api/notifications/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/notifications/**").authenticated()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}