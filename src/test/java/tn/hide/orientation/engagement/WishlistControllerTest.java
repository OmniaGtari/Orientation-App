package tn.hide.orientation.engagement;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.accounts.UserRepository;
import tn.hide.orientation.catalog.Opportunity;
import tn.hide.orientation.catalog.OpportunityRepository;

@SpringBootTest
class WishlistControllerTest {

    private static final String STUDENT_EMAIL = "student@etu.tn";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private WishlistRepository wishlistRepository;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private OpportunityRepository opportunityRepository;

    private Student student;
    private Opportunity openOpportunity;

    @BeforeEach
    void setUp() {
        // springSecurity() makes @WithMockUser reach the security filter chain
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        student = mock(Student.class);
        when(student.getId()).thenReturn(1L);
        when(userRepository.findByEmail(STUDENT_EMAIL)).thenReturn(Optional.of(student));
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        openOpportunity = mock(Opportunity.class);
        when(openOpportunity.getId()).thenReturn(100L);
        when(openOpportunity.getTitle()).thenReturn("INSAT Génie Logiciel");
        when(openOpportunity.getLocation()).thenReturn("Tunis");
        when(openOpportunity.getDeadline()).thenReturn(LocalDate.now().plusMonths(1));
        when(openOpportunity.getLink()).thenReturn("https://insat.rnu.tn");
        when(openOpportunity.isOpen()).thenReturn(true);
    }

    @Test
    void anonymousUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/wishlist"))
                .andExpect(status().is3xxRedirection())
                .andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(
                        String.valueOf(result.getResponse().getRedirectedUrl()).endsWith("/login")));
    }

    @Test
    @WithMockUser(username = STUDENT_EMAIL, roles = "STUDENT")
    void studentCanAddAndListWishlist() throws Exception {
        WishlistItem item = new WishlistItem(student, openOpportunity, 1);
        ReflectionTestUtils.setField(item, "id", 10L);

        when(opportunityRepository.findById(100L)).thenReturn(Optional.of(openOpportunity));
        when(wishlistRepository.existsByStudentIdAndOpportunityId(1L, 100L)).thenReturn(false);
        when(wishlistRepository.countByStudentId(1L)).thenReturn(0L);
        when(wishlistRepository.findByStudentIdOrderByRankAsc(1L)).thenReturn(List.of(item));

        mockMvc.perform(post("/wishlist/add/100")
                        .header("Referer", "/opportunities")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/opportunities"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(wishlistRepository).save(any(WishlistItem.class));

        mockMvc.perform(get("/wishlist"))
                .andExpect(status().isOk())
                .andExpect(view().name("wishlist"))
                .andExpect(model().attribute("items", hasSize(1)))
                .andExpect(model().attribute("statuses", WishlistStatus.values()));
    }

    @Test
    @WithMockUser(username = STUDENT_EMAIL, roles = "STUDENT")
    void addRejectsExternalRefererAndRedirectsToWishlist() throws Exception {
        when(opportunityRepository.findById(100L)).thenReturn(Optional.of(openOpportunity));
        when(wishlistRepository.existsByStudentIdAndOpportunityId(1L, 100L)).thenReturn(true);
        when(wishlistRepository.findByStudentIdOrderByRankAsc(1L)).thenReturn(List.of());

        mockMvc.perform(post("/wishlist/add/100")
                        .header("Referer", "https://evil.example/phish")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wishlist"));
    }

    @Test
    @WithMockUser(username = STUDENT_EMAIL, roles = "STUDENT")
    void postWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/wishlist/add/100"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = STUDENT_EMAIL, roles = "STUDENT")
    void studentCannotModifyAnotherStudentsItem() throws Exception {
        when(wishlistRepository.findByIdAndStudentId(999L, 1L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/wishlist/rank/999")
                        .param("rank", "1")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wishlist"))
                .andExpect(flash().attributeExists("errorMessage"));

        mockMvc.perform(post("/wishlist/status/999")
                        .param("status", "PREPARING")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wishlist"))
                .andExpect(flash().attributeExists("errorMessage"));

        mockMvc.perform(post("/wishlist/remove/999")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wishlist"))
                .andExpect(flash().attributeExists("errorMessage"));

        verify(wishlistRepository, never()).save(any());
        verify(wishlistRepository, never()).saveAll(any());
        verify(wishlistRepository, never()).delete(any());
    }
}