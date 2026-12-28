package be.iccbxl.pid.reservations_springboot.controller;

import be.iccbxl.pid.reservations_springboot.dto.UserProfileDto;
import be.iccbxl.pid.reservations_springboot.model.Language;
import be.iccbxl.pid.reservations_springboot.model.User;
import be.iccbxl.pid.reservations_springboot.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.Arrays;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    // Afficher le profil ou son formulaire de modification
    @GetMapping("/profile")
    public String showProfile(Authentication authentication, Model model) {

        // Récupérer l'utilisateur authentifié
        User user = getAuthenticatedUser(authentication);

        // = Convertir User → UserProfileDto
        UserProfileDto dto = new UserProfileDto();

        dto.setFirstname(user.getFirstname());
        dto.setLastname(user.getLastname());
        dto.setEmail(user.getEmail());
        dto.setLangue(user.getLangue());

        // Ajouter l'userProfileDto (dto) au modèle sous le nom "user" pour le rendre accessible à la vue
        model.addAttribute("user", dto);

        // Ajouter au modèle le login, le rôle et le libellé de la langue de l'utilisateur
        addProfileAttributes(user, model);

        return "authentication/profile";

    }

    // Récupérer l'utilisateur authentifié
    private User getAuthenticatedUser(Authentication authentication) {

        return userService.getUserByLogin(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }


    // Ajouter les informations complémentaires (Login, Rôle et libellé Langue) au modèle
    private void addProfileAttributes(User user, Model model) {

        model.addAttribute("profileLogin", user.getLogin());
        model.addAttribute("profileRole", user.getRole().getLabel());

        // Conversion du code linguistique en libellé de la langue
        String userLanguage = Arrays.stream(Language.values())
                .filter(lang ->
                        lang.name().equalsIgnoreCase(user.getLangue()))
                .findFirst()
                .map(Language::getDescription)
                .orElse("Inconnue");

        model.addAttribute("userLanguage", userLanguage);
    }

    // Enregistrer les modifications du profil
    @PostMapping(value = "/profile", params = "edit")
    public String updateProfile(
            @Valid @ModelAttribute("user") UserProfileDto dto,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributesAttrs) {

        // Récupérer l'utilisateur authentifié
        String login = authentication.getName();

        // Vérifier les erreurs de validation
        if (bindingResult.hasErrors()) {

            User user = getAuthenticatedUser(authentication);
            addProfileAttributes(user, model);

            model.addAttribute("errorMessage",
                    "Échec de la validation ! Veuillez corriger les erreurs du formulaire.");

            return "authentication/profile";
        }

        // Enregistrer les modifications
        try {
            userService.updateUserFromDto(login, dto);

        } catch (IllegalArgumentException e) {

            User user = getAuthenticatedUser(authentication);
            addProfileAttributes(user, model);

            model.addAttribute("errorMessage", e.getMessage());
            
            return "authentication/profile";
        }

        // Rediriger vers la page du profil après modification
        redirectAttributesAttrs.addFlashAttribute("successMessage",
                "Profil mis à jour avec succès.");

        return "redirect:/profile";
    }

    // Supprimer le compte de l'utilisateur authentifié
    @DeleteMapping("/profile/delete")
    public String deleteAccount(
            Authentication authentication,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) throws ServletException {

        // Récupérer le login de l'utilisateur authentifié
        String login = authentication.getName();

        // Empêcher un administrateur de supprimer son propre compte
        if (request.isUserInRole("ADMIN")) {

            redirectAttributes.addFlashAttribute("errorMessage",
                    "Un administrateur ne peut pas supprimer son propre compte.");

            return "redirect:/profile";
        }

        // Supprimer le compte de l'utilisateur authentifié
        userService.deleteByLogin(login);

        // Déconnecter l'utilisateur et invalider sa session
        request.logout();

        // Rediriger vers la page d'accueil après suppression
        redirectAttributes.addFlashAttribute("successMessage",
                "Votre compte a été supprimé avec succès.");

        return "redirect:/";
    }

}
