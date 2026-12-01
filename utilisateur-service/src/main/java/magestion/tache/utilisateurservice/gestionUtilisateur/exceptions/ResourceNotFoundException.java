package magestion.tache.utilisateurservice.gestionUtilisateur.exceptions;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}