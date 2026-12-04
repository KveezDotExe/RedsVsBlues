package com.kveez.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.physics.box2d.*;

public class UnitFactory {

    private final com.artemis.World ecsWorld;
    private final World physicsWorld;

    public UnitFactory (com.artemis.World ecsWorld, World physicsWorld){
        this.ecsWorld = ecsWorld;
        this.physicsWorld = physicsWorld;
    }

    public int createUnit(float x, float y){
        int entityId = ecsWorld.create();


        //add components
        ecsWorld.edit(entityId).create(PositionComponent.class).x =x;
        ecsWorld.edit(entityId).getEntity().getComponent(PositionComponent.class).y = y;
        ecsWorld.edit(entityId).create(VelocityComponent.class);

        //create a box2d body
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x / GameConfig.PIXEL_PER_METER, y / GameConfig.PIXEL_PER_METER);
        Body body = physicsWorld.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(64f / GameConfig.PIXEL_PER_METER, 64f / GameConfig.PIXEL_PER_METER);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;
        fixtureDef.friction = 0.5f;
        body.createFixture(fixtureDef);
        shape.dispose();

        ecsWorld.edit(entityId).create(PhysicsBodyComponent.class).body = body;

        return entityId;
    }

}
