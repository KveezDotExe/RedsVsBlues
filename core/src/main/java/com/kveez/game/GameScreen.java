package com.kveez.game;

import com.artemis.World;
import com.artemis.WorldConfiguration;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;

import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.kveez.game.command.CommandQueue;
import com.kveez.game.faction.FactionService;
import com.kveez.game.faction.Player;
import com.kveez.game.faction.PlayerRegistry;
import com.kveez.game.physics.ProjectileContactListener;
import com.kveez.game.physics.ProjectileContactListener.HitEvent;
import com.kveez.game.systems.*;
import com.kveez.game.units.UnitType;

import java.util.ArrayDeque;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen implements Screen {
    private final Main game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer sr;

    private CommandQueue commandQueue;
    private SelectionManager selectionManager;
    private SelectionInput selectionInput;
    private SelectionRenderer selectionRenderer;
    private SpriteRenderSystem spriteRenderSystem;

    private PlayerRegistry playerRegistry;
    private FactionService factionService;

    private int localPlayerId = 0;


    //ECS
    private World ecsWorld;

    //physics
    private com.badlogic.gdx.physics.box2d.World physicsWorld;
    private Box2DDebugRenderer box2dDebug;

    //camera
    private CameraController cameraController;
    private final Matrix4 physicsMatrix = new Matrix4();

    private final InputMultiplexer inputMultiplexer;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private SpriteBatch spriteBatch;

    public GameScreen(Main game){
        this.game = game;
        Box2D.init();

        camera = new OrthographicCamera();
        viewport = new ExtendViewport(GameConfig.VIRTUAL_WIDTH,GameConfig.VIRTUAL_HEIGHT, camera);
        sr = new ShapeRenderer();
        physicsWorld = new com.badlogic.gdx.physics.box2d.World(new Vector2(0,0), true);
        box2dDebug = new Box2DDebugRenderer();
        cameraController = new CameraController(camera, viewport, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        //player registration
        playerRegistry = new PlayerRegistry();
        playerRegistry.addPlayer(new Player(0,0,"Player", true)); //localPlayer
        playerRegistry.addPlayer(new Player(100,100,"Neutral Hostile", false));
        playerRegistry.addPlayer(new Player(101,101,"Neutral Passive", false));
        playerRegistry.addPlayer(new Player(102,102,"Neutral Passive", false));
        playerRegistry.addPlayer(new Player(103,103,"Neutral Passive", false));
        playerRegistry.addPlayer(new Player(104,104,"Neutral Passive", false));
        playerRegistry.addPlayer(new Player(105,105,"Neutral Passive", false));


        playerRegistry.setRelation(0,100, Relation.ENEMY);
        playerRegistry.setRelation(0, 105, Relation.ENEMY);
        playerRegistry.setRelation(100,101,Relation.ENEMY);
        playerRegistry.setRelation(101,102,Relation.ENEMY);
        playerRegistry.setRelation(102,103,Relation.ENEMY);
        playerRegistry.setRelation(103,104,Relation.ENEMY);
        playerRegistry.setRelation(104,105,Relation.ENEMY);

        //Artemis ECS initialization

        factionService = new FactionService(playerRegistry);
        ProjectileFactory projectileFactory = new ProjectileFactory(physicsWorld, game.assets);

        ArrayDeque<HitEvent> hitQueue = new ArrayDeque<>();

        WorldConfiguration config = new WorldConfiguration();
        config.setSystem(new AggroSystem(physicsWorld, factionService));
        config.setSystem(new MoveToSystem());
        config.setSystem(new AttackSystem(factionService, projectileFactory));
        config.setSystem(new ProjectileSystem());
        config.setSystem(new MovementSystem());
        config.setSystem(new RotationSystem());
        config.setSystem(new DirectionSystem());
        config.setSystem(new ProjectileAnimationSystem());
        config.setSystem(new ProjectileHitSystem(hitQueue,factionService));
        config.setSystem(new AnimationSystem());
        config.setSystem(new PhysicsSyncSystem());
        config.setSystem(new DeathSystem(physicsWorld));

        ecsWorld = new World(config);
        factionService.bindWorld(ecsWorld);
        projectileFactory.bindWorld(ecsWorld);

        //contact listener
        ProjectileContactListener listener = new ProjectileContactListener(ecsWorld, hitQueue);
        physicsWorld.setContactListener(listener);


        commandQueue = new CommandQueue();
        selectionManager = new SelectionManager(ecsWorld, physicsWorld, factionService, localPlayerId);
        selectionInput = new SelectionInput(selectionManager, viewport, camera, commandQueue, factionService);
        selectionRenderer = new SelectionRenderer(sr,camera, physicsMatrix, ecsWorld);

        //init factory

        UnitFactory unitFactory = new UnitFactory(ecsWorld, physicsWorld, game.assets);

        //map

        map = game.assets.getMap();
        mapRenderer = new OrthogonalTiledMapRenderer(map, 1f);
        MapLoader mapLoader = new MapLoader(physicsWorld,map);
        mapLoader.load();

        //render
        spriteBatch = new SpriteBatch();
        spriteRenderSystem = new SpriteRenderSystem(ecsWorld);

        //spawn test unit

        unitFactory.createUnit(UnitType.BOWMAN, mapLoader.spawnX, mapLoader.spawnY, localPlayerId);
        unitFactory.createUnit(UnitType.BOWMAN, mapLoader.spawnX+32, mapLoader.spawnY, localPlayerId);
        unitFactory.createUnit(UnitType.BOWMAN, mapLoader.spawnX+64, mapLoader.spawnY, localPlayerId);
        unitFactory.createUnit(UnitType.BOWMAN, mapLoader.spawnX+96, mapLoader.spawnY, localPlayerId);
        unitFactory.createUnit(UnitType.BOWMAN, mapLoader.spawnX+128, mapLoader.spawnY, localPlayerId);
        unitFactory.createUnit(UnitType.WORKER, mapLoader.spawnX+140, mapLoader.spawnY, localPlayerId);
        unitFactory.createUnit(UnitType.SOLDIER, mapLoader.spawnX+190, mapLoader.spawnY, localPlayerId);
        unitFactory.createUnit(UnitType.BOWMAN, mapLoader.spawnX+72, mapLoader.spawnY+180, 105, false);
        camera.position.set(mapLoader.spawnX,mapLoader.spawnY, 0);



        inputMultiplexer = new InputMultiplexer();
        // inputMultiplexer.addProcessor(uiStage);
        inputMultiplexer.addProcessor(selectionInput);
        inputMultiplexer.addProcessor(cameraController);
    }
    @Override
    public void show() {

        Gdx.input.setInputProcessor(inputMultiplexer);
    }

    @Override
    public void render(float delta) {

        float clampedDelta = Math.min(delta, 1/30f);

        cameraController.update(clampedDelta);
        viewport.apply();

        //update ECS logic
        commandQueue.process(ecsWorld);
        ecsWorld.setDelta(clampedDelta);
        ecsWorld.process();

        //box2d physics step
        physicsWorld.step(1f/60f,6,2);



        //screen cleaning
        Gdx.gl.glClearColor(0.1f,0.1f,0.1f,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        //render here coming soon...

        mapRenderer.setView(camera);
        mapRenderer.render();

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        spriteRenderSystem.render(spriteBatch);
        spriteBatch.end();

        // shapeRenderer.setProjectionMatrix(camera.combined);

       //debug
        physicsMatrix.set(camera.combined);
        physicsMatrix.scale(GameConfig.PIXEL_PER_METER, GameConfig.PIXEL_PER_METER, 1f);
        box2dDebug.render(physicsWorld, physicsMatrix);
        selectionRenderer.render(selectionInput);

    }

    @Override
    public void resize(int width, int height) {

        viewport.update(width, height, false);
        selectionRenderer.updateScreenMatrix(width, height);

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
