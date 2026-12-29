package com.bage.study.service.ops.web;

import com.bage.study.service.ops.service.OperationLogService;
import com.bage.study.service.ops.service.ServiceManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ShellController {

    private final ServiceManager serviceManager;
    private final OperationLogService operationLogService;

    public ShellController(ServiceManager serviceManager, OperationLogService operationLogService) {
        this.serviceManager = serviceManager;
        this.operationLogService = operationLogService;
    }

    /** 当前配置：根路径、执行环境、超时、各环境脚本、pid 规则、登录账号 */
    @GetMapping("/config")
    public ApiResult<ShellDtos.ConfigVO> config() {
        return ApiResult.ok(serviceManager.currentConfig());
    }

    /** 修改配置，保存后写入 config.yml */
    @PutMapping("/config")
    public ApiResult<ShellDtos.ConfigVO> updateConfig(@RequestBody ConfigRequest request) {
        return ApiResult.ok(serviceManager.updateConfig(request.rootPath, request.platform,
                request.timeoutSeconds, request.pidFiles, request.scripts));
    }

    /** 列出根路径下的应用，path 为空时即根路径 */
    @GetMapping("/list")
    public ApiResult<ShellDtos.ListVO> list(@RequestParam(defaultValue = "") String path) {
        return ApiResult.ok(serviceManager.list(path));
    }

    /** 服务详情 */
    @GetMapping("/detail")
    public ApiResult<ShellDtos.DetailVO> detail(@RequestParam String path) {
        return ApiResult.ok(serviceManager.detail(path));
    }

    /** 执行启动/停止，或删除PID；可使用页面确认时编辑后的完整路径 */
    @PostMapping("/action")
    public ApiResult<ShellDtos.ActionVO> action(@RequestBody ActionRequest request) {
        return ApiResult.ok(serviceManager.action(request.path, request.action,
                request.scriptPath, request.pidFilePaths));
    }

    /** 查询近 7 天的操作日志，可按应用过滤 */
    @GetMapping("/logs")
    public ApiResult<ShellDtos.LogsVO> logs(@RequestParam(defaultValue = "") String date,
                                            @RequestParam(defaultValue = "") String app) {
        return ApiResult.ok(operationLogService.query(date, app));
    }

    /** 清理预览：统计 7 天前的 operation / study-service-ops 日志文件 */
    @GetMapping("/logs/cleanup")
    public ApiResult<ShellDtos.LogCleanupVO> previewCleanup() {
        return ApiResult.ok(operationLogService.previewCleanup());
    }

    /** 删除 7 天前的日志文件 */
    @PostMapping("/logs/cleanup")
    public ApiResult<ShellDtos.LogCleanupVO> cleanupLogs() {
        return ApiResult.ok(operationLogService.cleanup());
    }

    /** 页面提交的配置内容 */
    public static class ConfigRequest {

        public String rootPath;
        public String platform;
        public Integer timeoutSeconds;
        public List<String> pidFiles;
        public Map<String, Map<String, String>> scripts;
    }

    /** 页面提交的操作内容 */
    public static class ActionRequest {

        public String path;
        public String action;
        public String scriptPath;
        public List<String> pidFilePaths;
    }
}
