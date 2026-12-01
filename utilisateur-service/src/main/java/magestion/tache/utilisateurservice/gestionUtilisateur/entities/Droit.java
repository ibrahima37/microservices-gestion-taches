package magestion.tache.utilisateurservice.gestionUtilisateur.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity @Table(name = "droits")
@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Droit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 100)
    private String code;

    @Column(name = "libelle")
    private String libelle;

    public Droit(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }
}