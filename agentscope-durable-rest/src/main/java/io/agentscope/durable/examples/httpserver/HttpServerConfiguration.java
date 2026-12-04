package io.agentscope.durable.examples.httpserver;

import io.agentscope.durable.DurableRuntime;
import io.agentscope.durable.SessionBackend;
import io.agentscope.extensions.durable.jdbc.LocalBackend;
import java.io.IOException;
import java.nio.file.Files;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Durable resources owned by the Spring application context. */
@Configuration(proxyBeanMethods = false)
class HttpServerConfiguration {
    @Bean
    SessionBackend durableBackend(HttpServerProperties properties) throws IOException {
        Files.createDirectories(properties.getDataDirectory());
        return LocalBackend.open(properties.getDataDirectory());
    }

    @Bean
    DurableRuntime durableRuntime(SessionBackend backend) {
        return DurableRuntime.builder()
                .backend(backend)
                .definition("http-server-demo", "v1", "1")
                .build();
    }
}
