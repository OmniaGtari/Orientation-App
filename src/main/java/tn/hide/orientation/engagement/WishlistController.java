package tn.hide.orientation.engagement;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.accounts.User;
import tn.hide.orientation.accounts.UserRepository;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserRepository users;

    public WishlistController(WishlistService wishlistService, UserRepository users) {
        this.wishlistService = wishlistService;
        this.users = users;
    }

    @GetMapping
    public String view(Principal principal, Model model) {
        Student student = requireCurrentStudent(principal);
        model.addAttribute("items", wishlistService.list(student.getId()));
        model.addAttribute("statuses", WishlistStatus.values());
        return "wishlist";
    }

    @PostMapping("/add/{opportunityId}")
    public String add(
            @PathVariable Long opportunityId,
            @RequestHeader(value = "Referer", required = false) String referer,
            HttpServletRequest request,
            Principal principal,
            RedirectAttributes ra
    ) {
        Student student = requireCurrentStudent(principal);
        try {
            wishlistService.add(student.getId(), opportunityId);
            ra.addFlashAttribute("successMessage", "Opportunité ajoutée à votre liste de souhaits.");
        } catch (OpportunityNotAvailableException | IllegalArgumentException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + resolveSafeLocalRedirect(referer, request);
    }

    @PostMapping("/rank/{itemId}")
    public String updateRank(
            @PathVariable Long itemId,
            @RequestParam("rank") int rank,
            Principal principal,
            RedirectAttributes ra
    ) {
        Student student = requireCurrentStudent(principal);
        try {
            wishlistService.setRank(student.getId(), itemId, rank);
            ra.addFlashAttribute("successMessage", "Ordre de la liste de souhaits mis à jour.");
        } catch (WishlistItemNotFoundException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/wishlist";
    }

    @PostMapping("/status/{itemId}")
    public String updateStatus(
            @PathVariable Long itemId,
            @RequestParam("status") WishlistStatus status,
            Principal principal,
            RedirectAttributes ra
    ) {
        Student student = requireCurrentStudent(principal);
        try {
            wishlistService.setStatus(student.getId(), itemId, status);
            ra.addFlashAttribute("successMessage", "Statut de candidature mis à jour.");
        } catch (WishlistItemNotFoundException | InvalidStatusTransitionException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/wishlist";
    }

    @PostMapping("/remove/{itemId}")
    public String remove(
            @PathVariable Long itemId,
            Principal principal,
            RedirectAttributes ra
    ) {
        Student student = requireCurrentStudent(principal);
        try {
            wishlistService.remove(student.getId(), itemId);
            ra.addFlashAttribute("successMessage", "Opportunité retirée de votre liste de souhaits.");
        } catch (WishlistItemNotFoundException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/wishlist";
    }

    private Student requireCurrentStudent(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentification requise.");
        }
        User user = users.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Compte étudiant introuvable."));
        if (!(user instanceof Student student)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé aux étudiants.");
        }
        return student;
    }

    private String resolveSafeLocalRedirect(String referer, HttpServletRequest request) {
        if (referer == null || referer.isBlank() || referer.contains("\r") || referer.contains("\n")) {
            return "/wishlist";
        }
        String trimmed = referer.trim();
        if (trimmed.startsWith("/") && !trimmed.startsWith("//") && !trimmed.contains("\\")) {
            return trimmed;
        }
        try {
            URI uri = URI.create(trimmed);
            if (!uri.isAbsolute()) {
                return "/wishlist";
            }
            boolean sameScheme = request.getScheme().equalsIgnoreCase(uri.getScheme());
            boolean sameHost = request.getServerName().equalsIgnoreCase(uri.getHost());
            int uriPort = uri.getPort() != -1 ? uri.getPort() : defaultPort(uri.getScheme());
            int reqPort = request.getServerPort();
            if (sameScheme && sameHost && uriPort == reqPort) {
                String path = uri.getRawPath();
                if (path != null && path.startsWith("/") && !path.startsWith("//") && !path.contains("\\")) {
                    return uri.getRawQuery() != null ? path + "?" + uri.getRawQuery() : path;
                }
            }
        } catch (IllegalArgumentException ignored) {
            return "/wishlist";
        }
        return "/wishlist";
    }

    private static int defaultPort(String scheme) {
        if ("https".equalsIgnoreCase(scheme)) {
            return 443;
        }
        if ("http".equalsIgnoreCase(scheme)) {
            return 80;
        }
        return -1;
    }
}