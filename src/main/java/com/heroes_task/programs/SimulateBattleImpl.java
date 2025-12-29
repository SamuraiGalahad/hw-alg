package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {

        List<Unit> sortedPlayerArmy = new ArrayList<>(playerArmy.getUnits());

        List<Unit> sortedComputerArmy = new ArrayList<>(computerArmy.getUnits());

        int maxI = sortedPlayerArmy.size();
        int maxJ = sortedComputerArmy.size();

        sortedPlayerArmy.sort((u1,u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));
        sortedComputerArmy.sort((u1,u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));

        while (true) {
            List<Unit> aliveUnits = new ArrayList<>();

            boolean isPlayer = true;
            boolean finishPlayer = false;
            boolean finishComputer = false;
            boolean playerAlive = false;
            boolean computerAlive = false;

            int i = 0;
            int j = 0;

            while (i < maxI || j < maxJ) {
                if (isPlayer && !finishPlayer) {
                    if (sortedPlayerArmy.get(i).isAlive()) {
                        aliveUnits.add(sortedPlayerArmy.get(i));
                        isPlayer = false;
                        playerAlive = true;
                    }
                    i++;
                    if (i >= maxI) {
                        finishPlayer = true;
                    }
                } else if (!isPlayer && !finishComputer) {
                    if (sortedComputerArmy.get(j).isAlive()) {
                        aliveUnits.add(sortedComputerArmy.get(j));
                        isPlayer = true;
                        computerAlive = true;
                    }
                    j++;
                    if (j >= maxJ) {
                        finishComputer = true;
                    }
                } else {
                    if (finishPlayer) {
                        isPlayer = false;
                    }
                    if (finishComputer) {
                        isPlayer = true;
                    }
                }
            }

            if (!playerAlive || !computerAlive) {
                break;
            }

            for (Unit unit : aliveUnits) {
                if (!unit.isAlive()) {
                    continue;
                }

                Unit target = unit.getProgram().attack();
                printBattleLog.printBattleLog(unit,target);
            }
        }
    }
}