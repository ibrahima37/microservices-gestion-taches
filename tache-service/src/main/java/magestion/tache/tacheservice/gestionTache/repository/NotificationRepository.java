package magestion.tache.tacheservice.gestionTache.repository;

import magestion.tache.tacheservice.gestionTache.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    long countByDestinataireIdAndLueFalse(UUID destinataireId);
    List<Notification> findByDestinataireIdOrderByDateCreationDesc(UUID destinataireId);
}