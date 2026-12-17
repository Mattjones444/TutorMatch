
package com.tutormatch.security;

import com.tutormatch.models.User;
import com.tutormatch.models.UserRole;
import com.tutormatch.repositories.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;

@SpringBootTest(
        properties = "spring.datasource.url=jdbc:postgresql://localhost:5432/tutormatch_test"
)
@AutoConfigureMockMvc
@Transactional
class AuthenticationTest {

    private static final String TUTOR_EMAIL = "auth-tutor@example.test";
    private static final String PARENT_EMAIL = "auth-parent@example.test";
    private static final String TEST_PASSWORD = "TestPassword123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @BeforeEach
    void setUp() {

        User tutor = new User(
                "James",
                "Wilson",
                TUTOR_EMAIL,
                passwordEncoder.encode(TEST_PASSWORD),
                UserRole.TUTOR
        );

        User parent = new User(
                "Sarah",
                "Thompson",
                PARENT_EMAIL,
                passwordEncoder.encode(TEST_PASSWORD),
                UserRole.PARENT
        );

        userRepository.saveAndFlush(tutor);
        userRepository.saveAndFlush(parent);
    }


    // Test 1 - Valid tutor credentials
    @Test
    void validTutorCanLogin() throws Exception {

        MockHttpSession session = login(TUTOR_EMAIL);

        mockMvc.perform(get("/tutor_dashboard")
                        .session(session))
                .andExpect(status().isOk());
    }


    // Test 2 - Incorrect password
    @Test
    void incorrectPasswordIsRejected() throws Exception {

        mockMvc.perform(post("/login")
                        .param("email", TUTOR_EMAIL)
                        .param("password", "IncorrectPassword")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }


    // Test 3 - Unknown email
    @Test
    void unknownEmailIsRejected() throws Exception {

        mockMvc.perform(post("/login")
                        .param("email", "unknown@example.test")
                        .param("password", TEST_PASSWORD)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }


    // Test 4 - Unauthenticated access
    @Test
    void unauthenticatedUserCannotAccessDashboard() throws Exception {

        mockMvc.perform(get("/tutor_dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }


    // Test 5 - Parent role restrictions
    @Test
    void parentCannotAccessTutorDashboard() throws Exception {

        MockHttpSession session = login(PARENT_EMAIL);

        mockMvc.perform(get("/tutor_dashboard")
                        .session(session))
                .andExpect(status().isForbidden());
    }


    // Test 6 - Missing CSRF token
    @Test
    void loginWithoutCsrfTokenIsRejected() throws Exception {

        mockMvc.perform(post("/login")
                        .param("email", TUTOR_EMAIL)
                        .param("password", TEST_PASSWORD))
                .andExpect(status().isForbidden());
    }


    // Test 7 - Logout
    @Test
    void authenticatedUserCanLogout() throws Exception {

        MockHttpSession session = login(TUTOR_EMAIL);

        mockMvc.perform(post("/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(unauthenticated());
    }


    // Reusable login method
    private MockHttpSession login(String email) throws Exception {

        MvcResult result = mockMvc.perform(post("/login")
                        .param("email", email)
                        .param("password", TEST_PASSWORD)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(authenticated().withUsername(email))
                .andReturn();

        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
