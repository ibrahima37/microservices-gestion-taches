package magestion.tache.tacheservice.gestionTache.ws;

import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.dtos.NotificationDto;
import magestion.tache.tacheservice.gestionTache.entities.Notification;
import magestion.tache.tacheservice.gestionTache.services.inter.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // ✅ GET /api/notifications/non-lues/count -> pour le badge 🔔 3
    @GetMapping("/non-lues/count")
    public ResponseEntity<Long> compterNonLues() {
        UUID utilisateurId = obtenirUtilisateurConnecteId();
        long count = notificationService.compterNonLues(utilisateurId);
        return ResponseEntity.ok(count);
    }

    // ✅ GET /api/notifications/mes-notifications -> pour la liste déroulante
    @GetMapping("/mes-notifications")
    public ResponseEntity<List<NotificationDto>> mesNotifications() {
        UUID utilisateurId = obtenirUtilisateurConnecteId();
        return ResponseEntity.ok(notificationService.listerMesNotifications(utilisateurId));
    }

    // ✅ PATCH /api/notifications/{id}/lue -> quand on clique sur une notif
    @PatchMapping("/{id}/lue")
    public ResponseEntity<Void> marquerCommeLue(@PathVariable UUID id) {
        UUID utilisateurId = obtenirUtilisateurConnecteId();
        notificationService.marquerCommeLue(id, utilisateurId);
        return ResponseEntity.ok().build();
    }

    // ✅ PATCH /api/notifications/tout-lire -> bouton "Tout marquer lu"
    @PatchMapping("/tout-lire")
    public ResponseEntity<Void> toutMarquerCommeLu() {
        UUID utilisateurId = obtenirUtilisateurConnecteId();
        notificationService.toutMarquerCommeLu(utilisateurId);
        return ResponseEntity.ok().build();
    }

    // --- Méthode privée : récupérer l'ID depuis le JWT ---

    private UUID obtenirUtilisateurConnecteId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().equals("anonymousUser")) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Vous devez être connecté."
            );
        }

        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "L'identité authentifiée ne contient pas un UUID valide.", e
            );
        }
    }
}