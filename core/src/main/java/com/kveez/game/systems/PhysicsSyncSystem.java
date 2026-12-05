package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.kveez.game.GameConfig;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.components.PositionComponent;

public class PhysicsSyncSystem extends IteratingSystem {

    private ComponentMapper<PositionComponent> mPosition;
    private ComponentMapper<PhysicsBodyComponent> mBody;

    public PhysicsSyncSystem(){
        super(Aspect.all(PositionComponent.class, PhysicsBodyComponent.class));
    }

    @Override
    protected void process(int entityId) {
        PositionComponent pos = mPosition.get(entityId);
        Body body = mBody.get(entityId).body;

        //position from physics to pixels for ECS
        Vector2 bodyPos = body.getPosition();
        pos.x = bodyPos.x * GameConfig.PIXEL_PER_METER;
        pos.y = bodyPos.y * GameConfig.PIXEL_PER_METER;

    }
}
