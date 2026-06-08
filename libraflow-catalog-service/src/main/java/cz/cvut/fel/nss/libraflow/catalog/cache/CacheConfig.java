package cz.cvut.fel.nss.libraflow.catalog.cache;

import com.hazelcast.config.Config;
import com.hazelcast.config.EvictionConfig;
import com.hazelcast.config.EvictionPolicy;
import com.hazelcast.config.MapConfig;
import com.hazelcast.config.MaxSizePolicy;
import com.hazelcast.spring.cache.HazelcastCacheManager;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Hazelcast distributed cache for the CatalogService.
 * Cache-Aside pattern: write-through on catalog changes, invalidate on admin operations.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String BOOKS_CACHE = "books";
    public static final String SEARCH_RESULTS_CACHE = "searchResults";

    @Bean
    public Config hazelcastConfig() {
        Config config = new Config();
        config.setClusterName("libraflow-cluster");
        config.setInstanceName("libraflow-catalog");

        // book detail cache - longer TTL
        MapConfig booksMap = new MapConfig(BOOKS_CACHE)
                .setTimeToLiveSeconds(600)
                .setEvictionConfig(new EvictionConfig()
                        .setEvictionPolicy(EvictionPolicy.LRU)
                        .setMaxSizePolicy(MaxSizePolicy.PER_NODE)
                        .setSize(1000));
        config.addMapConfig(booksMap);

        // search results cache - shorter TTL
        MapConfig searchMap = new MapConfig(SEARCH_RESULTS_CACHE)
                .setTimeToLiveSeconds(300)
                .setEvictionConfig(new EvictionConfig()
                        .setEvictionPolicy(EvictionPolicy.LRU)
                        .setMaxSizePolicy(MaxSizePolicy.PER_NODE)
                        .setSize(500));
        config.addMapConfig(searchMap);

        return config;
    }

    @Bean
    public CacheManager cacheManager(HazelcastInstance hazelcastInstance) {
        return new HazelcastCacheManager(hazelcastInstance);
    }
}