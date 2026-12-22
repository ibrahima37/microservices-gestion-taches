package magestion.tache.utilisateurservice.gestionUtilisateur.services.impl;

import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.creation.CreerProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.ProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Profil;
import magestion.tache.utilisateurservice.gestionUtilisateur.exceptions.AucunProfilException;
import magestion.tache.utilisateurservice.gestionUtilisateur.exceptions.DuplicateResourceException;
import magestion.tache.utilisateurservice.gestionUtilisateur.exceptions.PersonneNotFoundException;
import magestion.tache.utilisateurservice.gestionUtilisateur.exceptions.ProfilNotFoundException;
import magestion.tache.utilisateurservice.gestionUtilisateur.mappers.ints.ProfilMapper;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.DroitRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.PersonneRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.ProfilRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.AuditService;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.ProfilService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfilServiceImpl implements ProfilService {

    private final ProfilRepository profilRepository;
    private final DroitRepository droitRepository;
    private final ProfilMapper profilMapper;
    private final PersonneRepository personneRepository;
    private final AuditService auditService;
    private final CurrentUserService currentUser;

    @Override
    public ProfilDto creerProfil(CreerProfilDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Les données du profil sont obligatoires."
            );
        }

        if (profilRepository.existsByNomProfil(dto.getNomProfil())) {
            throw new DuplicateResourceException(
                    "Un profil portant ce nom existe déjà : "
                            + dto.getNomProfil()
            );
        }

        Profil profil = profilMapper.toEntity(dto);

        Profil profilEnregistre = profilRepository.save(profil);

        auditService.logAction(currentUser.currentUser(), "CREER_PROFIL", "A créé le profil : " + dto.getNomProfil());

        return profilMapper.toDto(profilEnregistre);
    }

    @Override
    public ProfilDto modifierProfil(UUID id, CreerProfilDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Les données du profil sont obligatoires."
            );
        }

        Profil profil = profilRepository.findById(id)
                .orElseThrow(() -> new ProfilNotFoundException(
                        "Profil introuvable avec l'identifiant : " + id
                ));

        if (profilRepository.existsByNomProfilAndIdNot(
                dto.getNomProfil(), id)) {
            throw new DuplicateResourceException(
                    "Un autre profil porte déjà ce nom : "
                            + dto.getNomProfil()
            );
        }

        profil.setNomProfil(dto.getNomProfil());
        profil.setDescription(dto.getDescription());

        Profil profilModifie = profilRepository.save(profil);

        auditService.logAction(currentUser.currentUser(), "MODIFIER_PROFIL", "A modifié le profil : " + dto.getNomProfil());

        return profilMapper.toDto(profilModifie);
    }

    @Override
    public ProfilDto updateDroits(UUID id, Set<String> codes) {

        Profil profil = profilRepository.findById(id)
                .orElseThrow(() -> new ProfilNotFoundException(
                        "Profil introuvable avec l'identifiant : " + id
                ));

        if (codes == null || codes.isEmpty()){
            profil.setDroits(new HashSet<>());
        } else {
            Set<Droit> nouveauxDroits = codes.stream()
                    .map(code -> droitRepository.findByCode(code.trim().toUpperCase())
                            .orElseThrow(() -> new RuntimeException("Droit introuvable : " + code)))
                    .collect(Collectors.toSet());
            profil.setDroits(nouveauxDroits);
        }

        auditService.logAction(currentUser.currentUser(), "MODIFIER_DROITS_PROFIL", "A mis à jour les droits du profil " + id + " : " + codes);

        return profilMapper.toDto(profilRepository.save(profil));
    }

    @Override
    @Transactional(readOnly = true)
    public ProfilDto trouverProfilParId(UUID id) {

        Profil profil = profilRepository.findById(id)
                .orElseThrow(() -> new ProfilNotFoundException(
                        "Profil introuvable avec l'identifiant : " + id
                ));

        return profilMapper.toDto(profil);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfilDto> listerProfils() {

        return profilRepository.findAll()
                .stream()
                .map(profilMapper::toDto)
                .toList();
    }

    @Override
    public void supprimerProfil(UUID id) {

        Profil profil = profilRepository.findById(id)
                .orElseThrow(() -> new ProfilNotFoundException(
                        "Profil introuvable avec l'identifiant : " + id
                ));

        if (profil.getNomProfil().equals("SUPER_ADMIN") || profil.getNomProfil().equals("ADMIN") || profil.getNomProfil().equals("UTILISATEUR")) {
            throw new IllegalArgumentException("Impossible de supprimer le profil système " + profil.getNomProfil());
        }

        auditService.logAction(currentUser.currentUser(), "SUPPRIMER_PROFIL", "A supprimé le profil : " + profil.getNomProfil());

        profilRepository.delete(profil);
    }

    @Override
    public void attribuerProfilAUnePersonne(UUID id, UUID personneId) {

        Profil profil = profilRepository.findById(id)
                .orElseThrow(() -> new ProfilNotFoundException("Profil introuvable : " + id));

        Personne personne = personneRepository.findById(personneId)
                .orElseThrow(() -> new PersonneNotFoundException("Personne introuvable : " + personneId));

        // ✅ 1. PROTECTION : Déjà attribué -> 409
        if (personne.getProfils().contains(profil)) {
            throw new DuplicateResourceException(
                    "La personne " + personne.getEmail() + " a déjà le profil " + profil.getNomProfil()
            );
        }

        auditService.logAction(currentUser.currentUser(), "ATTRIBUER_PROFIL", "A attribué profil " + id + " à personne " + personneId);

        personne.getProfils().add(profil);
        personneRepository.save(personne);
    }

    @Override
    @Transactional
    public void retirerProfilDunePersonne(UUID id, UUID personneId) {

        Profil profil = profilRepository.findById(id)
                .orElseThrow(() -> new ProfilNotFoundException("Profil introuvable : " +id));

        Personne personne = personneRepository.findById(personneId)
                .orElseThrow(() -> new PersonneNotFoundException("Personne introuvable : " + personneId));

        // PROTECTION : La personne n'a pas ce profil
        if (!personne.getProfils().contains(profil)) {
            throw new PersonneNotFoundException(
                    "La personne " + personne.getEmail() + " n'a pas le profil " + profil.getNomProfil()
            );
        }

        // PROTECTION : On ne peut pas retirer le DERNIER profil
        // Sinon la personne aura 0 profil et ne pourra plus se connecter
        if (personne.getProfils().size() <= 1) {
            throw new AucunProfilException(
                    "Impossible de retirer le dernier profil de " + personne.getEmail() +
                            ". Une personne doit avoir au moins un profil pour pouvoir se connecter."
            );
        }

        // PROTECTION : On ne peut pas retirer SUPER_ADMIN au dernier Super Admin
        if (profil.getNomProfil().equals("SUPER_ADMIN")) {
            long nbSuperAdmin = personneRepository.countByProfils_NomProfil("SUPER_ADMIN");
            if (nbSuperAdmin <= 1) {
                throw new IllegalArgumentException(
                        "Impossible de retirer le profil SUPER_ADMIN : il doit rester au moins un Super Admin dans le système."
                );
            }
        }

        auditService.logAction(currentUser.currentUser(), "RETIRER_PROFIL", "A retiré profil " + id + " à personne " + personneId);

        personne.getProfils().remove(profil);
        personneRepository.save(personne);
    }

    @Override
    @Transactional
    public void remplacerProfilsDunePersonne(UUID personneId, Set<UUID> nouveauxProfilIds) {

        Personne personne = personneRepository.findById(personneId)
                .orElseThrow(() -> new PersonneNotFoundException("Personne introuvable : " + personneId));

        if (nouveauxProfilIds == null || nouveauxProfilIds.isEmpty()) {
            throw new AucunProfilException("Une personne doit avoir au moins un profil.");
        }

        Set<Profil> nouveauxProfils = nouveauxProfilIds.stream()
                .map(profilId -> profilRepository.findById(profilId)
                        .orElseThrow(() -> new ProfilNotFoundException("Profil introuvable : " + profilId)))
                .collect(Collectors.toSet());

        // ✅ Protection dernier Super Admin
        boolean personneEstDernierSuperAdmin = personne.getProfils().stream()
                .anyMatch(p -> p.getNomProfil().equals("SUPER_ADMIN"))
                && personneRepository.countByProfils_NomProfil("SUPER_ADMIN") <= 1;

        boolean nouveauxContiennentSuperAdmin = nouveauxProfils.stream()
                .anyMatch(p -> p.getNomProfil().equals("SUPER_ADMIN"));

        if (personneEstDernierSuperAdmin && !nouveauxContiennentSuperAdmin) {
            throw new IllegalArgumentException("Impossible de retirer SUPER_ADMIN au dernier Super Admin.");
        }

        auditService.logAction(currentUser.currentUser(), "REMPLACER_PROFILS", "A remplacé les profils de " + personneId);

        personne.setProfils(new HashSet<>(nouveauxProfils));
        personneRepository.save(personne);
    }
}