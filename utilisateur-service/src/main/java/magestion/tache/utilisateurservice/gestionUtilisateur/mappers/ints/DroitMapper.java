package magestion.tache.utilisateurservice.gestionUtilisateur.mappers.ints;

import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request.DroitRequestDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.DroitResponseDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;

public interface DroitMapper {

    Droit toEntity(DroitRequestDto dto);

    DroitResponseDto toResponse(Droit entity);

    void updateEntity(Droit entity, DroitRequestDto dto);
}
