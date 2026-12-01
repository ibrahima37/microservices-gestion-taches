package magestion.tache.utilisateurservice.gestionUtilisateur.mappers.impl;

import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.request.DroitRequestDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.DroitResponseDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;
import magestion.tache.utilisateurservice.gestionUtilisateur.mappers.ints.DroitMapper;
import org.springframework.stereotype.Component;

@Component
public class DroitMapperImpl implements DroitMapper {

    @Override
    public Droit toEntity(DroitRequestDto dto) {
        if (dto == null) return null;
        return Droit.builder()
                .code(dto.getCode().trim().toUpperCase())
                .libelle(dto.getLibelle() != null && !dto.getLibelle().isBlank()
                        ? dto.getLibelle().trim() : dto.getCode().trim().toUpperCase())
                .build();
    }

    @Override
    public DroitResponseDto toResponse(Droit entity) {
        if (entity == null) return null;
        return DroitResponseDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .libelle(entity.getLibelle())
                .build();
    }

    @Override
    public void updateEntity(Droit entity, DroitRequestDto dto) {
        if (dto.getCode() != null) entity.setCode(dto.getCode().trim().toUpperCase());
        if (dto.getLibelle() != null) entity.setLibelle(dto.getLibelle());
    }
}