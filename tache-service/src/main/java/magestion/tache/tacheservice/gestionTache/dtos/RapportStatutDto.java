package magestion.tache.tacheservice.gestionTache.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import magestion.tache.tacheservice.gestionTache.enums.StatutRapport;

@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
public class RapportStatutDto {

    @NotNull(message = "Le statut est obligatoire")
    private StatutRapport statut;

    private String retourAdmin;
}
