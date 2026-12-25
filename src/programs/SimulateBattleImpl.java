package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private static final Comparator<Unit> BY_ATTACK = Comparator.comparingInt(Unit::getBaseAttack).reversed();
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> players = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computers = new ArrayList<>(computerArmy.getUnits());

        while (true) {
            players.removeIf(unit -> !unit.isAlive());
            computers.removeIf(unit -> !unit.isAlive());
            int playerCount = players.size();
            int computerCount = computers.size();
            if (playerCount == 0 || computerCount == 0) {
                return;
            }

            players.sort(BY_ATTACK);
            computers.sort(BY_ATTACK);
            Iterator<Unit> playerTurns = players.iterator();
            Iterator<Unit> computerTurns = computers.iterator();
            boolean playerTurn = true;
            boolean attacked = false;

            while (playerCount > 0 && computerCount > 0) {
                Unit unit = nextAlive(playerTurn ? playerTurns : computerTurns);
                if (unit == null) {
                    playerTurn = !playerTurn;
                    unit = nextAlive(playerTurn ? playerTurns : computerTurns);
                    if (unit == null) {
                        break;
                    }
                }

                Unit target = unit.getProgram().attack();
                printBattleLog.printBattleLog(unit, target);
                if (target != null && target != unit) {
                    attacked = true;
                    if (!target.isAlive()) {
                        if (playerTurn) {
                            computerCount--;
                        } else {
                            playerCount--;
                        }
                    }
                }
                if (!unit.isAlive()) {
                    if (playerTurn) {
                        playerCount--;
                    } else {
                        computerCount--;
                    }
                }
                playerTurn = !playerTurn;
            }
            if (!attacked) {
                return;
            }
        }
    }

    private Unit nextAlive(Iterator<Unit> turns) {
        while (turns.hasNext()) {
            Unit unit = turns.next();
            if (unit.isAlive()) {
                return unit;
            }
        }
        return null;
    }
}
