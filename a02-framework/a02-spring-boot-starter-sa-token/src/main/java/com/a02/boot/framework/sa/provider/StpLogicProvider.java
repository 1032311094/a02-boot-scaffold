package com.a02.boot.framework.sa.provider;

import cn.dev33.satoken.stp.StpLogic;

/**
 * 提供当前应用使用的 Sa-Token 账号体系。
 * <p>
 * admin / portal 等部署模块分别实现并注册 Bean，绑定 {@link com.a02.boot.framework.sa.utils.StpKit#ADMIN}
 * 或 {@link com.a02.boot.framework.sa.utils.StpKit#USER} 等账号体系。
 */
public interface StpLogicProvider {

    /**
     * 获取当前应用的 {@link StpLogic} 实例。
     */
    StpLogic getStpLogic();

}
