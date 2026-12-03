package tn.hide.orientation.profiles;

import tn.hide.orientation.catalog.Level;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProfileController {
    private final ProfileService profiles;
    public ProfileController(ProfileService profiles) { this.profiles = profiles; }

    @GetMapping("/profile")
    public String show(Principal principal, Model model) {
        Long id = profiles.studentIdByEmail(principal.getName());
        model.addAttribute("form", profiles.getForm(id));
        model.addAttribute("levels", Level.values());
        model.addAttribute("missing", profiles.missingFields(id));
        return "profile";
    }

    @PostMapping("/profile")
    public String save(Principal principal, @Valid @ModelAttribute("form") ProfileForm form,
                       BindingResult errors, Model model) {
        Long id = profiles.studentIdByEmail(principal.getName());
        model.addAttribute("levels", Level.values());
        if (errors.hasErrors()) {
            model.addAttribute("missing", profiles.missingFields(id));
            return "profile";
        }
        profiles.updateProfile(id, form);
        return "redirect:/profile?saved";
    }
}