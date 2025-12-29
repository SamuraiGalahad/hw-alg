package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {
    @Test
    void shouldFindStraightShortestPath() {
        Unit attackUnit = new Unit("", "a", 10, 10, 10, "a", new HashMap<String,Double>(), new HashMap<String,Double>(), 1, 2);
        Unit targetUnit = new Unit("", "b", 10, 10, 10, "a", new HashMap<String,Double>(), new HashMap<String,Double>(), 1, 0);

        List<Unit> units = List.of(
                attackUnit,
                targetUnit
        );

        UnitTargetPathFinderImpl pathFinder = new UnitTargetPathFinderImpl();

        List<Edge> path = pathFinder.getTargetPath(
                attackUnit,
                targetUnit,
                units
        );


        assertEquals(3, path.size());
    }
}