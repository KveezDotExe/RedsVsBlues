package com.kveez.game;

import com.badlogic.gdx.physics.box2d.*;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.components.PositionComponent;
import com.kveez.game.components.SelectableComponent;
import com.kveez.game.components.VelocityComponent;

public class UnitFactory {

    private final com.artemis.World ecsWorld;
    private final World physicsWorld;

    public UnitFactory (com.artemis.World ecsWorld, World physicsWorld){
        this.ecsWorld = ecsWorld;
        this.physicsWorld = physicsWorld;
    }

    public int createUnit(float x, float y){
        int entityId = ecsWorld.create();


        //PositionComponent
        PositionComponent pos = ecsWorld.edit(entityId).create(PositionComponent.class);
        pos.x = x;
        pos.y = y;

        //VelocityComponent
        ecsWorld.edit(entityId).create(VelocityComponent.class);
        ecsWorld.edit(entityId).create(SelectableComponent.class);


        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x / GameConfig.PIXEL_PER_METER, y / GameConfig.PIXEL_PER_METER);
        Body body = physicsWorld.createBody(bodyDef);
        body.setUserData(entityId);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(16f / GameConfig.PIXEL_PER_METER, 16f / GameConfig.PIXEL_PER_METER);
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;
        fixtureDef.friction = 0.5f;

        body.createFixture(fixtureDef);
        shape.dispose();

        //PhysicsBodyComponent:
        PhysicsBodyComponent bodyComp = ecsWorld.edit(entityId).create(PhysicsBodyComponent.class);
        bodyComp.body = body;

        return entityId;
    }

}
