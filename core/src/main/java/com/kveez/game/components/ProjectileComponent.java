package com.kveez.game.components;

import com.artemis.Component;
import com.kveez.game.units.ProjectileType;

public class ProjectileComponent  extends Component {
    public ProjectileType type;
    public float damage;
    public int sourceId;
    public int targetEntityId = -1;
    public float speedMps;
    public float leftTimeRemaining = 3f;
    public boolean hasHit = false;
}
