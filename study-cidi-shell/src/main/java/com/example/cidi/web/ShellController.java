package com.example.cidi.web;

import com.example.cidi.service.ServiceManager;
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

    public ShellController(ServiceManager serviceManager) {
        this.serviceManager = serviceManager;
    }

    /** 当前配置：根路径、执行环境、超时、各环境脚本、pid 规则、登录账号 */
    @GetMapping("/config")
    public ApiResult<ShellDtos.ConfigVO> config() {
        return ApiResult.ok(serviceManager.currentConfig());
    }

    /** 修改配置，保存后写入 config.yml */
    @PutMapping("/config")
    public ApiResult<ShellDtos.ConfigVO> updateConfig(@RequestBody ConfigRequest request) {
        return ApiResult.ok(serviceManager.updateConfig(request.rootPath(), request.platform(),
                request.timeoutSeconds(), request.pidFiles(), request.scripts()));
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

    /** 执行启动/停止，或删除PID */
    @PostMapping("/action")
    public ApiResult<ShellDtos.ActionVO> action(@RequestBody ActionRequest request) {
        return ApiResult.ok(serviceManager.action(request.path(), request.action()));
    }

    public record ConfigRequest(String rootPath, String platform, Integer timeoutSeconds,
                                List<String> pidFiles,
                                Map<String, Map<String, String>> scripts) {
    }

    public record ActionRequest(String path, String action) {
    }
}
