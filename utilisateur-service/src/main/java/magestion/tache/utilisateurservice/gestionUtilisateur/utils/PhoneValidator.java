package magestion.tache.utilisateurservice.gestionUtilisateur.utils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneValidator implements ConstraintValidator<ValidPhone, String> {
    @Override
    public boolean isValid(String phone, ConstraintValidatorContext context) {
        if (phone == null || phone.isBlank()) return true;
        return ValidationUtils.isValidPhone(phone);
    }
}
