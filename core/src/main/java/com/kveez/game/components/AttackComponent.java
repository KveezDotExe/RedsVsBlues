package com.kveez.game.components;

import com.artemis.Component;

import java.util.random.RandomGenerator;

public class AttackComponent extends Component {

    public float damage = 25f;
    public float attackRangeMeters = 1.2f;
    public float coolDownSeconds = 0.5f;
    public float coolDownRemaining = 0f;
    public boolean triggered = false;
    public boolean isRanged = false;

    public enum AttackType {MELEE, RANGED}
    public AttackType attackType = AttackType.MELEE;
    public float projectileSpeedMps = 8f;

    public float windUpSeconds = 0.15f;
    public float windUpRemaining = 0f;
    public boolean pendingFire = false;
    public int pendingFireId = -1;

}
