package be.iccbxl.pid.reservations_springboot.controller;

import be.iccbxl.pid.reservations_springboot.dto.UserRegistrationDto;
import be.iccbxl.pid.reservations_springboot.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
public class RegistrationController {

    private final UserService userService;

    // Afficher le formulaire d'inscription
    @GetMapping("/register")
    public String showRegistrationForm(
            Authentication authentication,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Empêcher un utilisateur déjà connecté de se réinscrire,
        // sauf s'il est administrateur
        if (authentication != null && !request.isUserInRole("ADMIN")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Vous êtes déjà inscrit !");
            return "redirect:/";
        }

        // Afficher le formulaire d'inscription
        model.addAttribute("user", new UserRegistrationDto());
        return "authentication/register";
    }

    // Traiter le formulaire d'inscription
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("user") UserRegistrationDto dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Vérifications complémentaires du mot de passe
        if (!bindingResult.hasErrors()) {

            String password = dto.getPassword();

            if (password.codePointCount(0, password.length()) < 6) {
                bindingResult.rejectValue(
                        "password",
                        "password.length",
                        "Le mot de passe doit contenir au moins 6 caractères."
                );
            }

            if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
                bindingResult.rejectValue(
                        "password",
                        "password.maxBytes",
                        "Le mot de passe ne doit pas dépasser 72 octets."
                );
            }

            if (!password.equals(dto.getConfirmPassword())) {
                bindingResult.rejectValue(
                        "confirmPassword",
                        "password.mismatch",
                        "Les mots de passe ne correspondent pas."
                );
            }
        }

        // Vérifier les erreurs de validation
        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Échec de l'inscription !");
            return "authentication/register";
        }

        // Vérifier la disponibilité du login et de l'adresse e-mail
        if (!userService.isLoginAndEmailAvailable(
                dto.getLogin(), dto.getEmail())) {

            model.addAttribute("errorMessage",
                    "Le login ou l'adresse e-mail est déjà utilisé.");

            return "authentication/register";
        }

        // Enregistrer le nouvel utilisateur
        try {
            userService.registerFromDto(dto);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("errorMessage",
                    "Impossible de finaliser l'inscription.");

            return "authentication/register";
        }

        // Notification de succès
        redirectAttributes.addFlashAttribute("successMessage",
                "Inscription réussie. Vous pouvez maintenant vous connecter.");

        return "redirect:/login";
    }

}
