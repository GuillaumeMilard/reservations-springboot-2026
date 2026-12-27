package be.iccbxl.pid.reservations_springboot.repository;

import be.iccbxl.pid.reservations_springboot.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {

    // Rechercher un utilisateur par son login (authentification et consultation)
    Optional<User> findByLogin(String login);

    List<User> findByLastname(String lastname);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Vérifier si une adresse e-mail est utilisée par un autre utilisateur
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByLogin(String login);

}
