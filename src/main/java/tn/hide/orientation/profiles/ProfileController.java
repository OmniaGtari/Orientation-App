package tn.hide.orientation.profiles;

import tn.hide.orientation.catalog.Level;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProfileController {
    private static final Map<String, String> FIELD_LABELS = Map.of(
        "firstName", "Prénom", "lastName", "Nom", "dateOfBirth", "Date de naissance",
        "targetLevel", "Niveau visé", "bacSection", "Section du bac", "bacAverage", "Moyenne du bac");
    private static final Map<String, String> LEVEL_LABELS = Map.of(
        "BACHELOR", "Licence", "MASTER", "Master", "PHD", "Doctorat", "TRAINING", "Formation");

    private final ProfileService profiles;
    public ProfileController(ProfileService profiles) { this.profiles = profiles; }

    /** Adds the data every render of the page needs. */
    private void fill(Model model, Long id) {
        List<String> labels = profiles.missingFields(id).stream()
            .map(c -> FIELD_LABELS.getOrDefault(c, c)).toList();
        model.addAttribute("missing", labels);
        model.addAttribute("levels", Level.values());
        model.addAttribute("levelLabels", LEVEL_LABELS);
    }

    @GetMapping("/profile")
    public String show(Principal principal, Model model) {
        Long id = profiles.studentIdByEmail(principal.getName());
        model.addAttribute("form", profiles.getForm(id));
        fill(model, id);
        return "profile";
    }

    @PostMapping("/profile")
    public String save(Principal principal, @Valid @ModelAttribute("form") ProfileForm form,
                       BindingResult errors, Model model) {
        Long id = profiles.studentIdByEmail(principal.getName());
        if (errors.hasErrors()) {
            fill(model, id);
            return "profile";
        }
        profiles.updateProfile(id, form);
        return "redirect:/profile?saved";
    }
}