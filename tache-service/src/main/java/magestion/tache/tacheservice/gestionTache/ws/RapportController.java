package magestion.tache.tacheservice.gestionTache.ws;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.dtos.RapportRequestDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportResponseDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportStatutDto;
import magestion.tache.tacheservice.gestionTache.services.inter.RapportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rapports")
@RequiredArgsConstructor
public class RapportController {

    private final RapportService rapportService;

    @PostMapping
    public ResponseEntity<RapportResponseDto> creer(
            @Valid @RequestBody RapportRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rapportService.creerRapport(dto));
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<RapportResponseDto> modifierStatut(
            @PathVariable UUID id,
            @Valid @RequestBody RapportStatutDto dto) {
        return ResponseEntity.ok(rapportService.modifierStatut(id, dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RapportResponseDto> modifierRapport(
            @PathVariable UUID id,
            @RequestBody RapportRequestDto dto){
        return ResponseEntity.ok(rapportService.modifierRapport(id, dto));
    }

    @GetMapping("/utilisateur/{utilisateurId}")
    public ResponseEntity<List<RapportResponseDto>> listerParUtilisateur(@PathVariable UUID utilisateurId) {
        return ResponseEntity.ok(rapportService.listerRapportParUtilisateur(utilisateurId));
    }

    @GetMapping("/mes-rapports")
    public ResponseEntity<List<RapportResponseDto>> listerMesRapports() {
        return ResponseEntity.ok(rapportService.listerMesRapports());
    }

    @GetMapping
    public ResponseEntity<List<RapportResponseDto>> getAll() {
        return ResponseEntity.ok(rapportService.getAllRapports());
    }

}
