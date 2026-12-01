package magestion.tache.utilisateurservice.gestionUtilisateur.errors;

import java.time.LocalDateTime;

public record ErrorResponse(

        LocalDateTime timestamp,

        int status,

        String error,

        String message

) {
}

