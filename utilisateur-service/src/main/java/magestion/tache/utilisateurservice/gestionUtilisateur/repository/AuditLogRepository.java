package magestion.tache.utilisateurservice.gestionUtilisateur.repository;

import magestion.tache.utilisateurservice.gestionUtilisateur.entities.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    List<AuditLog> findByPersonneIdOrderByDateActionDesc(UUID personneId);
    List<AuditLog> findAllByOrderByDateActionDesc();
    Optional<AuditLog> findFirstByPersonneIdAndActionAndHeureDeconnexionIsNullOrderByHeureConnexionDesc(UUID id, String action);
}
