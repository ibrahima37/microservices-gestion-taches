package magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DroitResponseDto {

    private UUID id;
    private String code;
    private String libelle;
}
