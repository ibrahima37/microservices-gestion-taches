package magestion.tache.utilisateurservice.gestionUtilisateur.exceptions;

public class PersonneNotFoundException extends RuntimeException {

    public PersonneNotFoundException(String message) {
        super(message);
    }
}