package com.kveez.game.systems;

import com.artemis.BaseSystem;
import com.artemis.ComponentMapper;
import com.badlogic.gdx.Gdx;
import com.kveez.game.components.HealthComponent;
import com.kveez.game.components.ProjectileComponent;
import com.kveez.game.faction.FactionService;
import com.kveez.game.physics.ProjectileContactListener.HitEvent;

import java.util.ArrayDeque;


public class ProjectileHitSystem extends BaseSystem {

    private final ArrayDeque<HitEvent> queue;
    private final FactionService factions;

    private ComponentMapper<ProjectileComponent> mProj;
    private ComponentMapper<HealthComponent> mHp;

    public ProjectileHitSystem(ArrayDeque<HitEvent> queue, FactionService factions) {

        this.queue = queue;
        this.factions = factions;
    }

    @Override
    protected void processSystem() {

        HitEvent e;

        while ((e = queue.poll()) != null){

            if (!world.getEntityManager().isActive(e.projectileId)) continue;
            ProjectileComponent p = mProj.get(e.projectileId);
            if (p == null || p.hasHit) continue;
            System.out.println(e.projectileId+"id");
            System.out.println(e.hitEntityId +"id");
            if (factions.isFriendly(e.projectileId, e.hitEntityId)) continue;
            p.hasHit = true;

            if (e.hitEntityId >= 0 && world.getEntityManager().isActive(e.hitEntityId)){

                if (factions.isHostileOrNeutral(e.projectileId, e.hitEntityId)){
                    HealthComponent targetHp = mHp.get(e.hitEntityId);
                    if (targetHp != null && !targetHp.isDead){
                        targetHp.current -= p.damage;
                        System.out.println("HIT!!!");
                        System.out.println("HP "+ targetHp.current);
                    }
                }
            }

            HealthComponent pHp = mHp.get(e.projectileId);
            if (pHp != null){
                pHp.current = 0;
            }
        }


    }
}
