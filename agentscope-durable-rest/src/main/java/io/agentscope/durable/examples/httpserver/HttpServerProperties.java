package io.agentscope.durable.examples.httpserver;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuration for the public Durable host. */
@ConfigurationProperties("durable.http-server")
public class HttpServerProperties {
    private Path dataDirectory = Path.of("durable-http-server-data");
    private String namespace = "demo";

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public void setDataDirectory(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }
}
