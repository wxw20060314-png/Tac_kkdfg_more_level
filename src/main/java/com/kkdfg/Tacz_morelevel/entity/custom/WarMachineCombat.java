package com.kkdfg.Tacz_morelevel.entity.custom;

/** 战争机器与狂化战争机器共用的瞄准、飞行标记。 */
public interface WarMachineCombat {

    boolean isPowerMechFlying();

    void setPowerMechFlying(boolean flying);

    boolean hasStrictGunSight();

    boolean hasRpgGunSight();
}
