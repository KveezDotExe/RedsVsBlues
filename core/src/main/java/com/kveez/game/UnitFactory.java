package com.kveez.game;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.physics.box2d.*;
import com.kveez.game.components.*;
import com.kveez.game.units.UnitType;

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
        FixtureDef fixtureDef = new FixtureDef();
        shape.setRadius(radiusMeters);
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;
        fixtureDef.friction = 0.5f;
        fixtureDef.filter.categoryBits = GameConfig.CAT_UNIT;
        body.createFixture(fixtureDef);

        shape.dispose();
        //PhysicsBodyComponent:
        PhysicsBodyComponent bodyComp = ecsWorld.edit(entityId).create(PhysicsBodyComponent.class);
        bodyComp.body = body;
        bodyComp.radius = radiusMeters;

        return entityId;
    }

    public int createUnit(UnitType type, float x, float y, int playerId){
        return createUnit(type,x,y,playerId, false);
    }

    public int createUnit(UnitType type, float x, float y, int playerId, boolean hasAggro){
        int id = createUnit(x,y);
        AnimationComponent anim = ecsWorld.edit(id).create(AnimationComponent.class);
        HealthComponent hp = ecsWorld.edit(id).create(HealthComponent.class);
        AttackComponent atck = ecsWorld.edit(id).create(AttackComponent.class);
        OwnerComponent owner = ecsWorld.edit(id).create(OwnerComponent.class);
        owner.playerId = playerId;
        Gdx.app.log("Spawn", "entityId=" + id + " playerId=" + playerId + " type=" + type);

        atck.attackType = type.attackType;
        hp.current = hp.max = 100f;
        atck.damage = 20f;
        atck.attackRangeMeters = 0.5f;
        atck.windUpSeconds = 0.2f;
        if (type.attackType == AttackComponent.AttackType.RANGED){
            atck.attackRangeMeters = 10f;
        }
        atck.coolDownSeconds = 1f;
        if (type == UnitType.BOWMAN){
            atck.coolDownSeconds = 2f;
        }

        if (hasAggro){
            AggroComponent aggro = ecsWorld.edit(id).create(AggroComponent.class);
            aggro.aggroRadiusMeters = 3f;
        }
        if (playerId > 104){
            hp.current = hp.max = 3000f; //test unit for hitting
        }

        Texture texture = assets.getManager().get(type.texturePath, Texture.class);
        UnitAnimationDescriptor desc = UnitAnimationLoader.loadDescriptor(type.jsonPath);
        anim.animations.putAll(UnitAnimationLoader.build(texture,desc));
        anim.currentKey = "idle";
        ecsWorld.edit(id).create(DirectionComponent.class);
        return id;
    }



}
