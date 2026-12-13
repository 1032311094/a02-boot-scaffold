package com.a02.boot.framework.sa.support;

import cn.dev33.satoken.stp.StpLogic;
import com.a02.boot.framework.sa.provider.StpLogicProvider;

/**
 * 从当前 Sa-Token 会话解析审计字段（如 loginName）。
 */
public final class SaAuditSupport {

    private SaAuditSupport() {
    }

    /**
     * 获取当前登录用户名（会话中的 loginName）。
     */
    public static String resolveLoginName(StpLogicProvider stpLogicProvider) {
        if (stpLogicProvider == null) {
            return null;
        }
        try {
            StpLogic stpLogic = stpLogicProvider.getStpLogic();
            if (!stpLogic.isLogin()) {
                return null;
            }
            return stpLogic.getSession().getString("loginName");
        } catch (Exception ignored) {
            return null;
        }
    }

}
