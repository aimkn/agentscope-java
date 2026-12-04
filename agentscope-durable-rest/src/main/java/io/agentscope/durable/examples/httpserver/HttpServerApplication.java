package io.agentscope.durable.examples.httpserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/** Standard Spring Boot Web host for the public Durable API. */
@SpringBootApplication
@EnableConfigurationProperties(HttpServerProperties.class)
public class HttpServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(HttpServerApplication.class, args);
    }
}
