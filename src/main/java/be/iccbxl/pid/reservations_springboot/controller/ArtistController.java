package be.iccbxl.pid.reservations_springboot.controller;

import be.iccbxl.pid.reservations_springboot.model.Artist;
import be.iccbxl.pid.reservations_springboot.service.ArtistService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ArtistController {

    //Déclaration d'une instance du service ArtistService
    // pour gérer les opérations liées aux artistes
    private final ArtistService artistService;

    //Injection de dépendance du service ArtistService via le constructeur
    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    // Afficher la liste des artistes
    //--------------------------------------------------------------------------------
    @GetMapping("/artists")
    public String index(Model model) {

        // Récupérer tous les artistes depuis le service
        List<Artist> artists = artistService.getAllArtists();

        // Ajouter la liste des artistes au modèle pour l'affichage dans la vue
        model.addAttribute("artists", artists);
        model.addAttribute("title", "Liste des artistes");

        // Retourner le nom de la vue à afficher
        return "artist/index";
    }

    // Afficher les détails d'un artiste
    //----------------------------------------------------------------------------------
    @GetMapping("/artists/{id}")
    public String show(@PathVariable("id") Long id,
                       Model model) {

        //Récupérer l'artiste par son ID
        Artist artist = artistService.getArtist(id);

        // Ajouter l'artiste au modèle pour l'affichage dans la vue
        model.addAttribute("artist", artist);
        model.addAttribute("title", "Fiche d'un artiste");

        // Retourner le nom de la vue à afficher
        return "artist/show";
    }

    // Afficher le formulaire de modification d'un artiste
    //----------------------------------------------------------------------------------
    @PreAuthorize("isAuthenticated()") // Vérifie que l'utilisateur est authentifié avant d'accéder à cette méthode
    @GetMapping("/artists/{id}/edit")
    public String edit(Model model,
                       @PathVariable("id") Long id,
                       HttpServletRequest request) {

        Artist artist = artistService.getArtist(id);

        model.addAttribute("artist", artist);

        //Générer le lien retour pour l'annulation
        String referrer = request.getHeader("Referer");

        if (referrer != null && !referrer.isBlank()) {
            model.addAttribute("back", referrer);
        } else {
            model.addAttribute("back", "/artists/" + artist.getId());
        }
        return "artist/edit";
    }

    // Mettre à jour un artiste existant
    //----------------------------------------------------------------------------------
    @PutMapping("/artists/{id}/edit")
    public String update(@Valid @ModelAttribute Artist artist,
                         BindingResult bindingResult,
                         @PathVariable long id,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        // Vérifier les erreurs de validation
        if (bindingResult.hasErrors()) {

            // Ajouter un message d'erreur au modèle pour l'affichage dans la vue
            model.addAttribute("errorMessage",
                               "Échec de la modification de l'artiste !");

            return "artist/edit";
        }

        // Vérifier l'existence de l'artiste
        Artist existing = artistService.getArtist(id);

        if (existing == null) {
            return "artist/index";
        }

        // Enregistrer les modifications
        artistService.updateArtist(id, artist);

        // Ajouter un message de succès pour l'utilisateur
        redirectAttributes.addFlashAttribute("successMessage",
                                             "Artiste modifié avec succès.");

        // Rediriger vers la page de l'artiste après la mise à jour
        return "redirect:/artists/" + artist.getId();
    }

    // Afficher le formulaire de création d'un nouvel artiste
    //----------------------------------------------------------------------------------
    @GetMapping("/artists/create")
    public String create(
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Vérifier que l'utilisateur possède le rôle administrateur
        if (!request.isUserInRole("ADMIN")) {

            redirectAttributes.addFlashAttribute("errorMessage",
                "Vous ne disposez pas des autorisations nécessaires "
                + "pour créer un artiste.");

            return "redirect:/artists";
        }

        // Créer un artiste vide si le modèle n'en contient pas déjà un
        if (!model.containsAttribute("artist")) {
            model.addAttribute("artist", new Artist());
        }

        // Retourner le nom de la vue à afficher pour la création d'un artiste
        return "artist/create";
    }

    // Enregistrer un nouvel artiste
    //----------------------------------------------------------------------------------
    @PostMapping("/artists/create")
    public String store(@Valid @ModelAttribute Artist artist,
                        BindingResult bindingResult,
                        Model model,
                        RedirectAttributes redirectAttributes) {

        // Vérifier les erreurs de validation
        if (bindingResult.hasErrors()) {

            // Ajouter un message d'erreur au modèle pour l'affichage dans la vue
            model.addAttribute("errorMessage",
                               "Échec de la création de l'artiste !");

            return "artist/create";
        }

        // Enregistrer le nouvel artiste via le service
        artistService.addArtist(artist);

        // Ajouter un message de succès pour l'utilisateur
        redirectAttributes.addFlashAttribute("successMessage",
                                             "Artiste créé avec succès.");

        // Rediriger vers la page de l'artiste après la création
        return "redirect:/artists/" + artist.getId();
    }

    // Supprimer un artiste
    //----------------------------------------------------------------------------------
    @DeleteMapping("/artists/{id}")
    public String delete(@PathVariable("id") Long id,
                         RedirectAttributes redirectAttributes) {

        // Vérifier l'existence de l'artiste avant de le supprimer
        Artist existing = artistService.getArtist(id);

        if (existing != null) {
            artistService.deleteArtist(id);

            // Ajouter un message de succès pour l'utilisateur
            redirectAttributes.addFlashAttribute("successMessage",
                                             "Artiste supprimé avec succès.");
        }else {
            // Ajouter un message d'erreur au modèle pour l'affichage dans la vue
            redirectAttributes.addFlashAttribute("errorMessage",
                                                 "Impossible de supprimer l'artiste : artiste introuvable.");
        }

        // Rediriger vers la page de l'index des artistes après la suppression
        return "redirect:/artists";
    }
}