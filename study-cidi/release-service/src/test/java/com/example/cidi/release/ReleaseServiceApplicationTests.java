package com.example.cidi.release;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:release-test;DB_CLOSE_DELAY=-1",
        "release.data-dir=target/test-data",
        "release.workspace-root=target/test-data/workspace",
        "release.stack-root=target/test-data/stacks",
        "release.log-root=target/test-data/logs",
        "release.template-dir=../config/templates",
        "release.task-thread-count=1"
})
class ReleaseServiceApplicationTests {

    @Test
    void contextLoads() {
        // 上下文能正常启动即说明配置、实体与仓库装配正常
    }
}
