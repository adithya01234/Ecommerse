package com.auracart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the AuraCart Spring Boot application.
 *
 * @SpringBootApplication combines:
 * - @Configuration        (defines Spring beans)
 * - @EnableAutoConfiguration (auto-configures Tomcat, JPA, MySQL DataSource)
 * - @ComponentScan        (finds our Controllers, Services, Repositories)
 */
@SpringBootApplication
public class AuraCartApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuraCartApplication.class, args);
    }
}
