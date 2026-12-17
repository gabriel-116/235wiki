// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.interceptor;

import com.bit235.wiki.util.SessionKeys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Blocks every /admin request unless an admin is logged in.
 * If there is no admin in the session, the browser is redirected to the login page.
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
        return true; // logged in, continue to the admin controller
    }
}
