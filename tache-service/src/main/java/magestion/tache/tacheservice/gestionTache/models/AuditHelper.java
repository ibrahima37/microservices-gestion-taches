package magestion.tache.tacheservice.gestionTache.models;

import io.jsonwebtoken.Jwt;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.config.JwtService;
import magestion.tache.tacheservice.gestionTache.dtos.AuditLogRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@RequiredArgsConstructor
public class AuditHelper {

    private final UtilisateurClient auditClient;
    private final JwtService jwtService;

    public void log(String action, String details) {
        try {
            HttpServletRequest req = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String header = req.getHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) return;

            String token = header.substring(7);

            auditClient.log(new AuditLogRequest(
                    jwtService.extractPersonneId(token),
                    jwtService.extractEmail(token),
                    jwtService.extractNomComplet(token).trim(),
                    action,
                    details
            ));
        } catch (Exception e) {
            // On ne bloque jamais l'action métier si l'audit échoue
            System.out.println("Audit échoué : " + e.getMessage());
        }
    }
}
