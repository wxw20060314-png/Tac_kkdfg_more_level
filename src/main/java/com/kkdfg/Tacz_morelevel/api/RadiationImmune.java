package com.kkdfg.Tacz_morelevel.api;

/**
 * 辐射屏蔽。基类默认受辐射；子类把 {@link #ignoresRadiation()} 改成 true 才跳过。
 * 环境事件会清掉已有辐射，效果结算也不扣血。
 */
public interface RadiationImmune {

    /** 基类默认受辐射。 */
    default boolean ignoresRadiation() {
        return false;
    }
}
