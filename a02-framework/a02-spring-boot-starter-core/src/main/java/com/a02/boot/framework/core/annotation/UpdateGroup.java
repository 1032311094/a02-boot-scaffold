package com.a02.boot.framework.core.annotation;

import java.lang.annotation.*;

/**
 * 修改场景的校验分组标记，配合 {@code @Validated(UpdateGroup.class)} 使用。
 *
 * <pre>{@code
 * @NotNull(groups = UpdateGroup.class, message = "修改时主键不能为空")
 * private Long id;
 * }</pre>
 *
 * @see CreateGroup
 */
// 仅作为 groups 的类型标记：@Target 限定为类型位置，避免被误标到字段或方法上
@Documented
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface UpdateGroup {
}
