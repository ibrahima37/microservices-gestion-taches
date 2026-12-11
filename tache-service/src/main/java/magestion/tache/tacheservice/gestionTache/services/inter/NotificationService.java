package magestion.tache.tacheservice.gestionTache.services.inter;

import magestion.tache.tacheservice.gestionTache.dtos.CreerNotificationDto;
import magestion.tache.tacheservice.gestionTache.dtos.NotificationDto;
import magestion.tache.tacheservice.gestionTache.entities.Tache;

import java.util.List;
import java.util.UUID;

public interface NotificationService {

    // Création manuelle / générique
    NotificationDto creerNotification(CreerNotificationDto dto);

    // Création automatique appelée depuis attribuerTache()
    NotificationDto creerNotificationAttribution(UUID destinataireId, Tache tache);

    // Pour le badge 🔔
    long compterNonLues(UUID destinataireId);

    // Pour la liste déroulante
    List<NotificationDto> listerMesNotifications(UUID destinataireId);

    void marquerCommeLue(UUID notificationId, UUID destinataireId);

    void toutMarquerCommeLu(UUID destinataireId);
}
