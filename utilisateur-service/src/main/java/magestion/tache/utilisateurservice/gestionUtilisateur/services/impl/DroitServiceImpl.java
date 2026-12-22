package magestion.tache.utilisateurservice.gestionUtilisateur.services.impl;

import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request.DroitRequestDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.DroitResponseDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Profil;
import magestion.tache.utilisateurservice.gestionUtilisateur.mappers.ints.DroitMapper;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.DroitRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.PersonneRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.ProfilRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.AuditService;
import magestion.tache.utilisateurservice.gestionUtilisateur.services.ints.DroitService;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional
public class DroitServiceImpl implements DroitService {

    private final DroitRepository droitRepository;
    private final ProfilRepository profilRepository;
    private final DroitMapper droitMapper;
    private final AuditService auditService;
    private final PersonneRepository personneRepo;
    private final CurrentUserService currentUser;

    @Override
    public DroitResponseDto creerDroit(DroitRequestDto dto) {
        String code = dto.getCode().trim().toUpperCase();
        if (droitRepository.existsByCode(code)) {
            throw new RuntimeException("Le droit " + code + " existe déjà");
        }
        Droit saved = droitRepository.save(droitMapper.toEntity(dto));
        auditService.logAction(currentUser.currentUser(), "CREER_DROIT", "A créé le droit : " + dto.getCode() + " - " + dto.getLibelle());
        return droitMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DroitResponseDto> listerDroits() {
        auditService.logAction(currentUser.currentUser(), "LISTER_DROIT", "A lister le droit : ");
        return droitRepository.findAll(Sort.by("code"))
                .stream()
                .map(droitMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DroitResponseDto getDroitParId(UUID id) {
        Droit droit = droitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Droit introuvable : " + id));
        return droitMapper.toResponse(droit);
    }

    @Override
    @Transactional(readOnly = true)
    public DroitResponseDto getDroitParCode(String code) {
        Droit droit = droitRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Droit introuvable : " + code));
        return droitMapper.toResponse(droit);
    }

    @Override
    public DroitResponseDto modifierDroit(UUID id, DroitRequestDto dto) {
        Droit droit = droitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Droit introuvable : " + id));

        // Si on change le code, on vérifie qu'il n'existe pas déjà
        if (dto.getCode() != null && !droit.getCode().equalsIgnoreCase(dto.getCode())) {
            if (droitRepository.existsByCode(dto.getCode().toUpperCase())) {
                throw new RuntimeException("Le droit " + dto.getCode() + " existe déjà");
            }
        }
        droitMapper.updateEntity(droit, dto);

        // ... ton code de modif
        auditService.logAction(currentUser.currentUser(), "MODIFIER_DROIT", "A modifié le droit : " + droit.getCode());
        return droitMapper.toResponse(droitRepository.save(droit));
    }

    @Override
    public void supprimerDroit(UUID id) {

        Droit droit = droitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Droit introuvable : " + id));

        // On le retire de tous les profils qui l'ont coché
        List<Profil> profilsQuiLutilisent = profilRepository.findAll().stream()
                .filter(p -> p.getDroits().contains(droit))
                .toList();

        profilsQuiLutilisent.forEach(p -> p.getDroits().remove(droit));
        profilRepository.saveAll(profilsQuiLutilisent);

        auditService.logAction(currentUser.currentUser(), "SUPPRIMER_DROIT", "A supprimé le droit : " + droit.getCode());

        droitRepository.delete(droit);
    }
}