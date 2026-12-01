package magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
public class DroitRequestDto {

    @NotBlank(message = "Le code du droit est obligatoire")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Le code doit être en MAJUSCULES avec _ . Ex: EXPORTER_RAPPORT")
    private String code;

    private String libelle;
}
