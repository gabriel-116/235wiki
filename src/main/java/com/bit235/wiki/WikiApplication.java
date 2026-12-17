// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Wiki web application.
 * Spring Boot starts the embedded web server and scans this package for
 * controllers, services, repositories and other components.
 */
@SpringBootApplication
public class WikiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WikiApplication.class, args);
    }
}
