package com.kveez.game.faction;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ObjectMap;
import com.kveez.game.Relation;

public class PlayerRegistry {

    private final ObjectMap<Integer, Player> players = new ObjectMap<>();
    private final ObjectMap<Integer, ObjectMap<Integer, Relation>> teamRelations = new ObjectMap<>();

    public void addPlayer(Player p){
        players.put(p.id, p);
        ensureTeam(p.teamId);
    }

    public Player getPlayer(int id){

        Player p = players.get(id);
        if (p == null){
            Gdx.app.error("PlayerRegistry", "Unknown player id: " + id
                + " registered: " + players.keys().toArray());
            throw new IllegalArgumentException("Unknown player id: "+id);
        }
        return p;
    }

    private void ensureTeam(int teamId){
        if (!teamRelations.containsKey(teamId)){
            teamRelations.put(teamId,new ObjectMap<>());
            teamRelations.get(teamId).put(teamId, Relation.ALLY);
        }
    }

    public void setRelation(int teamA, int teamB, Relation relation){
        ensureTeam(teamA);
        ensureTeam(teamB);
        teamRelations.get(teamA).put(teamB, relation);
        teamRelations.get(teamB).put(teamA, relation);
    }

    public Relation getTeamRelation(int teamA, int teamB){
        if (teamA == teamB) return Relation.ALLY;
        ObjectMap<Integer, Relation> row = teamRelations.get(teamA);
        Relation r = row.get(teamB);
        return r != null ? r : Relation.NEUTRAL; //neutral by default
    }

    public Relation getPlayerRelation(int playerA, int playerB){
        if (playerA == playerB) return Relation.SELF;
        Player a = getPlayer(playerA);

        Player b = getPlayer(playerB);

        return getTeamRelation(a.teamId, b.teamId);
    }

    public ObjectMap<Integer, Player> getPlayers(){
        return players;
    }
}
