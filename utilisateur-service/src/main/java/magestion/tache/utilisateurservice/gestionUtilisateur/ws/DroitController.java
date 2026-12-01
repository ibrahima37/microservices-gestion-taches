package magestion.tache.utilisateurservice.gestionUtilisateur.ws;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request.DroitRequestDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.DroitResponseDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.DroitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/droits")
@RequiredArgsConstructor
public class DroitController {

    private final DroitService droitService;

    @PostMapping
    public ResponseEntity<DroitResponseDto> creer(@Valid @RequestBody DroitRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(droitService.creerDroit(dto));
    }

    @GetMapping
    public ResponseEntity<List<DroitResponseDto>> lister() {
        return ResponseEntity.ok(droitService.listerDroits());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DroitResponseDto> getParId(@PathVariable UUID id) {
        return ResponseEntity.ok(droitService.getDroitParId(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<DroitResponseDto> getParCode(@PathVariable String code) {
        return ResponseEntity.ok(droitService.getDroitParCode(code));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DroitResponseDto> modifier(@PathVariable UUID id, @Valid @RequestBody DroitRequestDto dto) {
        return ResponseEntity.ok(droitService.modifierDroit(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable UUID id) {
        droitService.supprimerDroit(id);
        return ResponseEntity.noContent().build();
    }
}