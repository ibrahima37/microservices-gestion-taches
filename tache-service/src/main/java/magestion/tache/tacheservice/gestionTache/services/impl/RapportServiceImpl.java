package magestion.tache.tacheservice.gestionTache.services.impl;

import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.dtos.PersonneDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportRequestDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportResponseDto;
import magestion.tache.tacheservice.gestionTache.dtos.RapportStatutDto;
import magestion.tache.tacheservice.gestionTache.entities.Rapport;
import magestion.tache.tacheservice.gestionTache.entities.Tache;
import magestion.tache.tacheservice.gestionTache.enums.StatutRapport;
import magestion.tache.tacheservice.gestionTache.mappers.ints.RapportMapper;
import magestion.tache.tacheservice.gestionTache.models.UtilisateurClient;
import magestion.tache.tacheservice.gestionTache.repository.RapportRepository;
import magestion.tache.tacheservice.gestionTache.repository.TacheRepository;
import magestion.tache.tacheservice.gestionTache.services.inter.RapportService;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RapportServiceImpl implements RapportService {

    private final RapportRepository rapportRepository;
    private final TacheRepository tacheRepository;
    private final UtilisateurClient utilisateurClient;
    private final RapportMapper rapportMapper;

    @Override
    public RapportResponseDto creerRapport(RapportRequestDto dto) {

        String userIdStr = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID auteurId = UUID.fromString(userIdStr);

        if (userIdStr == null || userIdStr.isBlank()) {
            throw new RuntimeException("Utilisateur non authentifié - token sans userId");
        }

        UUID userId;
        try {
            userId = UUID.fromString(userIdStr);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("userId invalide dans le token : " + userIdStr + " - Ton filtre doit mettre l'userId en principal, pas l'email");
        }

        PersonneDto personneDto = utilisateurClient.trouverPersonneParId(userId);

        Tache tache = tacheRepository.findById(dto.getTacheId())
                .orElseThrow(() -> new ResourceNotFoundException("Tâche introuvable"));

        if (tache.getAssignedId() != null && !tache.getAssignedId().equals(auteurId)) {
            throw new RuntimeException("Cette tâche n'est pas assignée à l'utilisateur connecté");
        }

        Rapport rapport = Rapport.builder()
                .titre(dto.getTitre())
                .contenu(dto.getContenu())
                .auteurId(auteurId)
                .auteurNom(personneDto.nom())
                .auteurPrenom(personneDto.prenoms())
                .dateRapport(LocalDateTime.now())
                .tache(tache)
                .signature(dto.getSignature())
                .nomSignataire(dto.getNomSignataire())
                .dateSignature(LocalDateTime.now())
                .build();

        Rapport saved = rapportRepository.save(rapport);
        return rapportMapper.toResponse(saved);
    }

    @Override
    public RapportResponseDto modifierStatut(UUID rapportId, RapportStatutDto dto) {

        Rapport rapport = rapportRepository.findById(rapportId)
                .orElseThrow(() -> new ResourceNotFoundException("Rapport introuvable"));

        if (rapport.getStatut() == StatutRapport.VALIDE) {
            throw new IllegalStateException("Ce rapport est déjà validé");
        }

        if (dto.getStatut() == StatutRapport.A_CORRIGER && (dto.getRetourAdmin() == null || dto.getRetourAdmin().isBlank())) {
            throw new IllegalArgumentException("Tu dois mettre un retour pour demander une correction");
        }

        if (dto.getStatut() == StatutRapport.SOUMIS) {
            throw new IllegalArgumentException("L'admin ne peut mettre que VALIDE ou A_CORRIGER");
        }

        rapport.setStatut(dto.getStatut());
        rapport.setRetourAdmin(dto.getRetourAdmin());
        rapport.setDateValidation(LocalDateTime.now());

        Rapport saved = rapportRepository.save(rapport);
        return rapportMapper.toResponse(saved);
    }

    @Override
    public List<RapportResponseDto> listerRapportParUtilisateur(UUID utilisateurId) {
        // ✅ 1. On vérifie que l'utilisateur existe vraiment dans utilisateur-service
        // C'est ici que ton trouverPersonneParId sert !
        PersonneDto personneDto = utilisateurClient.trouverPersonneParId(utilisateurId);

        // ✅ 2. On récupère tous ses rapports avec son auteurId
        List<Rapport> rapports = rapportRepository.findByAuteurId(personneDto.id());

        // ✅ 3. On convertit en DTO avec le nom de l'auteur
        return rapports.stream()
                .map(r -> {
                    RapportResponseDto dto = rapportMapper.toResponse(r);
                    dto.setAuteurNom(personneDto.nom() + " " + personneDto.prenoms());
                    return dto;
                })
                .toList();
    }

    @Override
    public List<RapportResponseDto> getAllRapports() {
        return rapportRepository.findAll().stream()
                .map(rapportMapper::toResponse)
                .toList();
    }

    @Override
    public List<RapportResponseDto> listerMesRapports() {
        String userIdStr = SecurityContextHolder.getContext().getAuthentication().getName();
        if (userIdStr == null || userIdStr.isBlank()) {
            throw new RuntimeException("Utilisateur non authentifié - token sans userId");
        }

        UUID userId;
        try {
            userId = UUID.fromString(userIdStr);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("userId invalide dans le token : " + userIdStr + " - Ton filtre doit mettre l'userId en principal, pas l'email");
        }

        PersonneDto personneDto = utilisateurClient.trouverPersonneParId(userId);
        return listerRapportParUtilisateur(personneDto.id());
    }

    @Override
    @Transactional
    public RapportResponseDto modifierRapport(UUID rapportId, RapportRequestDto dto) {
        String userIdStr = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID userId = UUID.fromString(userIdStr);

        Rapport rapport = rapportRepository.findById(rapportId)
                .orElseThrow(() -> new RuntimeException("Rapport introuvale"));

        if(!rapport.getAuteurId().equals(userId)){
            throw  new RuntimeException("Tu ne peux modifier que tes propres rapports");
        }

        if (rapport.getStatut() != StatutRapport.A_CORRIGER){
            throw new RuntimeException("Tu ne peux modifier que les raports à corriger. Statut actuel : " + rapport.getStatut());
        }

        rapport.setTitre(dto.getTitre());
        rapport.setContenu(dto.getContenu());

        rapport.setStatut(StatutRapport.SOUMIS);
        rapport.setRetourAdmin(null);
        rapport.setDateRapport(LocalDateTime.now());

        return rapportMapper.toResponse(rapportRepository.save(rapport));
    }
}
