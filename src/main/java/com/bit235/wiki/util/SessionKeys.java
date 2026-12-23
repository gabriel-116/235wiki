// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.util;

/**
 * Names of values stored in the HTTP session, kept in one place so that
 * the login controller, the admin access interceptor and the
 * templates always use the same keys.
 */
public final class SessionKeys {

    /** Set after a successful login; holds the username of the logged-in user. */
    public static final String LOGGED_IN_ADMIN = "loggedInAdmin";

    /** Set after a successful login; holds the role (ADMIN or READER) of the logged-in user. */
    public static final String LOGGED_IN_ROLE = "loggedInRole";

    private SessionKeys() {
    }
}
