package com.bage.study.service.ops.support;

import javax.servlet.http.HttpServletRequest;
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

    public void success(String action, String app, String detail) {
        write("SUCCESS", action, app, detail);
    }

    public void failure(String action, String app, String detail) {
        write("FAILED", action, app, detail);
    }

    public String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        return authentication.getName();
    }

    private void write(String result, String action, String app, String detail) {
        LOG.info("result={} user={} ip={} action={} app={} detail={}",
                result, currentUser(), clientIp(), action, display(app), flatten(detail));
    }

    private String clientIp() {
        Object attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes) {
            HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.trim().isEmpty()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "-";
    }

    private String display(String app) {
        return app == null || app.trim().isEmpty() ? "-" : app;
    }

    private String flatten(String detail) {
        if (detail == null || detail.trim().isEmpty()) {
            return "-";
        }
        return detail.replace("\r", " ").replace("\n", " ").trim();
    }
}
