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
@PasswordMatches
public class UserRegistrationDto {

    @NotBlank(message = "Le prenom est obligatoire")
    @Size(min = 2, max = 60,
            message = "Le prénom doit contenir entre 2 et 60 caractères.")
    private String firstname;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(min = 2, max = 60,
            message = "Le nom doit contenir entre 2 et 60 caractères.")
    private String lastname;

    @NotBlank(message = "Le login est obligatoire.")
    @Size(min = 4, max = 20,
            message = "Le login doit contenir entre 4 et 20 caractères.")
    private String login;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @StrongPassword
    private String password;

    @NotBlank(message = "Veuillez confirmer votre mot de passe")
    private String confirmPassword;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Le format de l'adresse e-mail n'est pas valide.")
    @Size(max = 255,
            message = "L'adresse e-mail ne peut pas dépasser 255 caractères.")
    private String email;

    @NotBlank(message = "La langue est obligatoire.")
    @Pattern(regexp = "fr|nl|en",
            message = "La langue sélectionnée n'est pas prise en charge.")
    private String langue;

}
