package com.a02.boot.framework.social.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 第三方登录信息
 * Created by MaxWell on 2026/3/17 14:11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SocialUserInfo {
    private String platform;
    private String openid;
    private String unionId;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer gender;
    private String rawJson;
}
