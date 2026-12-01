package magestion.tache.utilisateurservice.gestionUtilisateur.services.ints;

import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request.DroitRequestDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.DroitResponseDto;

import java.util.List;
import java.util.UUID;

public interface DroitService {

    DroitResponseDto creerDroit(DroitRequestDto dto);
    List<DroitResponseDto> listerDroits();
    DroitResponseDto getDroitParId(UUID id);
    DroitResponseDto getDroitParCode(String code);
    DroitResponseDto modifierDroit(UUID id, DroitRequestDto dto);
    void supprimerDroit(UUID id);
}