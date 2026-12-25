package com.example.cidi.release.gitlab;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitlabProjectDto(
        Long id,
        String name,
        @JsonProperty("path_with_namespace") String pathWithNamespace,
        @JsonProperty("default_branch") String defaultBranch,
        @JsonProperty("http_url_to_repo") String httpUrlToRepo,
        @JsonProperty("web_url") String webUrl,
        String description) {
}
