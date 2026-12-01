package magestion.tache.utilisateurservice.gestionUtilisateur.services.ints;

import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.creation.CreerProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.ProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ProfilService {

    ProfilDto creerProfil(CreerProfilDto dto);

    ProfilDto modifierProfil(UUID id, CreerProfilDto dto);

    ProfilDto trouverProfilParId(UUID id);

    List<ProfilDto> listerProfils();

    void supprimerProfil(UUID id);

    void attribuerProfilAUnePersonne(UUID id, UUID personneId);

    void retirerProfilDunePersonne(UUID id, UUID personneId);

    ProfilDto updateDroits(UUID id, Set<String> codes);

    void remplacerProfilsDunePersonne(UUID personneId, Set<UUID> nouveauxProfilIds);
}
