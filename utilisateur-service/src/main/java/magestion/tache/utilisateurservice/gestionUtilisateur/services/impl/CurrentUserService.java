package magestion.tache.utilisateurservice.gestionUtilisateur.services.impl;

import lombok.AllArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.PersonneRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.securites.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@AllArgsConstructor
public class CurrentUserService {

    private final PersonneRepository personneRepository;

    // Aucune injection, aucune requête BDD
    public Personne currentUser() {
        UUID id = currentUserId();
        if (id == null) return null;
        return personneRepository.findById(id).orElse(null);
    }

    public UUID currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        Object principal = auth.getPrincipal();

        // Cas 1 : principal = UUID en String, mis par JwtAuthenticationFilter
        if (principal instanceof String s) {
            try {
                return UUID.fromString(s);
            } catch (IllegalArgumentException e) {
                return personneRepository.findByEmail(s)
                        .map(Personne::getId)
                        .orElse(null);
            }
        }

        // Cas 2 : principal = CustomUserDetails, au cas où
        if (principal instanceof CustomUserDetails details) {
            return details.getPersonne() != null ? details.getPersonne().getId() : null;
        }

        return null;
    }
}
