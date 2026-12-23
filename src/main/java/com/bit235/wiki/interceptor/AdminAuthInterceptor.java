// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.interceptor;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.util.SessionKeys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Blocks every /admin request unless an administrator (developer) account is logged in.
 *   - Not logged in at all  -> redirect to the login page.
 *   - Logged in as a reader -> redirect to the "access denied" page, because reader
 *                              accounts may only read articles and categories.
 *   - Logged in as an admin -> continue to the admin controller.
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // false = do not create a new session just to check; only look at an existing one
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.LOGGED_IN_ADMIN) == null) {
            response.sendRedirect(request.getContextPath() + "/login?required=true");
            return false; // stop the request: the admin controller method will not run
        }

        // Logged in, but a reader account is not allowed to change content
        Object role = session.getAttribute(SessionKeys.LOGGED_IN_ROLE);
        if (!Admin.ROLE_ADMIN.equals(role)) {
            response.sendRedirect(request.getContextPath() + "/access-denied");
            return false;
        }

        return true; // logged in as an administrator, continue to the admin controller
    }
}
