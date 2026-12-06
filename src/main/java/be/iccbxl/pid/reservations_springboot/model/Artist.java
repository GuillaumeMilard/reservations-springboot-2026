package be.iccbxl.pid.reservations_springboot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="artists")
public class Artist {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The Firstname must not be empty")
    @Size(min = 2, max = 60, message = "The Firstname must be between 2 and 60 characters long")
    private String firstname;

    @NotBlank(message = "The Lastname must not be empty")
    @Size(min = 2, max = 60, message = "The Lastname must be between 2 and 60 characters long")
    private String lastname;

    @Override
    public String toString() {
        return firstname + " " + lastname;
    }
}