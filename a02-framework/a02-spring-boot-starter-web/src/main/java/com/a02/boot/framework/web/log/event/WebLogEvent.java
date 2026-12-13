package com.a02.boot.framework.web.log.event;

import com.a02.boot.framework.web.log.entity.ApiLog;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Web 操作日志事件。
 * <p>
 * 由 {@code LogAspect} 在每次请求处理完成后发布，供业务模块异步持久化到数据库。
 * Spring 事件机制保证同一 JVM 内的发布与监听解耦，集群部署下各节点分别
 * 发布/消费，最终写入同一共享数据库表。
 * </p>
 */
@Getter
public class WebLogEvent extends ApplicationEvent {

    private final ApiLog apiLog;

    public WebLogEvent(ApiLog apiLog) {
        super(apiLog);
        this.apiLog = apiLog;
    }

}