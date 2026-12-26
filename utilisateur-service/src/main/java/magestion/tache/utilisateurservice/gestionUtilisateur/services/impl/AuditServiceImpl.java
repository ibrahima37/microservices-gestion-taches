package magestion.tache.utilisateurservice.gestionUtilisateur.services.impl;

import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.AuditLog;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.AuditLogRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository repo;

    @Override
    public void logConnexion(Personne p, String ip, String userAgent) {
        repo.save(AuditLog.builder()
                .personneId(p.getId())
                .email(p.getEmail())
                .nomComplet(p.getNom() + " " + p.getPrenoms())
                .action("CONNEXION")
                .heureConnexion(LocalDateTime.now())
                .ipAdresse(ip)
                .userAgent(userAgent)
                .dateAction(LocalDateTime.now())
                .build());

    }

    @Override
    public void logDeconnexion(UUID personneId) {
        repo.findFirstByPersonneIdAndActionAndHeureDeconnexionIsNullOrderByHeureConnexionDesc(personneId, "CONNEXION")
                .ifPresent(log -> {
                    LocalDateTime now = LocalDateTime.now();
                    log.setHeureDeconnexion(now);
                    log.setAction("CONNEXION");
                    long minutes = Duration.between(log.getHeureConnexion(), now).toMinutes();
                    log.setDureeMinutes(minutes);
                    log.setDetails("Session terminée - Durée : " + minutes + " min");
                    repo.save(log);

                });

    }

    @Override
    public void logAction(Personne p, String action, String details) {
        repo.save(AuditLog.builder()
                .personneId(p != null ? p.getId() : null)
                .email(p.getEmail())
                .nomComplet(p.getNom() + " " + p.getPrenoms())
                .action(action)
                .details(details)
                .dateAction(LocalDateTime.now())
                .build());

    }

    @Override
    public List<AuditLog> listerAudits() {

        return repo.findAllByOrderByDateActionDesc();
    }
}
