package com.a02.boot.framework.sa.provider;

import cn.dev33.satoken.stp.StpLogic;
import com.a02.boot.framework.sa.utils.StpKit;

/**
 * 默认使用 {@link StpKit#DEFAULT}。
 */
public class DefaultStpLogicProvider implements StpLogicProvider {

    @Override
    public StpLogic getStpLogic() {
        return StpKit.DEFAULT;
    }

}
