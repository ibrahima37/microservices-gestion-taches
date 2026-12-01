package magestion.tache.utilisateurservice.gestionUtilisateur.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Ignorer les endpoints publics
        if (path.startsWith("/api/auth/register") ||
                path.startsWith("/api/auth/login") ||
                path.startsWith("/api/auth/forgot-password") ||
                path.startsWith("/api/auth/reset-password") ||
                path.startsWith("/images")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Vérification du header Authorization
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);
            try {
                // NOUVEAU : On construit les authorities depuis le TOKEN, pas depuis la BDD
                List<String> droits = jwtService.extractClaim(jwt, claims -> claims.get("droits", List.class));
                List<String> profils = jwtService.extractClaim(jwt, claims -> claims.get("profils", List.class));
                String userId = jwtService.extractUsername(jwt);

                List<GrantedAuthority> authorities = new ArrayList<>();

                if (droits != null) {
                    // GERER_PERSONNES, VOIR_TOUTES_TACHES, ...
                    authorities.addAll(droits.stream()
                            .map(d -> new SimpleGrantedAuthority(d.toString()))
                            .toList());
                }

                if (profils != null) {
                    // ROLE_SUPER_ADMIN, ROLE_ADMIN
                    authorities.addAll(profils.stream()
                            .map(p -> new SimpleGrantedAuthority("ROLE_" + p.toString()))
                            .toList());
                }

                System.out.println(">>> USER: " + userId + " DROITS: " + droits + " PROFILS: " + profils + " AUTHORITIES: " + authorities);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userId, null, authorities
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

            } catch (Exception e) {
                System.out.println(">>> TOKEN INVALIDE: " + e.getMessage());
        }
        filterChain.doFilter(request, response);
    }
}