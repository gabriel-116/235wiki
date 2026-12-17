// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.util;

/**
 * Names of values stored in the HTTP session, kept in one place so that
 * the login controller and the admin access interceptor always use the same key.
 */
public final class SessionKeys {

    /** Set after a successful login; its presence means "an admin is logged in". */
    public static final String LOGGED_IN_ADMIN = "loggedInAdmin";

    private SessionKeys() {
    }
}
