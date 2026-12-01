package magestion.tache.utilisateurservice.gestionUtilisateur.dtos.creation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import magestion.tache.utilisateurservice.gestionUtilisateur.utils.ValidEmail;
import magestion.tache.utilisateurservice.gestionUtilisateur.utils.ValidPassword;
import magestion.tache.utilisateurservice.gestionUtilisateur.utils.ValidPhone;

import java.util.Set;
import java.util.UUID;

@Getter @Setter @Builder
@AllArgsConstructor @NoArgsConstructor
public class CreerPersonneDto {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "Les prénoms sont obligatoires")
    @Size(max = 150)
    private String prenoms;

    @NotBlank(message = "L'adresse email est obligatoire")
    @ValidEmail
    @Size(max = 180)
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @ValidPassword
    private String motDePasse;

    @Size(max = 30)
    @ValidPhone
    private String telephone;

    @Size(max = 255)
    private String adresse;

}
