package com.estateconnect.app.service;

import com.estateconnect.app.model.User;

/**
 * One-time codes that finish a Google sign-in.
 *
 * <p>After Google signs the user in, the backend redirects to the Angular app
 * with a short-lived code instead of the JWT itself, so the token never
 * appears in a URL or the browser history. Angular then exchanges the code for
 * the JWT through {@code POST /api/oauth/exchange}.</p>
 */
public interface OAuthLoginCodeService {

    /**
     * Creates a code for a signed-in user.
     *
     * @param user the saved user
     * @return the raw code to put in the redirect URL
     */
    String createLoginCode(User user);

    /**
     * Checks a code and marks it used, so it works only once.
     *
     * @param rawCode the code from the redirect URL
     * @return the user the code belongs to
     * @throws com.estateconnect.app.exceptions.InvalidOAuthLoginCodeException
     *         if the code is missing, unknown, used or expired
     */
    User consumeLoginCode(String rawCode);
}