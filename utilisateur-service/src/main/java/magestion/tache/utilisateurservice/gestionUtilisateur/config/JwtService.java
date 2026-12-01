package magestion.tache.utilisateurservice.gestionUtilisateur.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Droit;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Personne;
import magestion.tache.utilisateurservice.gestionUtilisateur.entities.Profil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateToken(Personne personne) {

        Map<String, Object> claims = new HashMap<>();

        List<String> profils = personne.getProfils().stream()
                .map(Profil::getNomProfil)
                .toList();
        claims.put("profils", profils);

        Set<String> droits = personne.getProfils().stream()
                .flatMap(p -> p.getDroits().stream())
                .map(Droit::getCode)
                .collect(Collectors.toSet());
        claims.put("droits", new ArrayList<>(droits));

        //Ajout
        claims.put("prenoms", personne.getPrenoms());
        claims.put("nom", personne.getNom());
        claims.put("email", personne.getEmail());

        return Jwts.builder()
                .claims(claims)
                .subject(personne.getId().toString())
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis() + jwtExpirationMs)
                )
                .signWith(getKey(), Jwts.SIG.HS256)
                .compact();
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject); // = UUID
    }

    private boolean isTokenExpired(String token) {

        return extractClaims(token)
                .getExpiration()
                .before(new Date());
    }
}
