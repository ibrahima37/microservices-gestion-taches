package magestion.tache.utilisateurservice.gestionUtilisateur.mappers.impl;

import lombok.RequiredArgsConstructor;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.creation.CreerProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.dtos.response.ProfilDto;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Profil;
import magestion.tache.utilisateurservice.gestionUtilisateur.mappers.ints.DroitMapper;
import magestion.tache.utilisateurservice.gestionUtilisateur.mappers.ints.ProfilMapper;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.PersonneRepository;
import magestion.tache.utilisateurservice.gestionUtilisateur.repository.ProfilRepository;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProfilMapperImpl implements ProfilMapper {

    private final ProfilRepository profilRepository;
    private final PersonneRepository personneRepository;
    private final DroitMapper droitMapper;

    @Override
    public Profil toEntity(CreerProfilDto dto) {
        if (dto == null){
            return null;
        }
        return Profil.builder()
                .nomProfil(dto.getNomProfil())
                .description(dto.getDescription())
                .build();
    }

    @Override
    public ProfilDto toDto(Profil profil) {
        if (profil == null){
            return null;
        }

        return ProfilDto.builder()
                .id(profil.getId())
                .nomProfil(profil.getNomProfil())
                .description(profil.getDescription())
                .droits(profil.getDroits().stream()
                        .map(droitMapper::toResponse)
                        .collect(Collectors.toSet()))
                .utilisateursCount(personneRepository.countByProfils_Id(profil.getId()))
                .build();
    }
}
