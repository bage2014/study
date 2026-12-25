package com.study.wsm.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.study.wsm.client.model.RemoteMember;
import com.study.wsm.client.model.RemoteProject;
import com.study.wsm.client.model.RemoteSnapshot;
import com.study.wsm.client.model.RemoteTimeEntry;
import com.study.wsm.client.model.RemoteWorkPackage;
import com.study.wsm.config.OpenProjectProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 真实 OpenProject 数据源：调用 /api/v3 的 projects / work_packages / time_entries，
 * 并统一映射为薄层内部 DTO。鉴权使用 API Token（Basic: apikey:&lt;token&gt;）。
 */
public class HttpOpenProjectClient implements OpenProjectClient {

    private static final Logger log = LoggerFactory.getLogger(HttpOpenProjectClient.class);

    private final OpenProjectProperties properties;
    private final RestClient restClient;

    public HttpOpenProjectClient(OpenProjectProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(properties.getConnectTimeoutSeconds()));
        requestFactory.setReadTimeout(Duration.ofSeconds(properties.getReadTimeoutSeconds()));
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(properties.getApiRoot())
                .requestFactory(requestFactory);
        if (StringUtils.hasText(properties.getApiToken())) {
            builder.defaultHeaders(headers -> headers.setBasicAuth("apikey", properties.getApiToken()));
        }
        this.restClient = builder.build();
    }

    @Override
    public String mode() {
        return "HTTP";
    }

    @Override
    public RemoteSnapshot fetchSnapshot() {
        if (!properties.isConfigured()) {
            throw new IllegalStateException("未配置 op.base-url，无法从 OpenProject 拉取数据");
        }
        log.info("开始从 OpenProject 拉取快照：{}", properties.getApiRoot());
        List<JsonNode> projectNodes = fetchAll("/projects");
        Map<String, String> projectCodeById = new LinkedHashMap<>();
        List<RemoteProject> projects = new ArrayList<>();
        for (JsonNode node : projectNodes) {
            String id = node.path("id").asText();
            String identifier = node.path("identifier").asText();
            projectCodeById.put(id, identifier);
            projects.add(new RemoteProject(
                    identifier,
                    node.path("name").asText(),
                    text(link(node, "type")),
                    text(link(node, "responsible")),
                    null,
                    null,
                    null,
                    node.path("active").asBoolean(true) ? "进行中" : "已归档",
                    null,
                    null,
                    text(node.path("description"))));
        }

        List<RemoteWorkPackage> workPackages = new ArrayList<>();
        Set<String> assignees = new LinkedHashSet<>();
        for (JsonNode node : fetchAll("/work_packages")) {
            String projectCode = projectCodeById.getOrDefault(hrefId(link(node, "project")), null);
            if (projectCode == null) {
                continue;
            }
            String assignee = text(link(node, "assignee"));
            if (StringUtils.hasText(assignee)) {
                assignees.add(assignee);
            }
            workPackages.add(new RemoteWorkPackage(
                    node.path("id").asText(),
                    projectCode,
                    node.path("subject").asText(),
                    assignee,
                    mapWorkPackageStatus(text(link(node, "status"))),
                    mapWorkPackageType(text(link(node, "type"))),
                    parseDuration(node.path("estimatedTime").asText(null)),
                    parseDate(node.path("startDate").asText(null)),
                    parseDate(node.path("dueDate").asText(null))));
        }

        List<RemoteTimeEntry> timeEntries = new ArrayList<>();
        Set<String> contributors = new LinkedHashSet<>();
        for (JsonNode node : fetchAll("/time_entries")) {
            String projectCode = projectCodeById.getOrDefault(hrefId(link(node, "project")), null);
            if (projectCode == null) {
                continue;
            }
            String memberName = text(link(node, "user"));
            if (StringUtils.hasText(memberName)) {
                contributors.add(memberName);
            }
            timeEntries.add(new RemoteTimeEntry(
                    node.path("id").asText(),
                    projectCode,
                    hrefId(link(node, "workPackage")),
                    memberName,
                    parseDate(node.path("spentOn").asText(null)),
                    parseDuration(node.path("hours").asText(null)),
                    text(link(node, "activity"))));
        }

        List<RemoteMember> members = new ArrayList<>();
        for (String name : assignees) {
            members.add(new RemoteMember(name, null, null, null));
        }
        for (String name : contributors) {
            if (!assignees.contains(name)) {
                members.add(new RemoteMember(name, null, null, null));
            }
        }
        log.info("OpenProject 快照拉取完成：项目 {} 个，工作项 {} 个，工时 {} 条，成员 {} 人",
                projects.size(), workPackages.size(), timeEntries.size(), members.size());
        return new RemoteSnapshot(projects, workPackages, timeEntries, members);
    }

    private List<JsonNode> fetchAll(String path) {
        List<JsonNode> elements = new ArrayList<>();
        int offset = 1;
        while (true) {
            final int currentOffset = offset;
            JsonNode root = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path(path)
                            .queryParam("pageSize", properties.getPageSize())
                            .queryParam("offset", currentOffset)
                            .build())
                    .retrieve()
                    .body(JsonNode.class);
            JsonNode pageElements = root == null ? null : root.path("_embedded").path("elements");
            if (pageElements == null || !pageElements.isArray() || pageElements.isEmpty()) {
                break;
            }
            pageElements.forEach(elements::add);
            if (pageElements.size() < properties.getPageSize()) {
                break;
            }
            offset++;
        }
        return elements;
    }

    private JsonNode link(JsonNode node, String name) {
        return node.path("_links").path(name);
    }

    private String text(JsonNode node) {
        if (node == null || node.isMissingNode()) {
            return null;
        }
        String value = node.path("title").asText(null);
        return StringUtils.hasText(value) ? value : null;
    }

    private String hrefId(JsonNode linkNode) {
        if (linkNode == null || linkNode.isMissingNode()) {
            return null;
        }
        String href = linkNode.path("href").asText(null);
        if (!StringUtils.hasText(href)) {
            return null;
        }
        String trimmed = href.endsWith("/") ? href.substring(0, href.length() - 1) : href;
        return trimmed.substring(trimmed.lastIndexOf('/') + 1);
    }

    private String mapWorkPackageStatus(String remoteStatus) {
        if (remoteStatus == null) {
            return "OPEN";
        }
        String lower = remoteStatus.toLowerCase();
        if (lower.contains("closed") || lower.contains("done") || lower.contains("resolved") || remoteStatus.contains("完成")) {
            return "CLOSED";
        }
        if (lower.contains("progress") || lower.contains("specification") || lower.contains("developed")
                || remoteStatus.contains("进行")) {
            return "IN_PROGRESS";
        }
        return "OPEN";
    }

    private String mapWorkPackageType(String remoteType) {
        if (remoteType == null) {
            return "TASK";
        }
        String lower = remoteType.toLowerCase();
        if (lower.contains("milestone") || remoteType.contains("里程碑")) {
            return "MILESTONE";
        }
        if (lower.contains("bug")) {
            return "BUG";
        }
        if (lower.contains("epic") || lower.contains("feature") || remoteType.contains("需求")) {
            return "FEATURE";
        }
        return "TASK";
    }

    private LocalDate parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** 解析 ISO-8601 时长，如 PT24H / PT4H30M / P1DT2H */
    private Double parseDuration(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            double days = 0;
            double hours = 0;
            double minutes = 0;
            String body = value.trim().toUpperCase();
            java.util.regex.Matcher matcher = java.util.regex.Pattern
                    .compile("P(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?)?").matcher(body);
            if (matcher.matches()) {
                days = matcher.group(1) == null ? 0 : Double.parseDouble(matcher.group(1));
                hours = matcher.group(2) == null ? 0 : Double.parseDouble(matcher.group(2));
                minutes = matcher.group(3) == null ? 0 : Double.parseDouble(matcher.group(3));
            } else {
                return Double.parseDouble(body);
            }
            return days * 24 + hours + minutes / 60;
        } catch (RuntimeException e) {
            log.warn("无法解析工时字段：{}", value);
            return null;
        }
    }
}
