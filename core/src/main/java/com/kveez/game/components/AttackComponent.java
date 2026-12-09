package com.kveez.game.components;

import com.artemis.Component;

public class AttackComponent extends Component {

    public float damage = 25f;
    public float attackRangeMeters = 1.2f;
    public float coolDownSeconds = 0.5f;
    public float coolDownRemaining = 0f;
    public boolean triggered = false;

}
