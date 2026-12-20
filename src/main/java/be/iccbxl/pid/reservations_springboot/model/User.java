package be.iccbxl.pid.reservations_springboot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'Identifiant est obligatoire.")
    @Size(max = 60, message = "L'identifiant ne peut pas dépasser 60 caractères.")
    @Column(nullable = false, unique = true, length = 60)
    private String login;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Column(nullable = false, length = 255)
    private String password;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(min = 2, max = 60, message = "Le prénom doit contenir entre 2 et 60 caractères.")
    @Column(nullable = false, length = 60)
    private String firstname;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(min = 2, max = 60, message = "Le nom doit contenir entre 2 et 60 caractères.")
    @Column(nullable = false, length = 60)
    private String lastname;

    @NotBlank(message = " L'adresse e-mail est obligatoire.")
    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 255, message = "L'adresse e-mail ne peut pas dépasser 255 caractères.")
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank (message = "La langue est obligatoire.")
    @Pattern(regexp = "fr|en|nl", message = "La langue sélectionnée n'est pas prise en charge.")
    @Column(nullable = false, length = 2)
    private String langue;

    @NotNull(message = "Le rôle est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Override
    public String toString() {
        return login + "(" + firstname + " " + lastname + "-" + role + ")";
    }

}
