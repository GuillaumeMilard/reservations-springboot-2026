package be.iccbxl.pid.reservations_springboot.dto;

import be.iccbxl.pid.reservations_springboot.validation.PasswordMatches;
import be.iccbxl.pid.reservations_springboot.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@PasswordMatches(message = "Les mots de passe ne correspondent pas")
public class UserProfileDto {

    //private Long id;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(min = 2, max = 60,
            message = "Le prénom doit contenir entre 2 et 60 caractères.")
    private String firstname;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(min = 2, max = 60,
            message = "Le nom doit contenir entre 2 et 60 caractères.")
    private String lastname;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 255)
    private String email;

    @NotBlank(message = "La langue est obligatoire.")
    @Pattern(regexp = "fr|nl|en",
            message = "La langue sélectionnée n'est pas valide.")
    private String langue;

    /**
    Informations visibles mais non modifiables
    private String login;
    private String role;
    **/

    // Mot de passe actuel : vérification des opérations sensibles
    private String currentPassword;

    // Nouveau mot de passe optionnel
    @StrongPassword
    private String password;

    // Confirmation du nouveau mot de passe
    private String confirmPassword;
}
