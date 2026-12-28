package com.example.cidi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CidiShellApplication {

    public static void main(String[] args) {
        SpringApplication.run(CidiShellApplication.class, args);
    }
}
