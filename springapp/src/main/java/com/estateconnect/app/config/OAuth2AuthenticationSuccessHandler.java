package com.estateconnect.app.config;
 
import java.io.IOException;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
 
import com.estateconnect.app.model.User;
import com.estateconnect.app.repository.UserRepo;
import com.estateconnect.app.service.OAuthLoginCodeService;
 
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
 
@Component
public class OAuth2AuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {
 
    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    OAuth2AuthenticationSuccessHandler.class);
 
    private final UserRepo userRepo;
 
    private final OAuthLoginCodeService
            loginCodeService;
 
    private final String frontendOAuthCallbackUrl;
 
    public OAuth2AuthenticationSuccessHandler(
            UserRepo userRepo,
            OAuthLoginCodeService loginCodeService,
            @Value("${app.frontend.oauth-callback-url}")
            String frontendOAuthCallbackUrl) {
 
        this.userRepo = userRepo;
 
        this.loginCodeService =
                loginCodeService;
 
        this.frontendOAuthCallbackUrl =
                frontendOAuthCallbackUrl;
    }
 
    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {
 
        if (!(authentication.getPrincipal()
                instanceof OidcUser)) {
 
            throw new IllegalStateException(
                    "Expected an OpenID Connect user");
        }
 
        OidcUser oidcUser =
                (OidcUser)
                        authentication.getPrincipal();
 
        User user = userRepo
                .findByIdentityProviderSubject(
                        oidcUser.getSubject())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Google user was not synchronized"));
 
        String loginCode =
                loginCodeService
                        .createLoginCode(user);
 
        String redirectUrl =
                UriComponentsBuilder
                        .fromUriString(
                                frontendOAuthCallbackUrl)
                        .queryParam(
                                "code",
                                loginCode)
                        .build()
                        .encode()
                        .toUriString();
 
        LOGGER.info(
                "Google authentication completed "
                        + "successfully userId={}",
                user.getUserId());
 
        /*
         * The HTTP session is required only while completing
         * the Google OAuth authorization flow.
         *
         * After this point, Property Nexus uses its own JWT.
         */
        HttpSession session =
                request.getSession(false);
 
        if (session != null) {
            session.invalidate();
        }
 
        response.sendRedirect(redirectUrl);
    }
}