package com.a02.boot.demo.controller;

import com.a02.boot.framework.common.domain.ApiResponse;
import com.a02.boot.framework.core.validation.Mobile;
import com.a02.boot.framework.web.desensitize.annotation.Desensitize;
import com.a02.boot.framework.web.desensitize.enums.DesensitizeType;
import com.a02.boot.framework.web.log.annotation.WebLog;
import com.a02.boot.framework.web.log.enums.BusinessType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 示例接口：演示统一响应、参数校验、脱敏与操作日志。
 */
@RestController
@RequestMapping("/demo")
public class DemoController {

    /**
     * 最简单的连通性接口。
     */
    @GetMapping("/hello")
    public ApiResponse<Map<String, Object>> hello(
            @RequestParam(defaultValue = "A02") String name) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("message", "Hello, " + name);
        data.put("time", LocalDateTime.now());
        return ApiResponse.success(data);
    }

    /**
     * 演示 @Valid 参数校验、@WebLog 操作日志与 @Desensitize 返回脱敏。
     */
    @PostMapping("/users")
    @WebLog(title = "创建用户", businessType = BusinessType.INSERT)
    public ApiResponse<UserVO> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserVO user = new UserVO();
        user.setId(1L);
        user.setUsername(request.getUsername());
        user.setMobile(request.getMobile());
        user.setEmail(request.getEmail());
        return ApiResponse.success(user);
    }

    /**
     * 创建用户请求。
     */
    @Data
    public static class CreateUserRequest {

        @NotBlank(message = "用户名不能为空")
        private String username;

        @Mobile
        private String mobile;

        @Email(message = "邮箱格式不正确")
        private String email;
    }

    /**
     * 创建用户响应，手机号、邮箱返回时自动脱敏。
     */
    @Data
    public static class UserVO {

        private Long id;

        private String username;

        @Desensitize(type = DesensitizeType.PHONE)
        private String mobile;

        @Desensitize(type = DesensitizeType.EMAIL)
        private String email;
    }
}
