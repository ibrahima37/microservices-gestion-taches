package magestion.tache.tacheservice.gestionTache.services.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.dtos.CreerNotificationDto;
import magestion.tache.tacheservice.gestionTache.dtos.NotificationDto;
import magestion.tache.tacheservice.gestionTache.entities.Notification;
import magestion.tache.tacheservice.gestionTache.entities.Tache;
import magestion.tache.tacheservice.gestionTache.mappers.ints.NotificationMapper;
import magestion.tache.tacheservice.gestionTache.models.AuditHelper;
import magestion.tache.tacheservice.gestionTache.repository.NotificationRepository;
import magestion.tache.tacheservice.gestionTache.services.inter.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final AuditHelper auditHelper;

    @Override
    @Transactional
    public NotificationDto creerNotification(CreerNotificationDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Les données de la notification sont obligatoires.");
        }

        Notification notification = notificationMapper.toEntity(dto);
        return notificationMapper.toDto(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public NotificationDto creerNotificationAttribution(UUID destinataireId, Tache tache) {
        if (destinataireId == null || tache == null) {
            throw new IllegalArgumentException("Le destinataire et la tâche sont obligatoires.");
        }

        CreerNotificationDto dto = new CreerNotificationDto(
                destinataireId,
                tache.getId(),
                "Nouvelle tâche attribuée",
                "On vous a attribué : " + tache.getTitre()
        );

        return creerNotification(dto);
    }

    @Override
    @Transactional(readOnly = true)
    public long compterNonLues(UUID destinataireId) {
        if (destinataireId == null) {
            throw new IllegalArgumentException("L'identifiant du destinataire est obligatoire.");
        }
        return notificationRepository.countByDestinataireIdAndLueFalse(destinataireId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> listerMesNotifications(UUID destinataireId) {
        if (destinataireId == null) {
            throw new IllegalArgumentException("L'identifiant du destinataire est obligatoire.");
        }
        return notificationRepository.findByDestinataireIdOrderByDateCreationDesc(destinataireId)
                .stream()
                .map(notificationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void marquerCommeLue(UUID notificationId, UUID destinataireId) {
        if (notificationId == null || destinataireId == null) {
            throw new IllegalArgumentException("L'identifiant de la notification et du destinataire sont obligatoires.");
        }

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification introuvable : " + notificationId));

//        if (!notification.getDestinataireId().equals(destinataireId)) {
//            throw new AccessDeniedException("Vous ne pouvez pas lire cette notification.");
//        }

        notification.setLue(true);

        // --- AJOUT : c'est l'utilisateur qui clique ---
        auditHelper.log("MARQUER_NOTIFICATION_LUE", "A marqué comme lue la notification : " + notification.getTitre() + " (id=" + notificationId + ")");
    }

    @Override
    @Transactional
    public void toutMarquerCommeLu(UUID destinataireId) {
        if (destinataireId == null) {
            throw new IllegalArgumentException("L'identifiant du destinataire est obligatoire.");
        }

        List<Notification> notifications = notificationRepository
                .findByDestinataireIdOrderByDateCreationDesc(destinataireId);

        long nbNonLues = notifications.stream().filter(n -> !n.isLue()).count();
        notifications.forEach(n -> n.setLue(true));

        // --- AJOUT ---
        if (nbNonLues > 0) {
            auditHelper.log("TOUT_MARQUER_NOTIFICATION_LU", "A marqué " + nbNonLues + " notification(s) comme lues");
        }
    }
}
