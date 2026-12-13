package com.a02.boot.event.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 示例任务：在 XXL-Job 调度中心注册名为 {@code testJobHandler} 的任务即可触发。
 */
@Component
public class TestJobHandler {

    @XxlJob("testJobHandler")
    public void execute() {
        XxlJobHelper.log("A02 test job executed at {}", LocalDateTime.now());
    }
}
