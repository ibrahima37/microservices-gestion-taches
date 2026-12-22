package magestion.tache.utilisateurservice.gestionUtilisateur.ws;

import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request.AuditLogRequest;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.AuditLog;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/audit")
@RestController
@RequiredArgsConstructor
public class AuditController {
    private final AuditService auditService;

    // Appelé par les autres microservices
    @PostMapping("/log")
    public ResponseEntity<Void> log(@RequestBody AuditLogRequest req) {
        // On reconstruit un Personne light juste pour le log
        Personne p = Personne.builder()
                .id(req.personneId())
                .email(req.email())
                .nom(req.nomComplet())
                .prenoms("")
                .build();
        auditService.logAction(p, req.action(), req.details());
        return ResponseEntity.ok().build();
    }

    // Pour le SUPER_ADMIN
    @GetMapping
    @PreAuthorize("hasAuthority('CONSULTER_AUDIT')")
    public List<AuditLog> lister() {
        return auditService.listerAudits();
    }
}
