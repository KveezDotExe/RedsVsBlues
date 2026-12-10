package com.kveez.game.components;

import com.artemis.Component;

public class ProjectileComponent  extends Component {
    public float damage;
    public int sourceId;
    public int targetEntityId = -1;
    public float speedMps;
    public float leftTimeRemaining = 3f;
    public boolean hasHit = false;
}
