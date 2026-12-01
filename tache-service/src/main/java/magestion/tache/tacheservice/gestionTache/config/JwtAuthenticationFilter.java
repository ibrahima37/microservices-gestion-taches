package magestion.tache.tacheservice.gestionTache.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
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
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String jwt = header.substring(7);
            if (jwtService.isTokenValid(jwt)) {
                String userId = jwtService.extractUserId(jwt);

                // ✅ MAINTENANT : On reconstruit les autorités depuis le token
                List<GrantedAuthority> authorities = new ArrayList<>();

                // Les profils -> ROLE_ADMIN, ROLE_UTILISATEUR...
                jwtService.extractProfils(jwt).forEach(profil ->
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + profil))
                );

                // Les droits -> CREER_TACHE, VOIR_TOUTES_TACHES...
                jwtService.extractDroits(jwt).forEach(droit ->
                        authorities.add(new SimpleGrantedAuthority(droit))
                );

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(userId, jwt, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        chain.doFilter(request, response);
    }
}