package be.iccbxl.pid.reservations_springboot.validation;

import be.iccbxl.pid.reservations_springboot.dto.UserRegistrationDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements
        ConstraintValidator<PasswordMatches, UserRegistrationDto>{

    @Override
    public boolean isValid(UserRegistrationDto dto, ConstraintValidatorContext context) {

        // Ne pas vérifier la concordance des mots de passe si le DTO est absent
        // et éviter une NullPointerException
        if (dto == null){
            return true;
        }

        // La présence des mots de passe est vérifiée par @NotBlank
        if (dto.getPassword() == null || dto.getPassword().isBlank()
                || dto.getConfirmPassword() == null
                || dto.getConfirmPassword().isBlank()) {
            return true;
        }

        // Vérifier la concordance des mots de passe
        if (dto.getPassword().equals(dto.getConfirmPassword())) {
            return true;
        }

        // Associer l'erreur au champ confirmPassword
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(
                        context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("confirmPassword")
                .addConstraintViolation();

        return dto.getPassword().equals(dto.getConfirmPassword());
    }

}
