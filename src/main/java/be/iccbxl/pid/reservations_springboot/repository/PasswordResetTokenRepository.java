package be.iccbxl.pid.reservations_springboot.repository;

import be.iccbxl.pid.reservations_springboot.model.PasswordResetToken;
import be.iccbxl.pid.reservations_springboot.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;


import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    // Rechercher un jeton à partir de son empreinte.
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    // Rechercher le jeton déjà associé à un utilisateur.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findByUser(User user);

    // Supprimer un jeton.
    void deleteByTokenHash(String tokenHash);

    // Supprimer les jetons expirés
    void deleteByExpiresAtLessThanEqual(LocalDateTime date);

    //
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findForUpdateByTokenHash(String tokenHash);

}
