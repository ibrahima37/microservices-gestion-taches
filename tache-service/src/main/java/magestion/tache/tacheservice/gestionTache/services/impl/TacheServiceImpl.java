package magestion.tache.tacheservice.gestionTache.services.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.dtos.CreerTacheDto;
import magestion.tache.tacheservice.gestionTache.dtos.PersonneDto;
import magestion.tache.tacheservice.gestionTache.dtos.TacheDto;
import magestion.tache.tacheservice.gestionTache.entities.Categorie;
import magestion.tache.tacheservice.gestionTache.entities.Tache;
import magestion.tache.tacheservice.gestionTache.enums.Statut;
import magestion.tache.tacheservice.gestionTache.enums.TypeTache;
import magestion.tache.tacheservice.gestionTache.mappers.ints.TacheMapper;
import magestion.tache.tacheservice.gestionTache.models.AuditHelper;
import magestion.tache.tacheservice.gestionTache.models.UtilisateurClient;
import magestion.tache.tacheservice.gestionTache.repository.CategorieRepository;
import magestion.tache.tacheservice.gestionTache.repository.TacheRepository;
import magestion.tache.tacheservice.gestionTache.services.inter.NotificationService;
import magestion.tache.tacheservice.gestionTache.services.inter.TacheService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TacheServiceImpl implements TacheService {

    private final TacheRepository tacheRepository;
    private final CategorieRepository categorieRepository;
    private final TacheMapper tacheMapper;
    private final UtilisateurClient utilisateurClient;
    private final NotificationService notificationService;
    private final AuditHelper auditHelper;

    @Override
    public TacheDto creerTache(CreerTacheDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Les données de la tâche sont obligatoires."
            );
        }

        UUID utilisateurId = obtenirUtilisateurConnecteId();

        Tache tache = tacheMapper.toEntity(dto);

        // L'identité du créateur vient de l'authentification
        tache.setCreeParID(utilisateurId);

        tache.setTypeTache(TypeTache.ACTIVITE_DECLAREE);
        tache.setStatut(Statut.EN_ATTENTE);
        tache.setAssignedId(null);

        if (dto.getCategorieId() != null) {
            tache.setCategorie(trouverCategorie(dto.getCategorieId()));
        }

        Tache saved = tacheRepository.save(tache);

        auditHelper.log("CREER_TACHE", "A créé la tâche : " + tache.getTitre() + " (id=" + saved.getId() + ")");

        return tacheMapper.toDto(saved);
    }

    @Override
    @Transactional
    public TacheDto attribuerTache(UUID id, UUID personneId) {

        if (id == null || personneId == null){
            throw new IllegalArgumentException(
                    "L'identifiant de la tâche et celui de l'employé sont obligatoires."
            );
        }
        Tache tache = trouverTache(id);

        // ✅ On ne ré-attribue pas une tâche terminée
        if (tache.getStatut() == Statut.TERMINEE) {
            throw new IllegalStateException("La tâche est déjà TERMINEE, elle ne peut plus être ré-attribuée.");
        }

        PersonneDto personneDto = utilisateurClient.trouverPersonneParId(personneId);

        if (personneDto == null || !Boolean.TRUE.equals(personneDto.statut())) {
            throw new EntityNotFoundException(
                    "Personne introuvable ou inactif : " + personneId
            );
        }

        tache.setAssignedId(personneId);
        tache.setTypeTache(TypeTache.ATTRIBUEE);

        // ✅ Si elle avait été rejetée, on la remet en attente pour le nouvel assigné
//        if (tache.getStatut() == Statut.REJETEE) {
//            tache.setStatut(Statut.EN_ATTENTE);
//        }

        Tache tacheSauvee= tacheRepository.save(tache);
        notificationService.creerNotificationAttribution(personneId, tacheSauvee);

        // --- AJOUT ---
        auditHelper.log("ATTRIBUER_TACHE", "A attribué la tâche : " + tacheSauvee.getTitre() + " à " + personneDto.nom() + " " + personneDto.prenoms() + " (" + personneId + ")");

        return tacheMapper.toDto(tacheSauvee);

    }

    @Override
    @Transactional
    public TacheDto reattribuerTache(UUID id, UUID personneId) {

        if (id == null || personneId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de la tâche et celui de l'employé sont obligatoires."
            );
        }

        Tache tache = trouverTache(id);

        // ✅ On ne ré-attribue que les tâches rejetées
        if (tache.getStatut() != Statut.REJETEE) {
            throw new IllegalStateException(
                    "Seule une tâche REJETEE peut être ré-attribuée. Statut actuel : " + tache.getStatut()
            );
        }

        // ✅ Pas au même utilisateur qui vient de la rejeter
        if (personneId.equals(tache.getAssignedId())) {
            throw new IllegalStateException(
                    "Cette tâche a déjà été rejetée par cet utilisateur, choisissez-en un autre."
            );
        }

        PersonneDto personneDto = utilisateurClient.trouverPersonneParId(personneId);

        if (personneDto == null || !Boolean.TRUE.equals(personneDto.statut())) {
            throw new EntityNotFoundException(
                    "Personne introuvable ou inactive : " + personneId
            );
        }

        UUID ancienAssigneId = tache.getAssignedId();

        tache.setAssignedId(personneId);
        tache.setTypeTache(TypeTache.ATTRIBUEE);
        tache.setStatut(Statut.EN_ATTENTE); // ✅ repart à zéro pour le nouvel utilisateur

        Tache tacheSauvee = tacheRepository.save(tache);

        notificationService.creerNotificationAttribution(personneId, tacheSauvee);

        auditHelper.log("REATTRIBUER_TACHE",
                "A ré-attribué la tâche rejetée : " + tacheSauvee.getTitre()
                        + " de " + ancienAssigneId
                        + " à " + personneDto.nom() + " " + personneDto.prenoms()
                        + " (" + personneId + ")");

        return tacheMapper.toDto(tacheSauvee);
    }

    // READ : toutes les tâches
    @Override
    @Transactional(readOnly = true)
    public List<TacheDto> listerTaches() {

        return tacheRepository.findAll()
                .stream()
                .map(tacheMapper::toDto)
                .toList();
    }

    // READ : une tâche
    @Override
    @Transactional(readOnly = true)
    public TacheDto trouverTacheParId(UUID id) {

        return tacheMapper.toDto(trouverTache(id));
    }

    // READ : tâches d'un employé
    @Override
    @Transactional(readOnly = true)
    public List<TacheDto> listerTachesParPersonne(UUID personneId) {

        if (personneId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'employé est obligatoire."
            );
        }

        UUID utilisateurConnecteId = obtenirUtilisateurConnecteId();

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // 2. Vérifier les droits
        boolean administrateur = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN")
                                || a.getAuthority().equals("ROLE_SUPER_ADMIN")
                                || a.getAuthority().equals("ADMIN")
                                || a.getAuthority().equals("SUPER_ADMIN")
                );

        if (!utilisateurConnecteId.equals(personneId) && !administrateur) {
            throw new EntityNotFoundException(
                    "Vous ne pouvez consulter que vos propres tâches."
            );
        }

        // 3. Vérifier que l'employé existe dans utilisateur-service
        PersonneDto employe = utilisateurClient
                .trouverPersonneParId(personneId);

        if (employe == null || !Boolean.TRUE.equals(employe.statut())) {
            throw new EntityNotFoundException(
                    "Employé introuvable ou inactif : " + personneId
            );
        }

        return tacheRepository.findByAssignedId(personneId)
                .stream()
                .map(tacheMapper::toDto)
                .toList();
    }

    // UPDATE : modifier une tâche
    @Override
    public TacheDto modifierTache(UUID id, CreerTacheDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Les données de la tâche sont obligatoires."
            );
        }

        Tache tache = trouverTache(id);

        tache.setTitre(dto.getTitre());
        tache.setDescription(dto.getDescription());
        tache.setDateDebut(dto.getDateDebut());
        tache.setDateFin(dto.getDateFin());
        tache.setPriorite(dto.getPriorite());

        if (dto.getCategorieId() != null) {
            tache.setCategorie(trouverCategorie(dto.getCategorieId()));
        }

        Tache saved = tacheRepository.save(tache);

        // --- AJOUT ---
        auditHelper.log("MODIFIER_TACHE", "A modifié la tâche : " + saved.getTitre() + " (id=" + saved.getId() + ")");

        return tacheMapper.toDto(saved);
    }

    // UPDATE : modifier le statut
    @Override
    @Transactional
    public TacheDto modifierStatut(UUID id, Statut nouveauStatut) {

        if (nouveauStatut == null) {
            throw new IllegalArgumentException(
                    "Le nouveau statut est obligatoire."
            );
        }

        Tache tache = trouverTache(id);
        Statut ancienStatut = tache.getStatut();

        UUID utilisateurId = obtenirUtilisateurConnecteId();

        if (ancienStatut == Statut.TERMINEE || ancienStatut == Statut.REJETEE) {
            throw new IllegalStateException("La tâche est déjà " + ancienStatut + ", elle ne peut plus changer.");
        }

        // TERMINEE uniquement via le rapport
        if (nouveauStatut == Statut.TERMINEE) {
            throw new IllegalStateException("Une tâche devient TERMINEE uniquement après validation du rapport.");
        }

        boolean estAssigne = utilisateurId.equals(tache.getAssignedId());
        boolean estCreateur = utilisateurId.equals(tache.getCreeParID());

        if (tache.getTypeTache() == TypeTache.ATTRIBUEE && !estAssigne) {
            throw new AccessDeniedException("Vous ne pouvez modifier que le statut de vos tâches attribuées.");
        }

        if (tache.getTypeTache() == TypeTache.ATTRIBUEE
                && nouveauStatut == Statut.EN_COURS
                && tache.getAssignedId() == null) {
            throw new IllegalStateException("Il faut d'abord attribuer la tâche avant de la commencer.");
        }

        if (tache.getTypeTache() == TypeTache.ACTIVITE_DECLAREE && !estCreateur) {
            throw new AccessDeniedException("Vous ne pouvez modifier que vos activités déclarées.");
        }

        // On ne rejette que ce qu'on nous a attribué
        if (nouveauStatut == Statut.REJETEE && tache.getTypeTache() != TypeTache.ATTRIBUEE) {
            throw new IllegalStateException("Seule une tâche attribuée peut être rejetée.");
        }

        // Transitions autorisées
        boolean transitionValide =
                (ancienStatut == Statut.EN_ATTENTE && nouveauStatut == Statut.EN_COURS) ||
                (ancienStatut == Statut.EN_ATTENTE && nouveauStatut == Statut.REJETEE) ||
                (ancienStatut == Statut.EN_COURS && nouveauStatut == Statut.EN_REVISION) ||
                (ancienStatut == Statut.EN_COURS && nouveauStatut == Statut.REJETEE) ||
                (ancienStatut == Statut.EN_REVISION && nouveauStatut == Statut.EN_COURS);

        if (!transitionValide) {
            throw new IllegalStateException("Transition interdite : " + ancienStatut + " vers " + nouveauStatut);
        }

        tache.setStatut(nouveauStatut);
        Tache saved = tacheRepository.save(tache);

        // --- AJOUT ---
        auditHelper.log("MODIFIER_STATUT_TACHE", "A changé le statut de la tâche : " + saved.getTitre() + " de " + ancienStatut + " vers " + nouveauStatut);

        return tacheMapper.toDto(saved);
    }

    // DELETE
    @Override
    public void supprimerTache(UUID id) {

        Tache tache = trouverTache(id);

        tacheRepository.delete(tache);
        auditHelper.log("SUPPRIMER_TACHE", "A supprimé la tâche : " + tache.getTitre() + " (id=" + id + ")");
    }

    // Méthodes privées
    private Tache trouverTache(UUID id) {

        return tacheRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Tâche introuvable : " + id
                ));
    }

    private Categorie trouverCategorie(UUID categorieId) {

        return categorieRepository.findById(categorieId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Catégorie introuvable : " + categorieId
                ));
    }

    private UUID obtenirUtilisateurConnecteId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().equals("anonymousUser")) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Vous devez être connecté."
            );
        }

        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "L'identité authentifiée ne contient pas un UUID valide.", e
            );
        }
    }
}
