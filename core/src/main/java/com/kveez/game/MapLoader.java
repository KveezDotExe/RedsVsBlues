package com.kveez.game;

import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.*;

public class MapLoader {

    private final World physicsWorld;
    private final TiledMap map;
    public float spawnX, spawnY; // <---  this is for debugging purposes, it will be removed later >:(
    private final float mapHeight;
    public MapLoader (World physicsWorld, TiledMap map){

        this.physicsWorld = physicsWorld;
        this.map = map;
        int tilesHigh  = map.getProperties().get("height",     Integer.class);
        int tileHeight = map.getProperties().get("tileheight", Integer.class);
        this.mapHeight = (float) tilesHigh * tileHeight;

    }

    public void load(){
        //spawn points

        map.getLayers().get("spawn").getObjects().forEach((mapObject)->{

            spawnX = mapObject.getProperties().get("x", Float.class); //don't divide by PPM now, because coordinates will be divided later in UnitFactory.
            spawnY = mapObject.getProperties().get("y", Float.class);

        });
        //static objects with collision
        map.getLayers().get("collision").getObjects().forEach((mapObject -> {

            float x,y,width,height;
            Rectangle rect = ((RectangleMapObject) mapObject).getRectangle();
            x = (rect.x + rect.width/2f)/GameConfig.PIXEL_PER_METER;
            y = (rect.y + rect.height/2f)/GameConfig.PIXEL_PER_METER;
            width = (rect.width/2f)/GameConfig.PIXEL_PER_METER;
            height = (rect.height/2f)/GameConfig.PIXEL_PER_METER;
            createStaticRectBody(x,y,width,height);

        }));

    }

    private void createStaticRectBody(float x, float y, float width, float height){

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(x,y);
        Body body = physicsWorld.createBody(bodyDef);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(width,height);
        body.createFixture(shape,0f);
        shape.dispose();


    }
}
