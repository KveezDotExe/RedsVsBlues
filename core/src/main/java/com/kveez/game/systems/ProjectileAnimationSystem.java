package com.kveez.game.systems;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.systems.IteratingSystem;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kveez.game.components.AnimationComponent;
import com.kveez.game.components.ProjectileComponent;

public class ProjectileAnimationSystem  extends IteratingSystem {

    private ComponentMapper<AnimationComponent> mAnim;

    public ProjectileAnimationSystem(){
        super(Aspect.all(ProjectileComponent.class, AnimationComponent.class));
    }

    @Override
    protected void process(int entityId) {
        AnimationComponent anim = mAnim.get(entityId);
        Animation<TextureRegion> animation = anim.animations.get(anim.currentKey);
        if (animation != null){
            anim.stateTime += world.getDelta();
            anim.currentFrame = animation.getKeyFrame(anim.stateTime, true);
        }
    }
}
