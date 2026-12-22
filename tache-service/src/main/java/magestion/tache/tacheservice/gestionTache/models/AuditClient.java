//package magestion.tache.tacheservice.gestionTache.models;
//
//import magestion.tache.tacheservice.gestionTache.config.FeignConfig;
//import magestion.tache.tacheservice.gestionTache.dtos.AuditLogRequest;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
//@FeignClient(
//        name = "utilisateur-service",
//        contextId = "auditClient",
//        path = "/api/audit",
//        configuration = FeignConfig.class
//)
//public interface AuditClient {
//    @PostMapping("/log")
//    void log(@RequestBody AuditLogRequest req);
//}