package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.artemis.utils.IntBag;
import com.badlogic.gdx.physics.box2d.World;
import com.kveez.game.components.AttackTargetComponent;
import com.kveez.game.components.HealthComponent;
import com.kveez.game.components.PhysicsBodyComponent;

public class DeathSystem extends IteratingSystem {

    private ComponentMapper<HealthComponent> mHealth;
    private ComponentMapper<PhysicsBodyComponent> mBody;
    private ComponentMapper<AttackTargetComponent> mTarget;

    private final World physicsWorld;

    public DeathSystem(World physicsWorld) {
        super(Aspect.all(HealthComponent.class));
        this.physicsWorld = physicsWorld;
    }

    @Override
    protected void process(int entityId) {
        HealthComponent health = mHealth.get(entityId);
        if (health.isDead || health.current > 0){
            return;
        }
        health.isDead = true;

        IntBag attackers = world.getAspectSubscriptionManager().get(Aspect.all(AttackTargetComponent.class)).getEntities();

        int[] data = attackers.getData();

        for (int i = attackers.size() - 1; i > 0; i--){

            int attackerId = data[i];

            AttackTargetComponent t = mTarget.get(entityId);

            if (t != null && t.targetEntityId == entityId){
                world.edit(attackerId).remove(AttackTargetComponent.class);
            }

        }

        PhysicsBodyComponent bodyComp = mBody.get(entityId);
        if (bodyComp != null && bodyComp.body != null){
            physicsWorld.destroyBody(bodyComp.body);
        }

        world.delete(entityId);
    }
}
