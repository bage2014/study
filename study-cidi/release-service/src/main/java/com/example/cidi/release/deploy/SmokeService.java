package com.example.cidi.release.deploy;

import com.example.cidi.release.config.ReleaseConfig;
import com.example.cidi.release.project.ReleaseProject;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class SmokeService {

    private final ReleaseConfig config;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public SmokeService(ReleaseConfig config) {
        this.config = config;
    }

    public String url(ReleaseProject project) {
        return "http://" + config.getHostAddress() + ":" + project.getEdgePort() + project.getSmokePath();
    }

    public int check(ReleaseProject project) {
        String url = url(project);
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            int status = response.statusCode();
            if (status != 200) {
                throw new IllegalStateException("冒烟失败：" + url + " 返回 HTTP " + status);
            }
            return status;
        } catch (IllegalStateException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("冒烟请求被中断：" + url);
        } catch (Exception e) {
            throw new IllegalStateException("冒烟请求失败：" + url + "，" + e.getMessage());
        }
    }
}
