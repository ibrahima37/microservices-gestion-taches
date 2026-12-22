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
                    log.setHeureDeconnexion(LocalDateTime.now());
                    log.setAction("CONNEXION"); // on garde CONNEXION, mais on remplit déconnexion
                    long minutes = Duration.between(log.getHeureConnexion(), log.getHeureDeconnexion()).toMinutes();
                    log.setDureeMinutes(minutes);
                    repo.save(log);

                    // On crée aussi une ligne DECONNEXION pour l'historique
                    repo.save(AuditLog.builder()
                            .personneId(log.getPersonneId())
                            .email(log.getEmail())
                            .nomComplet(log.getNomComplet())
                            .action("DECONNEXION")
                            .details("Session terminée - Durée : " + minutes + " min")
                            .dateAction(LocalDateTime.now())
                            .build());
                });

    }

    @Override
    public void logAction(Personne p, String action, String details) {
        repo.save(AuditLog.builder()
                .personneId(p.getId())
                .email(p.getEmail())
                .nomComplet(p.getNom() + " " + p.getPrenoms())
                .action(action)
                .details(details)
                .dateAction(LocalDateTime.now())
                .build());

    }

    @Override
    public List<AuditLog> listerAudits() {

        return repo.findAll()
                .stream()
                .toList();
    }
}
