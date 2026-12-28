package be.iccbxl.pid.reservations_springboot.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class StrongPasswordValidator
            implements ConstraintValidator<StrongPassword, String> {

        // Entre 8 et 72 caractères inclus : Au moins une minuscule, une majuscule, un chiffre
        // et un caractère spécial parmi les caractères autorisés
        private static final Pattern PASSWORD_PATTERN = Pattern.compile(
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&._#^-])[A-Za-z\\d@$!%*?&._#^-]{8,72}$"
        );

        @Override
        public boolean isValid(String password,
                               ConstraintValidatorContext context) {

            // La présence du mot de passe est vérifiée par @NotBlank
            if (password == null || password.isBlank()) {
                return true;
            }
            return isStrongPassword(password);
        }

        // Vérification réutilisable de la politique du mot de passe
        public static boolean isStrongPassword(String password) {

            return password != null
                    && PASSWORD_PATTERN.matcher(password).matches();
        }
}
