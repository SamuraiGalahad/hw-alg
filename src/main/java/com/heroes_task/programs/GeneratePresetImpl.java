package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private int MAX_UNITS = 11;
    private int MAX_CELLS = 63;

    private Coordinate getCoordFromIndex(int index) {
        return new Coordinate(index % 3, index / 3);
    }
    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        unitList.sort((u1, u2) -> {
            var eff1 = (double) u1.getBaseAttack() / u1.getCost();
            var eff2 = (double) u2.getBaseAttack() / u2.getCost();

            if (Double.compare(eff2, eff1) != 0) {
                return Double.compare(eff2, eff1);
            }

            var hpEff1 = (double) u1.getHealth() / u1.getCost();
            var hpEff2 = (double) u2.getHealth() / u2.getCost();

            return Double.compare(hpEff2, hpEff1);
        });

        int currentCost = 0;

        List<Integer> data = new ArrayList<>();

        for (int i = 0; i < MAX_CELLS; i++) {
            data.add(i);
        }

        Collections.shuffle(data);

        int unit_index = 0;

        List<Unit> unitsResult = new ArrayList<Unit>();

        for (Unit unit : unitList) {
            System.out.println("" + unit.getBaseAttack() + " " + unit.getHealth() + " " + unit.getCost());
            if (currentCost + unit.getCost() > maxPoints) {
                break;
            }
            for (int i = 0; i < MAX_UNITS; i++) {
                if (currentCost + unit.getCost() > maxPoints) {
                    break;
                }
                String unitName = unit.getName() + " " + (i + 1);
                System.out.println(unitName + " " + unit.getUnitType());
                Coordinate coordinate = getCoordFromIndex(data.get(unit_index));
                Unit newUnit = new Unit(
                        unitName,
                        unit.getUnitType(),
                        unit.getHealth(),
                        unit.getBaseAttack(),
                        unit.getCost(),
                        unit.getAttackType(),
                        unit.getAttackBonuses(),
                        unit.getDefenceBonuses(),
                        coordinate.getX(),
                        coordinate.getY()
                );
                currentCost += unit.getCost();
                unitsResult.add(newUnit);
                unit_index++;
            }
        }
        return new Army(unitsResult);
    }
}