package com.estateconnect.app.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Turns on Spring's caching and registers the caches by name. Only the
 * property lists are cached (see {@code PropertyServiceImpl}); the inquiry and
 * feedback lists are paged searches with many filters, so they are not.
 */
@Configuration
@EnableCaching
public class CacheConfig {
    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("properties");
    }
}
