package be.iccbxl.pid.reservations_springboot.controller;

import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    // Afficher le tableau de bord de l'administrateur
    @GetMapping("/admin")
    public String index(Model model) {

        // Identifier le module actif dans le menu de navigation
        model.addAttribute("module", "admin");

        // Retourner la vue du tableau de bord
        return "admin/index";
    }
}
