package magestion.tache.tacheservice.gestionTache.models;

import magestion.tache.tacheservice.gestionTache.config.FeignConfig;
import magestion.tache.tacheservice.gestionTache.dtos.AuditLogRequest;
import magestion.tache.tacheservice.gestionTache.dtos.PersonneDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(
        name = "utilisateur-service",
        path = "/api",
        configuration = FeignConfig.class
)
public interface UtilisateurClient {

    @GetMapping("/auth/personnes/{id}")
    PersonneDto trouverPersonneParId(@PathVariable("id") UUID id);

    @PostMapping("/audit/log")
    void log(@RequestBody AuditLogRequest req);
}