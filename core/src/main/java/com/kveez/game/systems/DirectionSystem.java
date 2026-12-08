package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.kveez.game.components.Direction;
import com.kveez.game.components.DirectionComponent;
import com.kveez.game.components.VelocityComponent;

public class DirectionSystem extends IteratingSystem {

    private ComponentMapper<VelocityComponent> mVel;
    private ComponentMapper<DirectionComponent> mDir;

    public DirectionSystem(){
        super(Aspect.all(VelocityComponent.class, DirectionComponent.class));
    }

    @Override
    protected void process(int entityId) {
        VelocityComponent vel = mVel.get(entityId);
        DirectionComponent dir = mDir.get(entityId);
        dir.current = Direction.directionFromVelocity(vel.vx, vel.vy, dir.current);
    }
}
