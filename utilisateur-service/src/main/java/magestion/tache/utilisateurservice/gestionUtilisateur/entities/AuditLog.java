package magestion.tache.utilisateurservice.gestionUtilisateur.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private UUID personneId;
    private String email;
    private String nomComplet;
    private String action; // CONNEXION, DECONNEXION, CREER_TACHE, VALIDER_RAPPORT...

    private String details; // "A validé le rapport #12"
    private String ipAdresse;
    private String userAgent;

    private LocalDateTime heureConnexion;
    private LocalDateTime heureDeconnexion;
    private Long dureeMinutes; // calculée à la déconnexion

    private LocalDateTime dateAction = LocalDateTime.now();
}
