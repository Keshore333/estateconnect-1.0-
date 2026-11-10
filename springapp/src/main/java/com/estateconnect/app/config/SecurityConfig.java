package com.estateconnect.app.config;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.web.OAuth2LoginAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.estateconnect.app.service.CustomOidcUserService;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    private final JwtAuthenticationEntryPoint
            authenticationEntryPoint;

    private final CustomOidcUserService
            customOidcUserService;

    private final OAuthCallbackDecodingFilter
            oAuthCallbackDecodingFilter;

    private final OAuth2AuthenticationSuccessHandler
            oAuth2AuthenticationSuccessHandler;

    private final OAuth2AuthenticationFailureHandler
            oAuth2AuthenticationFailureHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter,
            JwtAuthenticationEntryPoint authenticationEntryPoint,
            CustomOidcUserService customOidcUserService,
            OAuthCallbackDecodingFilter
                    oAuthCallbackDecodingFilter,
            OAuth2AuthenticationSuccessHandler
                    oAuth2AuthenticationSuccessHandler,
            OAuth2AuthenticationFailureHandler
                    oAuth2AuthenticationFailureHandler) {

        this.jwtFilter = jwtFilter;

        this.authenticationEntryPoint =
                authenticationEntryPoint;

        this.customOidcUserService =
                customOidcUserService;

        this.oAuthCallbackDecodingFilter =
                oAuthCallbackDecodingFilter;

        this.oAuth2AuthenticationSuccessHandler =
                oAuth2AuthenticationSuccessHandler;

        this.oAuth2AuthenticationFailureHandler =
                oAuth2AuthenticationFailureHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .cors(withDefaults())

                .csrf(csrf ->
                        csrf.disable())

                /*
                 * Google OAuth login requires temporary session state
                 * between the initial authorization request and the
                 * callback from Google.
                 *
                 * Normal API requests continue using the application's
                 * JWT in the Authorization header.
                 */
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED))

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                authenticationEntryPoint))

                .authorizeHttpRequests(auth -> auth

                        /*
                         * Public authentication endpoints.
                         */
                        .requestMatchers(
                                "/api/register",
                                "/api/login",
                                "/api/oauth/exchange",
                                "/api/forgot-password",
                                "/api/reset-password",
                                "/oauth2/**",
                                "/login/oauth2/**",
                                "/error")
                        .permitAll()

                        /*
                         * Administrator endpoints: user management and the
                         * dashboard statistics.
                         */
                        .requestMatchers("/api/admin/**")
                        .hasAuthority("ROLE_ADMIN")

                        /*
                         * Excel exports of properties, inquiries and feedback.
                         */
                        .requestMatchers(HttpMethod.GET, "/api/export/**")
                        .hasAuthority("ROLE_ADMIN")

                        /*
                         * Property endpoints.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/properties")
                        .hasAuthority("ROLE_ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/properties/*")
                        .hasAuthority("ROLE_ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/properties/*")
                        .hasAuthority("ROLE_ADMIN")

                         /*
                         * Paginated property list (used by both the user
                         * and admin pages). Must come BEFORE the
                         * admin-only "/api/properties/*" rule, because
                         * Spring Security uses the first rule that matches.
                         */
                         .requestMatchers(
                                HttpMethod.GET,
                                "/api/properties/search")
                        .authenticated()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/properties/*")
                        .hasAuthority("ROLE_ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/properties")
                        .authenticated()

                        /*
                         * Inquiry endpoints. Rules decide the role; the
                         * controller also checks that a user only reads or
                         * deletes their own inquiries (CurrentUserService).
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/inquiries")
                        .hasAuthority("ROLE_USER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/inquiries/search")
                        .hasAuthority("ROLE_ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/inquiries/user/*/search")
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_USER")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/inquiries/*")
                        .hasAuthority("ROLE_ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/inquiries/*")
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_USER")

                        /*
                         * Feedback endpoints, checked the same way.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/feedback")
                        .hasAuthority("ROLE_USER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/feedback/search")
                        .hasAuthority("ROLE_ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/feedback/user/*/search")
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_USER")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/feedback/*")
                        .hasAuthority("ROLE_USER")

                        /*
                         * Every remaining endpoint requires
                         * authentication.
                         */
                        .anyRequest()
                        .authenticated()
                )

                /*
                 * Enables Google OAuth 2.0 and OpenID Connect login.
                 */
                .oauth2Login(oauth -> oauth

                        /*
                         * Starts Google authentication at:
                         *
                         * /oauth2/authorization/google
                         */
                        .authorizationEndpoint(authorization ->
                                authorization.baseUri(
                                        "/oauth2/authorization"))

                        /*
                         * Receives Google's callback at:
                         *
                         * /login/oauth2/code/google
                         */
                        .redirectionEndpoint(redirection ->
                                redirection.baseUri(
                                        "/login/oauth2/code/*"))

                        /*
                         * Creates or updates the local GOOGLE user.
                         */
                        .userInfoEndpoint(userInfo ->
                                userInfo.oidcUserService(
                                        customOidcUserService))

                        /*
                         * Generates a one-time login code and
                         * redirects the user to Angular.
                         */
                        .successHandler(
                                oAuth2AuthenticationSuccessHandler)

                        /*
                         * Redirects failed Google authentication
                         * attempts to the Angular login page.
                         */
                        .failureHandler(
                                oAuth2AuthenticationFailureHandler)
                );

        /*
         * A reverse proxy in front of the app can double-encode Google OAuth callback
         * parameters such as state and code.
         *
         * This filter normalizes those parameters before Spring
         * Security processes the callback.
         */
        http.addFilterBefore(
                oAuthCallbackDecodingFilter,
                OAuth2LoginAuthenticationFilter.class);

        /*
         * Existing custom JWT authentication continues to process
         * normal Property Nexus API requests.
         */
        http.addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}