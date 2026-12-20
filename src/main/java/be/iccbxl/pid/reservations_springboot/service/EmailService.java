package be.iccbxl.pid.reservations_springboot.service;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.application.frontend-url}")
    private String frontendUrl;

    @Value("${spring.application.mail-from}")
    private String mailFrom;

    public void sendPasswordResetMail(String to, String token) {

        String url = frontendUrl + "/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(mailFrom);
        message.setTo(to);
        message.setSubject("Réinitialisation du mot de passe");

        message.setText(
                "Vous avez demandé la réinitialisation de votre mot de passe.\n\n"
                        + "Cliquez sur le lien suivant pour réinitialiser votre mot de passe :\n"
                        + url
                        + "\n\nCe lien expire dans 1 heure."
                        + "\nSi vous n'êtes pas à l'origine de cette demande, ignorez cet e-mail."
        );

        mailSender.send(message);
    }

}
