package com.a02.boot.framework.xxljob.core.domain;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 定时任务日志实体
 *
 * @author a02-boot
 */
@Data
public class JobLog implements Serializable {
    /**
     * 追踪编号
     */
    private String traceId;

    /**
     * 任务名称
     */
    private String jobName;

    /**
     * 任务参数
     */
    private String jobParam;

    /**
     * 执行结果
     */
    private String result;

    /**
     * 异常信息
     */
    private String errorMsg;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 唯一标识
     */
    private String uniqueId;

    /**
     * 执行状态（true: 成功, false: 失败）
     */
    private boolean flag;
}

