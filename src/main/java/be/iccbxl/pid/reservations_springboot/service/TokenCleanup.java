package be.iccbxl.pid.reservations_springboot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
// Détermine quand supprimer les jetons
public class TokenCleanup {

    private final PasswordResetTokenService tokenService;

    // Supprimer les jetons expirés au début de chaque heure
    @Scheduled(cron = "0 0 * * * *")
    public void removeExpiredTokens() {

        tokenService.deleteExpiredTokens();
    }
}