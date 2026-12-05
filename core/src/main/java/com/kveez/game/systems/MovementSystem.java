package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.kveez.game.GameConfig;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.components.PositionComponent;
import com.kveez.game.components.VelocityComponent;

public class MovementSystem extends IteratingSystem {

    private ComponentMapper<VelocityComponent> mVelocity;
    private ComponentMapper<PhysicsBodyComponent> mBody;

    private final Vector2 tmpVec = new Vector2(); //dodging allocation in the loop

    public MovementSystem(){
        super(Aspect.all(VelocityComponent.class, PositionComponent.class));
    }

    @Override
    protected void process(int entityId) {

        VelocityComponent vel = mVelocity.get(entityId);
        Body body = mBody.get(entityId).body;

        tmpVec.set(vel.vx / GameConfig.PIXEL_PER_METER, vel.vy / GameConfig.PIXEL_PER_METER);

        body.setLinearVelocity(tmpVec);

    }
}
