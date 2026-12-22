package magestion.tache.tacheservice.gestionTache.dtos;

import java.util.UUID;

public record AuditLogRequest(
        UUID personneId,
        String email,
        String nomComplet,
        String action,
        String details
) {}