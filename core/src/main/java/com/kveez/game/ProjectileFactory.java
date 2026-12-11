package com.kveez.game;

import com.artemis.ComponentMapper;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.physics.box2d.*;
import com.kveez.game.components.*;
import com.kveez.game.units.ProjectileType;

public class ProjectileFactory {

    private com.artemis.World ecsWorld;
    private final World physicsWorld;
    private final Assets assets;

    public ProjectileFactory(World physicsWorld, Assets assets) {
        this.physicsWorld = physicsWorld;
        this.assets = assets;
    }

    public void bindWorld(com.artemis.World ecsWorld){
        this.ecsWorld= ecsWorld;
    }

    public int spawn(ProjectileType type, float fromX, float fromY, int targetEntityId, float targetX, float targetY, float damage, int sourcePlayerId, float speedMps){

        if (ecsWorld == null){
            throw new IllegalArgumentException("the artemis World is not initialized");
        }

        int id = ecsWorld.create();

        PositionComponent pos = ecsWorld.edit(id).create(PositionComponent.class);
        pos.x = fromX;
        pos.y = fromY;

        ecsWorld.edit(id).create(RotationComponent.class);
        ecsWorld.edit(id).create(OwnerComponent.class).playerId = sourcePlayerId;



        BodyDef bdef = new BodyDef();
        bdef.type = BodyDef.BodyType.KinematicBody;
        bdef.bullet = true;
        bdef.position.set(fromX/GameConfig.PIXEL_PER_METER,fromY/GameConfig.PIXEL_PER_METER);
        Body body = physicsWorld.createBody(bdef);
        body.setUserData(id);

        CircleShape shape = new CircleShape();
        shape.setRadius(4f/GameConfig.PIXEL_PER_METER);

        FixtureDef fdef = new FixtureDef();
        fdef.shape =  shape;
        fdef.isSensor = true;

        fdef.filter.categoryBits = GameConfig.CAT_PROJECTILE;
        fdef.filter.maskBits = GameConfig.CAT_UNIT | GameConfig.CAT_STATIC;
        body.createFixture(fdef);
        shape.dispose();

        PhysicsBodyComponent bodyComp = ecsWorld.edit(id).create(PhysicsBodyComponent.class);
        bodyComp.body = body;
        bodyComp.radius = 4f / GameConfig.PIXEL_PER_METER;

        float dx = targetX - fromX;
        float dy = targetY - fromY;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len > 0.001f) {
            fromX += (dx / len) * 12f;
            fromY += (dy / len) * 12f;
        }

        if (len > 0.001f){
            Gdx.app.log("dx", ""+dx);
            Gdx.app.log("dy", ""+dy);
            float vx = (dx/len) * speedMps * GameConfig.PIXEL_PER_METER;
            float vy = (dy/len) * speedMps * GameConfig.PIXEL_PER_METER;
            body.setLinearVelocity(vx / GameConfig.PIXEL_PER_METER, vy / GameConfig.PIXEL_PER_METER);
            System.out.println(body.getLinearVelocity());
        }

        AnimationComponent anim = ecsWorld.edit(id).create(AnimationComponent.class);
        Texture tex = assets.getManager().get(type.texturePath, Texture.class);
        UnitAnimationDescriptor desc = UnitAnimationLoader.loadDescriptor(type.jsonPath);
        anim.animations.putAll(UnitAnimationLoader.build(tex, desc));
        anim.currentKey = "fly";

        ProjectileComponent proj = ecsWorld.edit(id).create(ProjectileComponent.class);
        proj.damage = damage;
        proj.sourceId = sourcePlayerId;
        proj.targetEntityId = targetEntityId;
        proj.speedMps = speedMps;

        HealthComponent hp = ecsWorld.edit(id).create(HealthComponent.class);
        hp.current = hp.max = 1f;

        return id;

    }

}
