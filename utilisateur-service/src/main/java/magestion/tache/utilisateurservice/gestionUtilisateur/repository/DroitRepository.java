package magestion.tache.utilisateurservice.gestionUtilisateur.repository;

import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DroitRepository extends JpaRepository<Droit, UUID> {
    Optional<Droit> findByCode(String code);
    boolean existsByCode(String code);
}