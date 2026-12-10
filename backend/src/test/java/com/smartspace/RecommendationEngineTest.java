package com.smartspace;
import com.smartspace.engine.RecommendationEngine;import com.smartspace.entity.Room;import org.junit.jupiter.api.Test;import java.util.*;import static org.junit.jupiter.api.Assertions.*;
class RecommendationEngineTest {
 @Test void maintenanceRiskUsesThresholds(){assertEquals("LOW",RecommendationEngine.maintenanceRisk(0,120,0,0));assertEquals("HIGH",RecommendationEngine.maintenanceRisk(8,1,4,1000));}
 @Test void recommendationReturnsAtMostThreeRoomsWithCapacity(){var rooms=new ArrayList<Room>();for(int i=0;i<5;i++){var r=new Room();r.setName("R"+i);r.setType("CLASSROOM");r.setCapacity(30+i*10);r.setStatus("AVAILABLE");r.setFeatures(new String[]{"PROJECTOR"});rooms.add(r);}var ranked=new RecommendationEngine().rank(rooms,25,Set.of("PROJECTOR"));assertEquals(3,ranked.size());assertTrue(ranked.stream().allMatch(x->x.room().getCapacity()>=25));}
}
