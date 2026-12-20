package be.iccbxl.pid.reservations_springboot.service;

import be.iccbxl.pid.reservations_springboot.model.PasswordResetToken;
import be.iccbxl.pid.reservations_springboot.model.User;
import be.iccbxl.pid.reservations_springboot.repository.PasswordResetTokenRepository;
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
// Détermine comment gérer la suppression des jetons.
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // Créer un jeton de réinitialisation
    @Transactional
    public String createTokenForUser(User user) {

        // Supprimer le jeton précédent, s'il existe
        tokenRepository.findByUser(user).ifPresent(existingToken -> {
            tokenRepository.delete(existingToken);
            tokenRepository.flush();
        });

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setTokenHash(hashToken(token));
        resetToken.setUser(user);
        resetToken.setCreatedAt(LocalDateTime.now());
        resetToken.setExpiresAt(LocalDateTime.now().plusHours(1));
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

    @Transactional
    public boolean resetPassword(String token, String newPassword) {

        if (token == null || token.length() != 36) {
            return false;
        }

        PasswordResetToken resetToken = tokenRepository
                .findForUpdateByTokenHash(hashToken(token))
                .orElse(null);

        if (resetToken == null || resetToken.isExpired()) {
            return false;
        }

        // Validation du nouveau mot de passe
        if (newPassword == null
                || newPassword.isBlank()
                || newPassword.codePointCount(0, newPassword.length()) < 15) {

            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 15 caractères.");
        }

        if (newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Le mot de passe ne peut pas dépasser 72 octets.");
        }

        // Mettre à jour le mot de passe
        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userService.updateUser(user.getId(), user);

        // Supprimer définitivement le jeton utilisé
        tokenRepository.delete(resetToken);

        return true;
    }
}
