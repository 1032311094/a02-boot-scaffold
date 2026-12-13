package com.a02.boot.framework.social;

import com.a02.boot.framework.social.domain.SocialUserInfo;

/**
 * 第三方登录服务接口
 */
public interface SocialLogin {

    String getPlatform();

    String getAuthorizeUrl();

    SocialUserInfo getUserInfo(String code);
}
