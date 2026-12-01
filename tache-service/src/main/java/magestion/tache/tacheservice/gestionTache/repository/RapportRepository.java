package magestion.tache.tacheservice.gestionTache.repository;

import magestion.tache.tacheservice.gestionTache.entities.Categorie;
import magestion.tache.tacheservice.gestionTache.entities.Rapport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RapportRepository extends JpaRepository <Rapport, UUID> {

    // ✅ Pour listerRapportParUtilisateur
    List<Rapport> findByAuteurId(UUID auteurId);

    // ✅ Pour la page admin : tous les SOUMIS en premier
    List<Rapport> findAllByOrderByDateRapportDesc();
}
