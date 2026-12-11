package magestion.tache.tacheservice.gestionTache.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreerNotificationDto(

        @NotNull(message = "Le destinataire est obligatoire")
        UUID destinataireId,

        @NotNull(message = "La tâche est obligatoire")
        UUID tacheId,

        @NotBlank(message = "Le titre est obligatoire")
        String titre,

        String message
) {}