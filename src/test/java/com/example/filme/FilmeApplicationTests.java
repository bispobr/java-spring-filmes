package com.example.filme;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FilmeApplicationTests {

    @Autowired
    private CacheManager cacheManager;

    @Test
    void contextLoads() {
    }

    @Test
    void deveConfigurarCacheCaffeineParaDados() {
        assertInstanceOf(CaffeineCacheManager.class, cacheManager);
        assertNotNull(cacheManager.getCache("dados"));
    }
}
