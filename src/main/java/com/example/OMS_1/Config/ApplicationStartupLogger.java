package com.example.OMS_1.Config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApplicationStartupLogger implements CommandLineRunner {

    @Value("${jwt.secret:DEFAULT_SECRET}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    @Value("${client.url:http://localhost:4200}")
    private String clientUrl;

    @Value("${stripe.mock:false}")
    private boolean stripeMockMode;

    @Value("${server.port:8088}")
    private String serverPort;

    @Override
    public void run(String... args) throws Exception {
        log.info("========== OMS Application Configuration Loaded ==========");
        log.info("✓ Server Port: {}", serverPort);
        log.info("✓ JWT Expiration: {} ms ({}h)", jwtExpiration, jwtExpiration / (1000 * 3600));
        log.info("✓ Client URL: {}", clientUrl);
        log.info("✓ Stripe Mode: {}", stripeMockMode ? "MOCK" : "PRODUCTION");
        log.info("============================================================");
    }
}

