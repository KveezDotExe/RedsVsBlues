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
import com.kveez.game.components.SelectedComponent;


public class SelectionRenderer {
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final Matrix4 physicsMatrix;
    private final World ecsWorld;
    private final ComponentMapper<PhysicsBodyComponent> mBody;

    private final Matrix4 screenMatrix = new Matrix4();

    public SelectionRenderer(ShapeRenderer sr, OrthographicCamera camera,
                             Matrix4 physicsMatrix, World ecsWorld) {
        this.shapeRenderer = sr;
        this.camera = camera;
        this.physicsMatrix = physicsMatrix;
        this.ecsWorld = ecsWorld;
        this.mBody = ecsWorld.getMapper(PhysicsBodyComponent.class);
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
            float half = 16f / GameConfig.PIXEL_PER_METER;
            for (int i = 0; i < selected.size(); i++) {
                Body body = mBody.get(data[i]).body;
                shapeRenderer.rect(
                    body.getPosition().x - half,
                    body.getPosition().y - half,
                    half * 2, half * 2);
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
