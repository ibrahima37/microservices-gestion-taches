package magestion.tache.tacheservice.gestionTache.services.impl;

import lombok.RequiredArgsConstructor;
import magestion.tache.tacheservice.gestionTache.dtos.CategorieDto;
import magestion.tache.tacheservice.gestionTache.entities.Categorie;
import magestion.tache.tacheservice.gestionTache.mappers.ints.CategorieMapper;
import magestion.tache.tacheservice.gestionTache.models.AuditHelper;
import magestion.tache.tacheservice.gestionTache.repository.CategorieRepository;
import magestion.tache.tacheservice.gestionTache.services.inter.CategorieService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategorieServiceImpl implements CategorieService {

    private final CategorieRepository categorieRepository;
    private final CategorieMapper categorieMapper;
    private final AuditHelper auditHelper;

    @Override
    public Categorie creerCategorie(CategorieDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException(
                    "Les données de la catégorie sont obligatoires"
            );
        }

        Categorie categorie = categorieMapper.toEntity(dto);
        Categorie saved = categorieRepository.save(categorie);

        // --- AJOUT : log APRÈS le save ---
        auditHelper.log("CREER_CATEGORIE", "A créé la catégorie : " + saved.getNomCategorie() + " (id=" + saved.getId() + ")");

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategorieDto> listerCategories() {
        return categorieRepository.findAll()
                .stream()
                .map(categorieMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategorieDto trouverCategorieParId(UUID id) {
        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Catégorie introuvable avec l'identifiant : " + id
                ));
        return categorieMapper.toDto(categorie);
    }

    @Override
    public Categorie modifierCategorie(
            UUID id,
            CategorieDto nouvelleCategorie) {

        if (nouvelleCategorie == null) {
            throw new IllegalArgumentException(
                    "Les nouvelles données sont obligatoires"
            );
        }

        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Catégorie introuvable avec l'identifiant : " + id
                ));

        String ancienNom = categorie.getNomCategorie();
        categorie.setNomCategorie(nouvelleCategorie.getNomCategorie());

        Categorie saved = categorieRepository.save(categorie);

        // --- AJOUT ---
        auditHelper.log("MODIFIER_CATEGORIE", "A modifié la catégorie : " + ancienNom + " -> " + saved.getNomCategorie() + " (id=" + id + ")");

        return saved;
    }

    @Override
    public void supprimerCategorie(UUID id) {
        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Catégorie introuvable avec l'identifiant : " + id
                ));

        categorieRepository.delete(categorie);

        // --- AJOUT ---
        auditHelper.log("SUPPRIMER_CATEGORIE", "A supprimé la catégorie : " + categorie.getNomCategorie() + " (id=" + id + ")");
    }
}
