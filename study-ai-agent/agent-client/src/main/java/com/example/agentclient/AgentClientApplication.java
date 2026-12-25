package com.example.agentclient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AgentClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentClientApplication.class, args);
    }
}
