// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import com.bit235.wiki.interceptor.AdminAuthInterceptor;
import com.bit235.wiki.model.Admin;
import com.bit235.wiki.util.SessionKeys;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the role check in AdminAuthInterceptor:
 *   - guests are sent to the login page,
 *   - readers are sent to the access denied page,
 *   - administrators are allowed into the Admin Console.
 */
class AdminAuthInterceptorTest {

    private final AdminAuthInterceptor interceptor = new AdminAuthInterceptor();

    @Test
    void guestIsRedirectedToLoginPage() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertFalse(allowed);
        assertEquals("/login?required=true", response.getRedirectedUrl());
    }

    @Test
    void readerIsRedirectedToAccessDeniedPage() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionKeys.LOGGED_IN_ADMIN, "demo");
        session.setAttribute(SessionKeys.LOGGED_IN_ROLE, Admin.ROLE_READER);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertFalse(allowed, "a reader must not be allowed to change content");
        assertEquals("/access-denied", response.getRedirectedUrl());
    }

    @Test
    void administratorIsAllowed() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionKeys.LOGGED_IN_ADMIN, "1");
        session.setAttribute(SessionKeys.LOGGED_IN_ROLE, Admin.ROLE_ADMIN);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertTrue(allowed, "an administrator should reach the Admin Console");
    }
}
