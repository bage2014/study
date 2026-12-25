package com.study.wsm.config;

import com.study.wsm.dto.SyncResult;
import com.study.wsm.service.OpenProjectSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时自动同步一次（op.sync-on-start=true 生效）。
 * 真实环境连不上底座时不阻断启动，只记录告警，避免整个页面不可用。
 */
@Component
public class StartupSyncRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupSyncRunner.class);

    private final OpenProjectSyncService syncService;
    private final OpenProjectProperties properties;

    public StartupSyncRunner(OpenProjectSyncService syncService, OpenProjectProperties properties) {
        this.syncService = syncService;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isSyncOnStart()) {
            log.info("已关闭启动同步（op.sync-on-start=false）");
            return;
        }
        if (!properties.isConfigured()) {
            log.warn("未配置 op.base-url，跳过启动同步；请在配置中填写 OpenProject 地址后重启或手动同步");
            return;
        }
        try {
            SyncResult result = syncService.sync();
            log.info("启动同步成功：mode={}，项目 {} 个，工作项 {} 个，工时 {} 条",
                    result.mode(), result.projectCount(), result.workPackageCount(), result.timeEntryCount());
        } catch (RuntimeException e) {
            log.warn("启动同步失败（不影响薄层启动，可在页面上手动重试）：{}", e.getMessage());
        }
    }
}
