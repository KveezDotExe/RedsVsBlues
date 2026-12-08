package com.kveez.game;


import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.physics.box2d.*;
import com.kveez.game.components.*;

public class UnitFactory {

    private final com.artemis.World ecsWorld;
    private final World physicsWorld;
    private final Assets assets;

    public UnitFactory (com.artemis.World ecsWorld, World physicsWorld, Assets assets){
        this.ecsWorld = ecsWorld;
        this.physicsWorld = physicsWorld;
        this.assets = assets;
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
        ecsWorld.edit(entityId).create(RotationComponent.class);

        float radiusPixels = 8;
        float radiusMeters = radiusPixels/GameConfig.PIXEL_PER_METER;

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.fixedRotation = true;
        bodyDef.position.set(x / GameConfig.PIXEL_PER_METER, y / GameConfig.PIXEL_PER_METER);
        Body body = physicsWorld.createBody(bodyDef);
        body.setUserData(entityId);

        CircleShape shape = new CircleShape();
        shape.setRadius(radiusMeters);
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;
        fixtureDef.friction = 0.5f;

        body.createFixture(fixtureDef);
        shape.dispose();
        //PhysicsBodyComponent:
        PhysicsBodyComponent bodyComp = ecsWorld.edit(entityId).create(PhysicsBodyComponent.class);
        bodyComp.body = body;
        bodyComp.radius = radiusMeters;

        return entityId;
    }

    public int createUnit(UnitType type, float x, float y, int playerId){
        int id = createUnit(x,y);
        AnimationComponent anim = ecsWorld.edit(id).create(AnimationComponent.class);
        Texture texture = assets.getManager().get(type.texturePath, Texture.class);
        UnitAnimationDescriptor desc = UnitAnimationLoader.loadDescriptor(type.jsonPath);
        anim.animations.putAll(UnitAnimationLoader.build(texture,desc));
        anim.currentKey = "idle";
        ecsWorld.edit(id).create(OwnerComponent.class).playerId = playerId;
        ecsWorld.edit(id).create(DirectionComponent.class);
        return id;
    }



}
