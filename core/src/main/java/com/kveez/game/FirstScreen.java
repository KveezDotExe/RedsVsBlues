package com.kveez.game;

import com.artemis.World;
import com.artemis.WorldConfiguration;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    private final Main game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer sr;

    //ECS
    private World ecsWorld;

    //physics
    private com.badlogic.gdx.physics.box2d.World physicsWorld;
    private Box2DDebugRenderer box2dDebug;

    //camera
    private CameraController cameraController;

    public FirstScreen (Main game){
        this.game = game;
        Box2D.init();
    }
    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(GameConfig.VIRTUAL_WIDTH,GameConfig.VIRTUAL_HEIGHT, camera);
        sr = new ShapeRenderer();
        physicsWorld = new com.badlogic.gdx.physics.box2d.World(new Vector2(0,0), true);
        box2dDebug = new Box2DDebugRenderer();
        cameraController = new CameraController(camera, viewport, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        //Artemis ECS initialization
        WorldConfiguration config = new WorldConfiguration();
        ecsWorld = new World(config);
        // InputMultiplexer: сначала UI (Stage), потом игровой мир
        InputMultiplexer inputMultiplexer = new InputMultiplexer();
        // inputMultiplexer.addProcessor(uiStage); // Добавим, когда будет HUD
        inputMultiplexer.addProcessor(cameraController);
        Gdx.input.setInputProcessor(inputMultiplexer);
    }

    @Override
    public void render(float delta) {

        float clampedDelta = Math.min(delta, 1/30f);

        cameraController.update(clampedDelta);
        viewport.apply();

        //update ECS logic
        ecsWorld.setDelta(clampedDelta);
        ecsWorld.process();

        //box2d physics step
        physicsWorld.step(1f/60f,6,2);

        //screen cleaning
        Gdx.gl.glClearColor(0.1f,0.1f,0.1f,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        //render here coming soon...

        // shapeRenderer.setProjectionMatrix(camera.combined);

        // 5. Дебаг-рендер физики (показывает коллайдеры)
        box2dDebug.render(physicsWorld, camera.combined);

    }

    @Override
    public void resize(int width, int height) {

        viewport.update(width, height, true);

    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {
        sr.dispose();
        physicsWorld.dispose();
        box2dDebug.dispose();
        ecsWorld.dispose();
    }
}
