package be.iccbxl.pid.reservations_springboot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "types")
public class Type {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @NotBlank(message = "Le type est obligatoire")
    @Size(min = 2, max = 30,
            message = "Le type doit contenir entre 2 et 30 caractères")
    @Column(name = "type", nullable = false, unique = true, length = 30)
    private String type;

    //Constructeur avec un paramètre pour initialiser le champ "type"
    public Type(String type) {
        this.type = type;
    }

    // Méthode toString() pour retourner la valeur du champ "type"
    // sous forme de chaîne de caractères
    @Override
    public String toString() {
        return  type;
    }

}
