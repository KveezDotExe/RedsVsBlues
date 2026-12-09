package com.kveez.game;

import com.artemis.ComponentMapper;
import com.artemis.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.QueryCallback;
import com.badlogic.gdx.utils.IntArray;
import com.kveez.game.components.SelectableComponent;
import com.kveez.game.components.SelectedComponent;
import com.kveez.game.faction.FactionService;

public class SelectionManager {

   private final World ecsWorld;
   private final com.badlogic.gdx.physics.box2d.World physicsWorld;
   private final ComponentMapper<SelectableComponent> mSelectable;
   private final ComponentMapper<SelectedComponent> mSelected;

   private final IntArray selected = new IntArray();
   private final IntArray tmpBuffer = new IntArray();
   private final IntArray tmpRaw = new IntArray();
   private final QueryCallback rawPickerCallback;

   private final QueryCallback collectCallback;

   private final FactionService faction;
   private final int localPlayer;


    public SelectionManager(World ecsWorld, com.badlogic.gdx.physics.box2d.World physicsWorld, FactionService faction, int localPlayerId) {
        this.ecsWorld = ecsWorld;
        this.physicsWorld = physicsWorld;
        this.mSelectable = ecsWorld.getMapper(SelectableComponent.class);
        this.mSelected = ecsWorld.getMapper(SelectedComponent.class);
        this.faction = faction;
        this.localPlayer = localPlayerId;
        collectCallback = (Fixture fixture) -> {

            Object ud = fixture.getBody().getUserData();
            if(ud instanceof Integer){
                int id = (Integer) ud;
                if (mSelectable.has(id) && !tmpBuffer.contains(id) && faction.getOwner(id) == localPlayerId){
                    tmpBuffer.add(id);
                }
            }
            return true;
        };
        this.rawPickerCallback = (Fixture fixture) ->{
            Object ud = fixture.getBody().getUserData();
            if (ud instanceof Integer){
                int id = (Integer) ud;
                if (!tmpRaw.contains(id)){
                    tmpRaw.add(id);
                }
            }
            return true;
        };
    }

    public void collectInAabb(float minX, float minY, float maxX, float maxY){

        tmpBuffer.clear();
        physicsWorld.QueryAABB(collectCallback, minX, minY, maxX, maxY);
        Gdx.app.log("Selection", "AABB [" + minX + "," + minY + "]..[" + maxX + "," + maxY
                + "] hits=" + tmpBuffer.size);

    }

    public void clearSelection(){
        Gdx.app.log("Selection", "clearSelection, was=" + selected.size);
        for (int i = 0; i < selected.size; i++) {
            int id = selected.get(i);
            if (ecsWorld.getEntityManager().isActive(id) && mSelected.has(id)){
                ecsWorld.edit(id).remove(SelectedComponent.class);
            }
        }
        selected.clear();
    }

    public void selectInAabb(float minX, float minY, float maxX, float maxY){
        clearSelection();
        collectInAabb(minX, minY, maxX, maxY);
        commitSelection();
    }

    public void selectAt(float wx, float wy){

        clearSelection();
        float r = 0.001f;
        collectInAabb(wx -r, wy - r, wx + r, wy + r);
        commitSelection();

    }

    public int pickAnyEntityAt(float x, float y){
        tmpRaw.clear();
        float r = 0.5f;
        physicsWorld.QueryAABB(rawPickerCallback, x - r, y - r, x + r, y + r);
        return tmpRaw.size > 0 ? tmpRaw.get(0) : -1;
    }

    public void commitSelection(){
        for (int i = 0;  i < tmpBuffer.size; i++){
            int id = tmpBuffer.get(i);
            selected.add(id);
            ecsWorld.edit(id).create(SelectedComponent.class);
        }
    }

    public IntArray getSelected(){return selected;}
    public int getSelectedCount(){return selected.size;}

}
