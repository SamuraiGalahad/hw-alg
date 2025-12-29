package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    private int Y_MAX = 21;
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        for (List<Unit> row : unitsByRow) {
            HashSet<Integer> all_cells = new HashSet<>();

            for (int i = 0; i < Y_MAX; i++) {
                all_cells.add(i);
            }

            for (Unit unit: row) {
                if (unit.isAlive()) {
                    all_cells.remove(unit.getyCoordinate());
                }
            }

            for (Unit unit : row) {
                if (isLeftArmyTarget) {
                    if (all_cells.contains(unit.getyCoordinate() - 1)) {
                        result.add(unit);
                    }
                } else {
                    if (all_cells.contains(unit.getyCoordinate() + 1)) {
                        result.add(unit);
                    }
                }
            }
        }
        return result;
    }
}
