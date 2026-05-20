package com.enveu.streamverse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableMethodSecurity
public class StreamverseApplication {
    public static void main(String[] args) {
        SpringApplication.run(StreamverseApplication.class, args);
    }
}
