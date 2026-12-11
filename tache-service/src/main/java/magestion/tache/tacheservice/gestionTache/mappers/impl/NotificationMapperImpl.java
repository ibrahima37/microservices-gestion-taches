package magestion.tache.tacheservice.gestionTache.mappers.impl;

import magestion.tache.tacheservice.gestionTache.dtos.CreerNotificationDto;
import magestion.tache.tacheservice.gestionTache.dtos.NotificationDto;
import magestion.tache.tacheservice.gestionTache.entities.Notification;
import magestion.tache.tacheservice.gestionTache.mappers.ints.NotificationMapper;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapperImpl implements NotificationMapper {

    @Override
    public NotificationDto toDto(Notification n) {
        if (n == null) return null;
        return new NotificationDto(
                n.getId(),
                n.getDestinataireId(),
                n.getTacheId(),
                n.getTitre(),
                n.getMessage(),
                n.isLue(),
                n.getDateCreation()
        );
    }

    @Override
    public Notification toEntity(CreerNotificationDto dto) {
        if (dto == null) return null;
        return Notification.builder()
                .destinataireId(dto.destinataireId())
                .tacheId(dto.tacheId())
                .titre(dto.titre())
                .message(dto.message())
                .lue(false)
                .build();
    }
}