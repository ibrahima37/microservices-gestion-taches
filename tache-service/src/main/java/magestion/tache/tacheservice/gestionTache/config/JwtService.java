package magestion.tache.tacheservice.gestionTache.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    private Claims extractClaims(String token) {
        return Jwts.parser().verifyWith(getSignKey())
                .build().parseSignedClaims(token).getPayload();
    }

    public String extractUserId(String token) {
        return extractClaims(token).getSubject();
    }

    // --- AJOUTE CES 3 MÉTHODES ---
    public UUID extractPersonneId(String token) {
        return UUID.fromString(extractUserId(token));
    }

    public String extractEmail(String token) {
        return extractClaims(token).get("email", String.class);
    }

    public String extractNomComplet(String token) {
        Claims c = extractClaims(token);
        String nom = c.get("nom", String.class);
        String prenoms = c.get("prenoms", String.class);
        return (nom != null ? nom : "") + " " + (prenoms != null ? prenoms : "");
    }

    public List<String> extractProfils(String token) {
        List<?> profils = extractClaims(token).get("profils", List.class);
        if (profils == null) return List.of();
        return profils.stream().map(Object::toString).toList();
    }

    public List<String> extractDroits(String token) {
        List<?> droits = extractClaims(token).get("droits", List.class);
        if (droits == null) return List.of();
        return droits.stream().map(Object::toString).toList();
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().verifyWith(getSignKey())
                    .build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}