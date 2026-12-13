package com.a02.boot.framework.common.constants;

/**
 * 通用常量：与具体业务无关的基础常量，按用途分为编码与路径、分隔符、数据库列名、链路追踪四组，
 * 用于替代散落的魔法值。
 */
public class CommonConstants {

    /** 默认字符集 UTF-8 */
    public static final String DEFAULT_CHARSET = "UTF-8";

    /** 接口版本前缀，与资源路径拼接后形如 /api/v1/user */
    public static final String API_PATH_VERSION_V1 = "/api/v1";

    /** 逗号分隔符 */
    public static final String SPLIT = ",";

    /** 冒号分隔符 */
    public static final String COLON = ":";

    /** 空格 */
    public static final String SPACE = " ";

    /** 下划线 */
    public static final String UNDERLINE = "_";

    /** 主键列名 */
    public static final String ID_SQL_FIELD = "id";

    /** 创建时间列名，对应 BaseEntity#createTime */
    public static final String CREATE_TIME_SQL_FIELD = "create_time";

    /** 创建人列名，对应 BaseEntity#createBy */
    public static final String CREATE_BY_SQL_FIELD = "create_by";

    /** 更新时间列名，对应 BaseEntity#updateTime */
    public static final String UPDATE_TIME_SQL_FIELD = "update_time";

    /** 更新人列名，对应 BaseEntity#updateBy */
    public static final String UPDATE_BY_SQL_FIELD = "update_by";

    /** 逻辑删除标记列名，对应 BaseEntity#isDeleted */
    public static final String DELETE_SQL_FIELD = "is_deleted";

    /** 乐观锁版本列名，对应 BaseEntity#version */
    public static final String VERSION_SQL_FIELD = "version";

    /** 链路追踪 ID 的字段名，通常作为日志 MDC 的 key */
    public static final String TRACE_ID = "traceId";

    /** 链路追踪 ID 的请求/响应头名称 */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /** 请求体/消息体的字段名 */
    public static final String BODY = "body";
}
