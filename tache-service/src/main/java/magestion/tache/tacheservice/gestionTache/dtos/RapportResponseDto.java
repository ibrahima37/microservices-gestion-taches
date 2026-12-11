package magestion.tache.tacheservice.gestionTache.dtos;

import lombok.*;
import magestion.tache.tacheservice.gestionTache.enums.StatutRapport;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
public class RapportResponseDto {

    private UUID id;
    private String titre;
    private String contenu;
    private UUID auteurId;
    private String auteurNom;
    private String auteurPrenom;
    private String retourAdmin;
    private String nomFichier;
    private String cheminFichier;
    private LocalDateTime dateRapport;
    private LocalDateTime dateValidation;
    private StatutRapport statut;

    private UUID tacheId;
    private String tacheTitre;

    private String signature;
    private String nomSignataire;
    private LocalDateTime dateSignature;
}
