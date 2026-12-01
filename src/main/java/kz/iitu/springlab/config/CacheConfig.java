// LAB13 Sembai Aida IT1-2406-IS | Task 1: caching enabled in its own configuration class
package kz.iitu.springlab.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {
}