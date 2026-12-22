package magestion.tache.utilisateurservice.gestionUtilisateur.securites;

import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CustomUserDetails implements UserDetails {

    private final Personne personne;
    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(Personne personne) {
        this.personne = personne;
        this.authorities = personne.getProfils().stream()
                .map(p -> new SimpleGrantedAuthority("ROLE_" + p.getNomProfil()))
                .collect(Collectors.toList());
    }

    public Personne getPersonne() {
        return personne;
    }
    public UUID getPersonneId() {
        return personne.getId();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return personne.getMotDePasse();
    }

    @Override
    public String getUsername() {
        return personne.getId().toString();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return personne.getStatut();
    }
}
