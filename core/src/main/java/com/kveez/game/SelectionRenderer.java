package com.kveez.game;

import com.artemis.Aspect;
import com.artemis.ComponentMapper;
import com.artemis.World;
import com.artemis.utils.IntBag;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.physics.box2d.Body;
import com.kveez.game.components.PhysicsBodyComponent;
import com.kveez.game.components.RotationComponent;
import com.kveez.game.components.SelectedComponent;


public class SelectionRenderer {
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final Matrix4 physicsMatrix;
    private final World ecsWorld;
    private final ComponentMapper<PhysicsBodyComponent> mBody;
    private ComponentMapper<RotationComponent> mRot;

    private final Matrix4 screenMatrix = new Matrix4();


    public SelectionRenderer(ShapeRenderer sr, OrthographicCamera camera,
                             Matrix4 physicsMatrix, World ecsWorld) {
        this.shapeRenderer = sr;
        this.camera = camera;
        this.physicsMatrix = physicsMatrix;
        this.ecsWorld = ecsWorld;
        this.mBody = ecsWorld.getMapper(PhysicsBodyComponent.class);
        this.mRot = ecsWorld.getMapper(RotationComponent.class);
    }

    public void updateScreenMatrix(int w, int h) {
        screenMatrix.setToOrtho2D(0, 0, w, h);
    }

    public void render(SelectionInput input) {

        IntBag selected = ecsWorld.getAspectSubscriptionManager()
            .get(Aspect.all(SelectedComponent.class, PhysicsBodyComponent.class))
            .getEntities();

        if (selected.size() > 0) {
            shapeRenderer.setProjectionMatrix(physicsMatrix);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.LIME);
            int[] data = selected.getData();
            for (int i = 0; i < selected.size(); i++) {
                int id = data[i];
                Body body = mBody.get(id).body;
                float r = mBody.get(id).radius;
                float cx = body.getPosition().x;
                float cy = body.getPosition().y;

                shapeRenderer.circle(cx,cy,16/GameConfig.PIXEL_PER_METER);

                RotationComponent rot = mRot.get(id);

                if (rot != null){
                    float len = r * 1.6f;
                    float ex = cx + (float) Math.cos(rot.angle) * len;
                    float ey = cy + (float) Math.sin(rot.angle) * len;
                    shapeRenderer.line(cx,cy,ex,ey);
                }
            }
            shapeRenderer.end();
        }


        if (input.isDragging()) {
            shapeRenderer.setProjectionMatrix(screenMatrix);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.WHITE);
            int x1 = Math.min(input.getDragStartX(), input.getDragCurrentX());
            int x2 = Math.max(input.getDragStartX(), input.getDragCurrentX());
            int y1 = Math.min(input.getDragStartY(), input.getDragCurrentY());
            int y2 = Math.max(input.getDragStartY(), input.getDragCurrentY());
            int screenH = Gdx.graphics.getHeight();
            shapeRenderer.rect(x1, screenH - y2, x2 - x1, y2 - y1);
            shapeRenderer.end();
        }
    }
}
