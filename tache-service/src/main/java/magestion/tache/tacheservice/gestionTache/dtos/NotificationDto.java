package magestion.tache.tacheservice.gestionTache.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        UUID destinataireId,
        UUID tacheId,
        String titre,
        String message,
        boolean lue,
        LocalDateTime dateCreation
) {}