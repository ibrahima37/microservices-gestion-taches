package magestion.tache.utilisateurservice.gestionUtilisateur.exceptions;

public class CompteDesactiveException extends RuntimeException {
    public CompteDesactiveException(String message) {
        super(message);
    }
}