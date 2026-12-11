package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.World;
import com.artemis.utils.IntBag;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.kveez.game.GameConfig;
import com.kveez.game.components.AnimationComponent;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.components.ProjectileComponent;
import com.kveez.game.components.RotationComponent;


public class SpriteRenderSystem {
    private final ComponentMapper<AnimationComponent> mAnim;
    private final ComponentMapper<PhysicsBodyComponent> mBody;
    private final ComponentMapper<RotationComponent> mRot;
    private final ComponentMapper<ProjectileComponent> mProj;
    private final World ecsWorld;

    public SpriteRenderSystem(World ecsWorld) {
        this.ecsWorld = ecsWorld;
        this.mAnim = ecsWorld.getMapper(AnimationComponent.class);
        this.mBody = ecsWorld.getMapper(PhysicsBodyComponent.class);
        this.mRot  = ecsWorld.getMapper(RotationComponent.class);
        this.mProj = ecsWorld.getMapper(ProjectileComponent.class);
    }

    public void render(SpriteBatch batch) {
        IntBag entities = ecsWorld.getAspectSubscriptionManager().get(Aspect.all(AnimationComponent.class, PhysicsBodyComponent.class)).getEntities();

        int[] data = entities.getData();
        for (int i = 0; i < entities.size(); i++) {
            int id = data[i];
            AnimationComponent anim = mAnim.get(id);
            TextureRegion frame = anim.currentFrame;
            if (frame == null) continue;


            float px = mBody.get(id).body.getPosition().x * GameConfig.PIXEL_PER_METER;
            float py = mBody.get(id).body.getPosition().y * GameConfig.PIXEL_PER_METER;
            float w = frame.getRegionWidth();
            float h = frame.getRegionHeight();
            float degrees = 0f;
            if (mProj.has(id)){
                degrees = mRot.get(id).angle * MathUtils.radiansToDegrees + 90f;
            }

            batch.draw(frame,px - w / 2f,py - h / 2f,w / 2f,h / 2f, w, h,1f,1f,degrees); // rotation = 0
        }
    }
}
