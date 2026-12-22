package magestion.tache.utilisateurservice.gestionUtilisateur.services.ints;

import magestion.tache.utilisateurservice.gestionUtilisateur.entities.AuditLog;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;

import java.util.List;
import java.util.UUID;

public interface AuditService {

    void logConnexion(Personne p, String ip, String userAgent);
    void logDeconnexion(UUID personneId);
    void logAction(Personne p, String action, String details);
    List<AuditLog> listerAudits();
}
