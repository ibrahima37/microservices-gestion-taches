package magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request;

import java.util.UUID;

public record AuditLogRequest(
        UUID personneId,
        String email,
        String nomComplet,
        String action,
        String details
) {}