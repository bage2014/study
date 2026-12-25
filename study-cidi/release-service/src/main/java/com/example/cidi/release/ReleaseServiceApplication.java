package com.example.cidi.release;

import com.example.cidi.release.config.ReleaseConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
@EnableConfigurationProperties(ReleaseConfig.class)
public class ReleaseServiceApplication {

    public static void main(String[] args) throws IOException {
        // H2 不会自动创建父目录，启动前先把数据目录准备好
        String dataDir = System.getenv().getOrDefault("CIDI_DATA_DIR", "./data");
        Files.createDirectories(Path.of(dataDir, "db"));
        Files.createDirectories(Path.of(dataDir, "workspace"));
        Files.createDirectories(Path.of(dataDir, "stacks"));
        Files.createDirectories(Path.of(dataDir, "logs"));
        SpringApplication.run(ReleaseServiceApplication.class, args);
    }
}
