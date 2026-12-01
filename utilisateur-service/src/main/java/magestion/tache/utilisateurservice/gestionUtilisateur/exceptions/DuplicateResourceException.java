package magestion.tache.utilisateurservice.gestionUtilisateur.exceptions;


public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}