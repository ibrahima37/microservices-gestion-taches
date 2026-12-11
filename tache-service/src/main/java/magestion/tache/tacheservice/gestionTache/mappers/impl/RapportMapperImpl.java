package magestion.tache.tacheservice.gestionTache.mappers.impl;

import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.dtos.PersonneDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportResponseDto;
import magestion.tache.tacheservice.gestionTache.entities.Rapport;
import magestion.tache.tacheservice.gestionTache.mappers.ints.RapportMapper;
import magestion.tache.tacheservice.gestionTache.models.UtilisateurClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RapportMapperImpl implements RapportMapper {

    private final UtilisateurClient utilisateurClient;

    @Override
    public RapportResponseDto toResponse(Rapport rapport) {
        if (rapport == null) return null;
        String auteurNom = rapport.getAuteurNom();
        String auteurPrenom = rapport.getAuteurPrenom();

        if ((auteurNom == null || auteurNom.isBlank()) && rapport.getAuteurId() != null) {
            try {
                PersonneDto p = utilisateurClient.trouverPersonneParId(rapport.getAuteurId());
                auteurNom = p.nom();
                auteurPrenom = p.prenoms();
            } catch (Exception e) {
                auteurNom = "Inconnu";
                auteurPrenom = "";
            }
        }

        return RapportResponseDto.builder()
                .id(rapport.getId())
                .titre(rapport.getTitre())
                .contenu(rapport.getContenu())
                .auteurId(rapport.getAuteurId())
                .auteurNom(rapport.getAuteurNom())
                .auteurPrenom(rapport.getAuteurPrenom())
                .retourAdmin(rapport.getRetourAdmin())
                .nomFichier(rapport.getNomFichier())
                .cheminFichier(rapport.getCheminFichier())
                .dateRapport(rapport.getDateRapport())
                .dateValidation(rapport.getDateValidation())
                .statut(rapport.getStatut())
                .tacheId(rapport.getTache() != null ? rapport.getTache().getId() : null)
                .tacheTitre(rapport.getTache() != null ? rapport.getTache().getTitre() : null)
                .signature(rapport.getSignature())
                .nomSignataire(rapport.getNomSignataire())
                .dateSignature(rapport.getDateSignature())
                .build();
    }
}
