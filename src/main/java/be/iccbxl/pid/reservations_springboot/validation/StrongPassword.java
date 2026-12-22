package be.iccbxl.pid.reservations_springboot.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StrongPasswordValidator.class)
@Documented
public @interface StrongPassword {

    String DEFAULT_MESSAGE =
            "Le mot de passe doit contenir au moins 8 caractères, "
            + "une majuscule, une minuscule, un chiffre et "
            + "un caractère spécial autorisé, sans dépasser 72 octets.";

    String message() default DEFAULT_MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
