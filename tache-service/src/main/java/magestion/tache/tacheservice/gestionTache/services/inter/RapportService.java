package magestion.tache.tacheservice.gestionTache.services.inter;

import magestion.tache.tacheservice.gestionTache.dtos.RapportRequestDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportResponseDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportStatutDto;

import java.util.List;
import java.util.UUID;

public interface RapportService {
    RapportResponseDto creerRapport(RapportRequestDto dto);

    List<RapportResponseDto> getAllRapports();

    RapportResponseDto modifierStatut(UUID rapportId, RapportStatutDto dto);

    List<RapportResponseDto> listerRapportParUtilisateur(UUID utilisateurId);

    List<RapportResponseDto> listerMesRapports();

    RapportResponseDto modifierRapport(UUID rapportId, RapportRequestDto dto);
}