package be.iccbxl.pid.reservations_springboot.controller;

import be.iccbxl.pid.reservations_springboot.model.User;
import be.iccbxl.pid.reservations_springboot.service.EmailService;
import be.iccbxl.pid.reservations_springboot.service.PasswordResetTokenService;
import be.iccbxl.pid.reservations_springboot.service.UserService;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@Slf4j
public class LoginController {

    private final UserService userService;
    private final PasswordResetTokenService tokenService;
    private final EmailService emailService;

    @GetMapping("/login")
    public String login(
            @RequestParam(required=false) final Boolean loginRequired,
            @RequestParam(required=false) final Boolean loginError,
            @RequestParam(required=false) final Boolean logoutSuccess,
            final Model model) {

        if (loginRequired == Boolean.TRUE) {
            model.addAttribute("errorMessage",
                    "Vous devez vous connecter pour accéder à cette page.");
        }

        if (loginError == Boolean.TRUE) {
            model.addAttribute("errorMessage",
                    "Identifiant ou mot de passe incorrect.");
        }

        if (logoutSuccess == Boolean.TRUE) {
            model.addAttribute("successMessage",
                    "Vous avez été déconnecté avec succès.");
        }

        return "authentication/login";
    }

    // Afficher le formulaire de récupération : La page "mot de passe oublié"
    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "authentication/forgot-password";
    }

    // Traiter la demande de récupération
    @PostMapping("/forgot-password")
    public String handleForgotPassword(
            @RequestParam("email")
            @NotBlank
            @Email
            @Size(max = 255)
            String email,
            RedirectAttributes redirAttrs) {

        try {
            User user = userService.findByEmail(email);

            if (user != null) {
                String token = tokenService.createTokenForUser(user);

                emailService.sendPasswordResetMail(
                        user.getEmail(), token);
            }

        } catch (MailException | DataAccessException e) {
            log.error("Échec du traitement de la demande de réinitialisation : {}",
                    e.getClass().getSimpleName());
        }

        // Ne pas révéler l'existence du compte
        redirAttrs.addFlashAttribute("successMessage",
                "Si un compte est associé à cette adresse e-mail, "
                        + "vous recevrez un lien de réinitialisation.");

        return "redirect:/forgot-password";
    }

    // Afficher le formulaire de réinitialisation
    @GetMapping("/reset-password")
    public String resetPasswordForm(
            @RequestParam(required = false) String token,
            Model model) {

        User user = tokenService.validatePasswordResetToken(token);

        if (user == null) {
            model.addAttribute("errorMessage",
                    "Lien de réinitialisation invalide ou expiré.");
        } else {
            model.addAttribute("token", token);
        }

        return "authentication/reset-password";
    }

    // Traiter le nouveau mot de passe
    @PostMapping("/reset-password")
    public String handleResetPassword(
            @RequestParam(required = false) String token,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String confirmPassword,
            Model model,
            RedirectAttributes redirAttrs) {

        User user = tokenService.validatePasswordResetToken(token);

        if (user == null) {
            model.addAttribute("errorMessage",
                    "Lien de réinitialisation invalide ou expiré.");

            return "authentication/reset-password";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("token", token);
            model.addAttribute("errorMessage",
                    "Les mots de passe ne correspondent pas.");

            return "authentication/reset-password";
        }

        try {
            if (!tokenService.resetPassword(token, password)) {
                model.addAttribute("errorMessage",
                        "Lien de réinitialisation invalide ou expiré.");

                return "authentication/reset-password";
            }

        } catch (IllegalArgumentException e) {
            model.addAttribute("token", token);
            model.addAttribute("errorMessage", e.getMessage());

            return "authentication/reset-password";
        }

        redirAttrs.addFlashAttribute("successMessage",
                "Votre mot de passe a été réinitialisé avec succès.");

        return "redirect:/login";
    }


}
