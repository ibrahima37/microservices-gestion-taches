package magestion.tache.utilisateurservice.gestionUtilisateur.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                // Endpoints publics
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/ping",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()

                                // Endpoints protégés
                        .requestMatchers("/api/droits", "/api/droits/**").hasAnyAuthority("GERER_PROFILS", "GERER_SETTINGS", "GERER_DROITS")

                        // ✅ AVANT le générique : attribuer / retirer un profil
                        .requestMatchers(HttpMethod.PUT, "/api/profils/*/attribuer/*")
                        .hasAnyAuthority("ATTRIBUER_PROFIL", "GERER_PROFILS")
                        .requestMatchers(HttpMethod.DELETE, "/api/profils/*/retirer/*")
                        .hasAnyAuthority("RETIRER_PROFIL", "GERER_PROFILS")

                        .requestMatchers("/api/profils", "/api/profils/**").hasAuthority("GERER_PROFILS")
                        .requestMatchers("/api/auth/personnes").hasAuthority("GERER_PERSONNES")
                        .requestMatchers("/api/auth/personnes/**").hasAnyAuthority(
                                "GERER_PERSONNES",
                                "VOIR_MES_TACHES",
                                "CREER_RAPPORT",
                                "MODIFIER_STATUT_TACHES_ASSIGNEES"
                        )
                        .requestMatchers(HttpMethod.POST, "/api/audit/log").authenticated() // Feign forward le token de l'utilisateur
                        .requestMatchers(HttpMethod.GET, "/api/audit").hasAuthority("CONSULTER_AUDIT")
                        //.requestMatchers("/api/audit/**").hasAnyAuthority( "CONSULTER_AUDIT")
                        // Tout le reste nécessite authentification
                        .anyRequest().authenticated()
                )
                // Ajout du filtre JWT pour les endpoints protégés
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception{
        AuthenticationManagerBuilder authenticationManagerBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);

        authenticationManagerBuilder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
        return authenticationManagerBuilder.build();
    }
}