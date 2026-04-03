package com.cisco.gctechops.wellnesshub.config;

import com.hazelcast.config.*;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.spring.cache.HazelcastCacheManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableCaching
public class CacheConfig {
    @Value("${application.blocked-ips.ttl-seconds}")
    private int blockedIPsTTLSeconds;

    @Value("${application.blocked-ips.free-heap-size}")
    private int blockedIPsFreeHeapSize;

    @Value("${application.allowed-ips.ttl-seconds}")
    private int allowedIPsTTLSeconds;

    @Value("${application.allowed-ips.free-heap-size}")
    private int allowedIPsFreeHeapSize;

    @Bean
    public HazelcastInstance hazelcastInstance() {
        Config config = new Config();

        MapConfig blockedIPsMapConfig = new MapConfig()
                .setName("blockedIPs")
                .setEvictionConfig(new EvictionConfig()
                                           .setMaxSizePolicy(MaxSizePolicy.FREE_HEAP_SIZE)
                                           .setSize(blockedIPsFreeHeapSize))
                .setTimeToLiveSeconds(blockedIPsTTLSeconds);

        MapConfig allowedIPsMapConfig = new MapConfig()
                .setName("allowedIPs")
                .setEvictionConfig(new EvictionConfig()
                                           .setMaxSizePolicy(MaxSizePolicy.FREE_HEAP_SIZE)
                                           .setSize(allowedIPsFreeHeapSize))
                .setTimeToLiveSeconds(allowedIPsTTLSeconds);


        config
                .setInstanceName("hazelcast-instance")
                .addMapConfig(blockedIPsMapConfig)
                .addMapConfig(allowedIPsMapConfig)
                .getJetConfig()
                .setEnabled(true);

        NetworkConfig networkConfig = config.getNetworkConfig();
        JoinConfig joinConfig = networkConfig.getJoin();

        joinConfig
                .getAutoDetectionConfig()
                .setEnabled(false);

        return Hazelcast.newHazelcastInstance(config);
    }

    @Bean
    public HazelcastCacheManager cacheManager() {
        return new HazelcastCacheManager(hazelcastInstance());
    }
}

