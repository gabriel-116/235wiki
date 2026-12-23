// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import com.bit235.wiki.controller.AuthController;
import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.inmemory.InMemoryAdminRepository;
import com.bit235.wiki.service.AdminService;
import com.bit235.wiki.util.SessionKeys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the registration and reader-login workflow in AuthController.
 * The controller is created directly with an in-memory repository, so no web server is needed.
 */
class RegistrationTest {

    private AdminService adminService;
    private AuthController authController;
    private MockHttpSession session;
    private ExtendedModelMap model;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(new InMemoryAdminRepository());
        authController = new AuthController(adminService);
        session = new MockHttpSession();
        model = new ExtendedModelMap();
    }

    @Test
    void validRegistrationCreatesHashedReaderAccountAndRedirectsToLogin() {
        String view = authController.register("newreader", "pass1234", "pass1234", session, model);

        assertEquals("redirect:/login?registered=true", view);
        assertTrue(adminService.authenticate("newreader", "pass1234").isPresent());

        Admin created = adminService.getAllAdmins().get(0);
        assertNotEquals("pass1234", created.getPasswordHash(),
                "the plain password must never be stored");
        assertEquals(Admin.ROLE_READER, created.getRole(), "self-registration must create a reader, not an admin");
        assertFalse(created.isAdmin());
    }

    @Test
    void registeredReaderLogsInToHomePageWithWelcomeMessage() {
        adminService.registerReader("reader1", "pass1234");
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String view = authController.login("reader1", "pass1234", session, model, redirectAttributes);

        assertEquals("redirect:/home", view);
        assertEquals("reader1", session.getAttribute(SessionKeys.LOGGED_IN_ADMIN));
        assertEquals(Admin.ROLE_READER, session.getAttribute(SessionKeys.LOGGED_IN_ROLE));
        assertNotNull(redirectAttributes.getFlashAttributes().get("welcome"));
    }

    @Test
    void administratorLoginGoesToAdminConsole() {
        adminService.createAdmin("1", "1");
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String view = authController.login("1", "1", session, model, redirectAttributes);

        assertEquals("redirect:/admin", view);
        assertEquals(Admin.ROLE_ADMIN, session.getAttribute(SessionKeys.LOGGED_IN_ROLE));
    }

    @Test
    void mismatchedPasswordsShowError() {
        String view = authController.register("newreader", "pass1234", "different", session, model);

        assertEquals("register", view);
        assertNotNull(model.get("error"));
        assertTrue(adminService.authenticate("newreader", "pass1234").isEmpty());
    }

    @Test
    void duplicateUsernameShowsError() {
        adminService.createAdmin("existing", "secret");

        String view = authController.register("existing", "another1", "another1", session, model);

        assertEquals("register", view);
        assertEquals("That username is already taken. Please choose another one.", model.get("error"));
        assertTrue(adminService.authenticate("existing", "another1").isEmpty());
    }

    @Test
    void shortPasswordIsRejected() {
        String view = authController.register("newreader", "123", "123", session, model);

        assertEquals("register", view);
        assertEquals("Password must be at least 4 characters long.", model.get("error"));
    }

    @Test
    void blankOrTooShortUsernameIsRejected() {
        String view = authController.register("  ", "pass1234", "pass1234", session, model);

        assertEquals("register", view);
        assertNotNull(model.get("error"));
    }
}
