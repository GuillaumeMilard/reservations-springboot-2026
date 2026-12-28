package be.iccbxl.pid.reservations_springboot.validation;

import be.iccbxl.pid.reservations_springboot.dto.UserProfileDto;
import be.iccbxl.pid.reservations_springboot.dto.UserRegistrationDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Objects;

public class PasswordMatchesValidator implements
        ConstraintValidator<PasswordMatches, Object>{

    @Override
    public boolean isValid(Object dto, ConstraintValidatorContext context) {

        // Ne pas vérifier la concordance des mots de passe si le DTO est absent
        // et éviter une NullPointerException
        if (dto == null){
            return true;
        }

        String password ;
        String confirmPassword ;

        // Récupérer les mots de passe selon le type de DTO
        if (dto instanceof UserRegistrationDto userRegistrationDto) {
            password = userRegistrationDto.getPassword();
            confirmPassword = userRegistrationDto.getConfirmPassword();

        } else if (dto instanceof UserProfileDto userProfileDto) {
            password = userProfileDto.getPassword();
            confirmPassword = userProfileDto.getConfirmPassword();

        } else {
            throw new IllegalArgumentException(
                    "Type de DTO non pris en charge.");
        }

        // Si les deux champs sont vides, le mot de passe reste inchangé
        if ((password == null || password.isBlank())
                && (confirmPassword == null || confirmPassword.isBlank())) {
            return true;
        }

        // Vérifier la concordance des mots de passe
        if (Objects.equals(password, confirmPassword)) {
            return true;
        }

        // Associer l'erreur au champ confirmPassword
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(
                        context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("confirmPassword")
                .addConstraintViolation();

        return false;
    }

}
