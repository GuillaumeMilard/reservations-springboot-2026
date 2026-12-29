package be.iccbxl.pid.reservations_springboot.service;

import be.iccbxl.pid.reservations_springboot.model.PasswordResetToken;
import be.iccbxl.pid.reservations_springboot.model.User;
import be.iccbxl.pid.reservations_springboot.repository.PasswordResetTokenRepository;
import be.iccbxl.pid.reservations_springboot.validation.StrongPasswordValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
// Gérer les jetons et la réinitialisation des mots de passe
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // Créer un jeton de réinitialisation du mot de passe
    @Transactional
    public String createTokenForUser(User user) {

        // Supprimer le jeton précédent, s'il existe
        tokenRepository.findByUser(user).ifPresent(existingToken -> {
            tokenRepository.delete(existingToken);
            tokenRepository.flush();
        });

        // Générer un nouveau jeton
        String token = UUID.randomUUID().toString();

        // Déterminer la date et l'heure de création
        LocalDateTime now = LocalDateTime.now();

        // Créer et initialiser le jeton de réinitialisation
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setTokenHash(hashToken(token));
        resetToken.setUser(user);
        resetToken.setCreatedAt(now);
        resetToken.setExpiresAt(now.plusHours(1));

        // Enregistrer le jeton
        tokenRepository.save(resetToken);

        return token;
    }

    // Vérifier la validité du jeton
    @Transactional(readOnly = true)
    public User validatePasswordResetToken(String token) {

        if (token == null || token.length() != 36) {
            return null;
        }

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(hashToken(token))
                .orElse(null);

        if (resetToken == null || resetToken.isExpired()) {
            return null;
        }

        return resetToken.getUser();
    }

    // Supprimer un jeton
    @Transactional
    public void deleteToken(String token) {
        tokenRepository.deleteByTokenHash(hashToken(token));
    }

    // Supprimer les jetons expirés
    @Transactional
    public void deleteExpiredTokens() {
        tokenRepository.deleteByExpiresAtLessThanEqual(
                LocalDateTime.now());
    }

    // Calculer l'empreinte SHA-256 du jeton
    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Algorithme SHA-256 indisponible.", e);
        }
    }

    // Réinitialiser le mot de passe de l'utilisateur
    @Transactional
    public boolean resetPassword(String token, String newPassword) {

        // Vérifier la présence et la longueur du jeton
        if (token == null || token.length() != 36) {
            return false;
        }

        // Rechercher et verrouiller le jeton de réinitialisation
        PasswordResetToken resetToken = tokenRepository
                .findForUpdateByTokenHash(hashToken(token))
                .orElse(null);

        // Vérifier l'existence et la validité du jeton
        if (resetToken == null || resetToken.isExpired()) {
            return false;
        }

        // Vérifier le respect de la politique de mot de passe
        if (!StrongPasswordValidator.isStrongPassword(newPassword)) {
            throw new IllegalArgumentException(
                    "Le mot de passe ne respecte pas les critères de sécurité.");
        }

        // Récupérer l'utilisateur associé au jeton
        User user = resetToken.getUser();

        // Hacher le nouveau mot de passe
        user.setPassword(passwordEncoder.encode(newPassword));

        // Enregistrer les modifications
        userService.updateUser(user.getId(), user);

        // Supprimer définitivement le jeton utilisé
        tokenRepository.delete(resetToken);

        return true;
    }
}
