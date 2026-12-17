package magestion.tache.utilisateurservice.gestionUtilisateur.config;

import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Profil;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.DroitRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.PersonneRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.ProfilRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProfilRepository profilRepository;
    private final PersonneRepository personneRepository;
    private final PasswordEncoder passwordEncoder;
    private final DroitRepository droitRepository;

    @Value("${superadmin.email:superadmin@system.com}")
    private String emailSuperAdmin;

    @Value("${superadmin.password:ChangeMoi123!}")
    private String passwordSuperAdmin;

    @Override
    @Transactional
    public void run(String... args) {

        List<String> tousLesDroits = List.of(
                "VOIR_TOUTES_TACHES",
                "GERER_TACHES",
                "VOIR_MES_TACHES",
                "CREER_TACHE",

                "MODIFIER_TOUTES_TACHES",
                "MODIFIER_MES_TACHES_CREES",
                "MODIFIER_STATUT_TACHES_ASSIGNEES",

                "SUPPRIMER_TACHE",
                "ATTRIBUER_TACHE",

                "CREER_RAPPORT",
                "VOIR_MES_RAPPORTS",

                "VOIR_STATISTIQUES",
                "GERER_PERSONNES",
                "GERER_CATEGORIES",

                "ATTRIBUER_PROFIL",
                "GERER_PROFILS",

                "DESACTIVER_PERSONNE",
                "REACTIVER_PERSONNE",

                "GERER_SETTINGS",
                "GERER_DROITS",
                "VOIR_TOUTES_RAPPORTS",
                "GERER_RAPPORTS"
        );

        Map<String, Droit> droitsMap = new HashMap<>();
        for (String code : tousLesDroits) {
            Droit d = droitRepository.findByCode(code)
                    .orElseGet(() -> droitRepository.save(new Droit(code, code)));
            droitsMap.put(code, d);
        }

        // Helper pour récupérer les droits
        Function<List<String>, Set<Droit>> getDroits = codes ->
                codes.stream().map(droitsMap::get).collect(Collectors.toSet());

        // Créer ou mettre à jour le profil SUPER_ADMIN
        // Si SUPER_ADMIN existe déjà, on met à jour ses droits (au cas où tu as ajouté un Droit)
        Profil superAdminProfil = profilRepository.findByNomProfil("SUPER_ADMIN")
                .map(profil -> {
                    profil.setDroits(new HashSet<>(droitsMap.values())); // ✅ Mise à jour
                    return profilRepository.save(profil);
                })
                .orElseGet(() -> profilRepository.save(
                        Profil.builder()
                                .nomProfil("SUPER_ADMIN")
                                .description("Super administrateur du systeme")
                                .droits(new HashSet<>(droitsMap.values()))
                                .build()
                ));

        // UTILISATEUR : HashSet mutable
        profilRepository.findByNomProfil("UTILISATEUR")
                .orElseGet(() -> profilRepository.save(
                        Profil.builder()
                                .nomProfil("UTILISATEUR")
                                .description("Profil par défaut attribué à l'inscription. En attente d'attribution d'un autre profil par l'admin.")
                                .droits(getDroits.apply(List.of(
                                        "VOIR_MES_TACHES",
                                        "MODIFIER_STATUT_TACHES_ASSIGNEES",
                                        "CREER_RAPPORT",
                                        "VOIR_MES_RAPPORTS"
                                )))
                                .build()
                ));

        // ADMIN : HashSet mutable
        profilRepository.findByNomProfil("ADMIN")
                .orElseGet(() -> profilRepository.save(
                        Profil.builder()
                                .nomProfil("ADMIN")
                                .description("Gère les personnes, les tâches et les profils")
                                .droits(getDroits.apply(List.of(
                                        "VOIR_TOUTES_TACHES",
                                        "VOIR_MES_TACHES",
                                        "CREER_TACHE",
                                        "MODIFIER_TOUTES_TACHES",
                                        "MODIFIER_MES_TACHES_CREES",
                                        "MODIFIER_STATUT_TACHES_ASSIGNEES",
                                        "SUPPRIMER_TACHE",
                                        "ATTRIBUER_TACHE",
                                        "VOIR_STATISTIQUES",
                                        "GERER_PERSONNES",
                                        "GERER_CATEGORIES",
                                        "ATTRIBUER_PROFIL",
                                        "DESACTIVER_PERSONNE",
                                        "REACTIVER_PERSONNE"
                                )))
                                .build()
                ));

            // Créer la personne Super Admin si elle n’existe pas
        // Super Admin : HashSet mutable
        if (personneRepository.findByEmail(emailSuperAdmin).isEmpty()){
            Personne superAdmin = Personne.builder()
                    .nom("Super")
                    .prenoms("Admin")
                    .email(emailSuperAdmin)
                    .adresse("Dakar")
                    .telephone("+221773855062")
                    .motDePasse(passwordEncoder.encode(passwordSuperAdmin))
                    .statut(true)
                    .profils(new HashSet<>(Set.of(superAdminProfil)))
                    .build();
            personneRepository.save(superAdmin);
        }
    }
}