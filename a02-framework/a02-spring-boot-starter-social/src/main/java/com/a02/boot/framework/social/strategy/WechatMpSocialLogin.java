package com.a02.boot.framework.social.strategy;

import com.a02.boot.framework.social.SocialLogin;
import com.a02.boot.framework.social.domain.SocialUserInfo;
import com.a02.boot.framework.social.enums.PlatformEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Created by MaxWell on 2026/3/17 16:21
 */
@Service
@RequiredArgsConstructor
public class WechatMpSocialLogin implements SocialLogin {
    @Override
    public String getPlatform() {
        return PlatformEnum.WECHAT_MP.getCode();
    }

    @Override
    public String getAuthorizeUrl() {
        return "https://open.weixin.qq.com/connect/oauth2/authorize";
    }

    @Override
    public SocialUserInfo getUserInfo(String code) {
        String authCode = StringUtils.defaultIfBlank(code, "demo");
        SocialUserInfo userInfo = new SocialUserInfo();
        userInfo.setPlatform(getPlatform());
        userInfo.setOpenid("wxmp_" + authCode);
        userInfo.setUnionId("union_" + authCode);
        userInfo.setNickname("微信用户-" + authCode);
        userInfo.setAvatar("https://example.com/avatar/" + authCode + ".png");
        userInfo.setGender(0);
        userInfo.setRawJson("{\"mock\":true,\"code\":\"" + authCode + "\"}");
        return userInfo;
    }
}
