package io.agentgrid.agentgridneobankapi;

import io.agentgrid.agentgridneobankapi.infrastructure.properties.CorsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CorsProperties.class)
public class AgentGridNeobankApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentGridNeobankApiApplication.class, args);
    }

}
