package com.estateconnect.app.config;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthCallbackDecodingFilter
        extends OncePerRequestFilter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    OAuthCallbackDecodingFilter.class);

    private static final String GOOGLE_CALLBACK_PATH =
            "/login/oauth2/code/google";

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        return !GOOGLE_CALLBACK_PATH.equals(
                request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        LOGGER.debug(
                "Normalizing encoded Google OAuth callback parameters");

        HttpServletRequest normalizedRequest =
                new OAuthCallbackRequestWrapper(request);

        filterChain.doFilter(
                normalizedRequest,
                response);
    }

    private static final class OAuthCallbackRequestWrapper
            extends HttpServletRequestWrapper {

        private final Map<String, String[]> normalizedParameters;

        private OAuthCallbackRequestWrapper(
                HttpServletRequest request) {

            super(request);

            this.normalizedParameters =
                    normalizeParameters(
                            request.getParameterMap());
        }

        @Override
        public String getParameter(String name) {

            String[] values =
                    normalizedParameters.get(name);

            if (values == null || values.length == 0) {
                return null;
            }

            return values[0];
        }

        @Override
        public String[] getParameterValues(String name) {

            String[] values =
                    normalizedParameters.get(name);

            if (values == null) {
                return null;
            }

            return values.clone();
        }

        @Override
        public Map<String, String[]> getParameterMap() {

            Map<String, String[]> copiedParameters =
                    new HashMap<>();

            normalizedParameters.forEach(
                    (name, values) ->
                            copiedParameters.put(
                                    name,
                                    values.clone()));

            return Collections.unmodifiableMap(
                    copiedParameters);
        }

        @Override
        public Enumeration<String> getParameterNames() {

            return Collections.enumeration(
                    normalizedParameters.keySet());
        }

        private static Map<String, String[]>
                normalizeParameters(
                        Map<String, String[]> parameters) {

            Map<String, String[]> normalized =
                    new HashMap<>();

            parameters.forEach((name, values) -> {

                String[] normalizedValues =
                        new String[values.length];

                for (int index = 0;
                        index < values.length;
                        index++) {

                    normalizedValues[index] =
                            decodeOneAdditionalTime(
                                    values[index]);
                }

                normalized.put(
                        name,
                        normalizedValues);
            });

            return normalized;
        }

        private static String decodeOneAdditionalTime(
                String value) {

            if (value == null) {
                return null;
            }

            /*
             * Decode only if the value still contains encoded
             * percent sequences after normal servlet decoding.
             *
             * This avoids unnecessarily decoding ordinary values.
             */
            if (!value.contains("%")) {
                return value;
            }

            try {
                return URLDecoder.decode(
                        value,
                        StandardCharsets.UTF_8.name());

            } catch (IllegalArgumentException exception) {
                return value;

            } catch (IOException exception) {
                throw new IllegalStateException(
                        "UTF-8 decoding is unavailable",
                        exception);
            }
        }
    }
}