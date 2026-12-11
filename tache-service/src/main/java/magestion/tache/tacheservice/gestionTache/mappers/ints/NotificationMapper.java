package magestion.tache.tacheservice.gestionTache.mappers.ints;

import magestion.tache.tacheservice.gestionTache.dtos.CreerNotificationDto;
import magestion.tache.tacheservice.gestionTache.dtos.NotificationDto;
import magestion.tache.tacheservice.gestionTache.entities.Notification;
import org.springframework.web.bind.annotation.Mapping;

public interface NotificationMapper {

    NotificationDto toDto(Notification notification);

//    @Mapping(target = "id", ignore = true)
//    @Mapping(target = "lue", constant = "false")
//    @Mapping(target = "dateCreation", ignore = true)
    Notification toEntity(CreerNotificationDto dto);
}
