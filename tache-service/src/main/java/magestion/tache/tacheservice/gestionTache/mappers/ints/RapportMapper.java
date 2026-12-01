package magestion.tache.tacheservice.gestionTache.mappers.ints;

import magestion.tache.tacheservice.gestionTache.dtos.RapportResponseDto;
import magestion.tache.tacheservice.gestionTache.entities.Rapport;

public interface RapportMapper {

    RapportResponseDto toResponse(Rapport rapport);
}
