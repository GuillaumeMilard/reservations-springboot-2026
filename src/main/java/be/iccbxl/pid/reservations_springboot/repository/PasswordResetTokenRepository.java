package be.iccbxl.pid.reservations_springboot.repository;

import be.iccbxl.pid.reservations_springboot.model.PasswordResetToken;
import be.iccbxl.pid.reservations_springboot.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;


import java.time.LocalDateTime;
import java.util.Optional;

// Gérer la persistance des jetons de réinitialisation du mot de passe
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    // Rechercher un jeton à partir de son empreinte.
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    // Rechercher et verrouiller le jeton associé à un utilisateur
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findByUser(User user);

    // Rechercher et verrouiller le jeton associé à un hash de jeton
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findForUpdateByTokenHash(String tokenHash);

    // Supprimer un jeton à partir de son empreinte
    void deleteByTokenHash(String tokenHash);

    // Supprimer les jetons expirés, c'est-à-dire dont la date d'expiration est antérieure
    // ou égale à la date passée en paramètre.
    void deleteByExpiresAtLessThanEqual(LocalDateTime date);

}
