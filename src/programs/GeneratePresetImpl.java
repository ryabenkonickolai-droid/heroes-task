package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int COLUMNS = 3;
    private static final int HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>(unitList);
        types.sort(Comparator.comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                .thenComparingDouble(u -> (double) u.getHealth() / u.getCost())
                .thenComparingInt(Unit::getCost)
                .reversed());

        Army army = new Army();
        List<Unit> units = army.getUnits();
        for (Unit type : types) {
            int remaining = maxPoints - army.getPoints();
            int count = Math.min(TYPE_LIMIT, remaining / type.getCost());
            for (int i = 1; i <= count; i++) {
                int x = COLUMNS - 1 - units.size() / HEIGHT;
                int y = units.size() % HEIGHT;
                units.add(new Unit(type.getUnitType() + " " + i, type.getUnitType(),
                        type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                        type.getAttackBonuses(), type.getDefenceBonuses(), x, y));
                army.setPoints(army.getPoints() + type.getCost());
                if (units.size() == COLUMNS * HEIGHT || army.getPoints() == maxPoints) {
                    return army;
                }
            }
        }
        return army;
    }
}
