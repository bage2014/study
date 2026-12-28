package com.example.cidi.support;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 操作审计日志：统一输出到 OPERATION 日志，按天落盘到 operation.yyyy-MM-dd.log。
 */
@Component
public class OperationLogger {

    private static final Logger LOG = LoggerFactory.getLogger("OPERATION");

    public void success(String action, String target, String detail) {
        write("SUCCESS", action, target, detail);
    }

    public void failure(String action, String target, String detail) {
        write("FAILED", action, target, detail);
    }

    public String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        return authentication.getName();
    }

    private void write(String result, String action, String target, String detail) {
        LOG.info("result={} user={} ip={} action={} target={} detail={}",
                result, currentUser(), clientIp(), action, display(target), flatten(detail));
    }

    private String clientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            HttpServletRequest request = attributes.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "-";
    }

    private String display(String target) {
        return target == null || target.isBlank() ? "/" : target;
    }

    private String flatten(String detail) {
        if (detail == null || detail.isBlank()) {
            return "-";
        }
        return detail.replace("\r", " ").replace("\n", " ").trim();
    }
}
