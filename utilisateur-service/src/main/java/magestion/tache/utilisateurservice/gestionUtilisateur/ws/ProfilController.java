package magestion.tache.utilisateurservice.gestionUtilisateur.ws;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.creation.CreerProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.ProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.ProfilService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/profils")
@RequiredArgsConstructor
public class ProfilController {

    private final ProfilService profilService;

    @PostMapping
    public ResponseEntity<ProfilDto> creerProfil(
            @Valid @RequestBody CreerProfilDto dto) {

        ProfilDto profil = profilService.creerProfil(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(profil);
    }

    @GetMapping
    public ResponseEntity<List<ProfilDto>> listerProfils() {

        return ResponseEntity.ok(
                profilService.listerProfils()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfilDto> trouverProfilParId(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                profilService.trouverProfilParId(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfilDto> modifierProfil(
            @PathVariable UUID id,
            @Valid @RequestBody CreerProfilDto dto) {

        return ResponseEntity.ok(
                profilService.modifierProfil(id, dto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerProfil(
            @PathVariable UUID id) {

        profilService.supprimerProfil(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/attribuer/{personneId}")
    public ResponseEntity<Void> attribuerProfilAUnePersonne(
            @PathVariable UUID id,
            @PathVariable UUID personneId) {
        profilService.attribuerProfilAUnePersonne(id, personneId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/retirer/{personneId}")
    public ResponseEntity<Void> retirerProfilDunePersonne(
            @PathVariable UUID id,
            @PathVariable UUID personneId) {
        profilService.retirerProfilDunePersonne(id, personneId);
        return ResponseEntity.noContent().build();
    }

    // PUT /api/profils/remplacer/{personneId} -> REMPLACE TOUS
    // Body : ["uuid-admin", "uuid-manager"]
    @PutMapping("/remplacer/{personneId}")
    public ResponseEntity<Void> remplacer(
            @PathVariable UUID personneId,
            @RequestBody Set<UUID> nouveauxProfilIds) {
        profilService.remplacerProfilsDunePersonne(personneId, nouveauxProfilIds);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/droits")
    public ProfilDto updateDroits(@PathVariable UUID id, @RequestBody Set<String> codes) {
        return profilService.updateDroits(id, codes);
    }
}