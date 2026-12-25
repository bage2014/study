package com.example.cidi.release.gitlab;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 轻量 GitLab API 客户端：只用项目列表与用户校验两个接口。
 * 令牌只放在请求头，不进入日志与页面。
 */
@Component
public class GitlabClient {

    public List<GitlabProjectDto> listProjects(GitlabConfig config, String search) {
        GitlabProjectDto[] projects = client(config).get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/api/v4/projects")
                            .queryParam("membership", true)
                            .queryParam("simple", true)
                            .queryParam("per_page", 100)
                            .queryParam("order_by", "last_activity_at");
                    if (search != null && !search.isBlank()) {
                        uriBuilder.queryParam("search", search.trim());
                    }
                    return uriBuilder.build();
                })
                .retrieve()
                .body(GitlabProjectDto[].class);
        return projects == null ? List.of() : Arrays.asList(projects);
    }

    public Map<?, ?> currentUser(GitlabConfig config) {
        return client(config).get().uri("/api/v4/user").retrieve().body(Map.class);
    }

    private RestClient client(GitlabConfig config) {
        String baseUrl = config.getBaseUrl() == null ? "" : config.getBaseUrl().trim().replaceAll("/+$", "");
        if (baseUrl.isBlank() || config.getToken() == null || config.getToken().isBlank()) {
            throw new IllegalArgumentException("GitLab 地址或访问令牌为空");
        }
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("PRIVATE-TOKEN", config.getToken())
                .build();
    }

    public static String friendlyError(Exception e) {
        if (e instanceof RestClientResponseException response) {
            return "GitLab 接口返回 " + response.getStatusCode().value() + "，请检查地址与访问令牌权限";
        }
        if (e instanceof IllegalArgumentException illegal) {
            return illegal.getMessage();
        }
        return "无法连接 GitLab：" + e.getMessage();
    }
}
