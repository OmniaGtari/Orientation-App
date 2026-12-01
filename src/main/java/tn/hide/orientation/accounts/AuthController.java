package tn.hide.orientation.accounts;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/register") public String registerForm() { return "register"; }

    @PostMapping("/register")
    public String register(@RequestParam String email, @RequestParam String password,
                           @RequestParam(defaultValue = "false") boolean consent, Model model) {
        if (!consent) { model.addAttribute("error", "Le consentement est obligatoire."); return "register"; }
        try { auth.register(email, password); } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage()); return "register";
        }
        return "redirect:/login";
    }
}
