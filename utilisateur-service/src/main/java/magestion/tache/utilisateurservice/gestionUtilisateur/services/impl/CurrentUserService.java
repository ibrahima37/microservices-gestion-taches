package magestion.tache.utilisateurservice.gestionUtilisateur.services.impl;

import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.securites.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CurrentUserService {

    // Aucune injection, aucune requête BDD
    public Personne currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            return null;
        }
        return details.getPersonne();
    }

    public UUID currentUserId() {
        Personne p = currentUser();
        return p != null ? p.getId() : null;
    }
}
