package be.iccbxl.pid.reservations_springboot.repository;

import be.iccbxl.pid.reservations_springboot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Rechercher un utilisateur par son login (authentification et consultation)
    Optional<User> findByLogin(String login);

    // Rechercher un utilisateur par son adresse e-mail
    Optional<User> findByEmail(String email);

    // Rechercher les utilisateurs par leur nom de famille
    List<User> findByLastname(String lastname);

    // Vérifier l'existence d'un login
    boolean existsByLogin(String login);
    
    // Vérifier l'existence d'une adresse e-mail
    boolean existsByEmail(String email);

    // Vérifier si l'adresse e-mail appartient à un autre utilisateur
    boolean existsByEmailAndIdNot(String email, Long id);



}
