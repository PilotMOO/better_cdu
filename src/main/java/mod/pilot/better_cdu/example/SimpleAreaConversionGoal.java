package mod.pilot.better_cdu.example;

import mod.pilot.better_cdu.data.ConversionRuleset;
import mod.pilot.better_cdu.data.LiveConversionArea;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class SimpleAreaConversionGoal extends Goal {
    public LiveConversionArea area;
    public final Entity owner;

    public int delay;

    public static SimpleAreaConversionGoal sphere(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval){
        return new SimpleAreaConversionGoal(e, ruleset, delay, x, y, z, radius, chance, reeval, true);
    }
    public static SimpleAreaConversionGoal sphere(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int radius, double chance, int reeval){
        Vec3 pos = e.position();
        return new SimpleAreaConversionGoal(e, ruleset, delay, (int)pos.x, (int)pos.y, (int)pos.z, radius, chance, reeval, true);
    }
    public static SimpleAreaConversionGoal square(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval){
        return new SimpleAreaConversionGoal(e, ruleset, delay, x, y, z, radius, chance, reeval, false);
    }
    public static SimpleAreaConversionGoal square(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int radius, double chance, int reeval){
        Vec3 pos = e.position();
        return new SimpleAreaConversionGoal(e, ruleset, delay, (int)pos.x, (int)pos.y, (int)pos.z, radius, chance, reeval, false);
    }
    public static SimpleAreaConversionGoal rectangle(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval){
        return new SimpleAreaConversionGoal(e, ruleset, delay, x, y, z, radius, chance, reeval, false);
    }
    public static SimpleAreaConversionGoal rectangle(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int radiusX, int radiusY, int radiusZ, double chance, int reeval){
        Vec3 pos = e.position();
        return new SimpleAreaConversionGoal(e, ruleset, delay, (int)pos.x, (int)pos.y, (int)pos.z, radiusX, radiusY, radiusZ, chance, reeval);
    }

    private SimpleAreaConversionGoal(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval, boolean sphere){
        owner = e;
        this.delay = delay;
        area = new LiveConversionArea(e.level(), ruleset, x, y, z, radius, chance, reeval, sphere);
    }
    private SimpleAreaConversionGoal(Entity e, ConversionRuleset.LooseReference ruleset, int delay, int x, int y, int z, int radiusX, int radiusY, int radiusZ, double chance, int reeval){
        owner = e;
        this.delay = delay;
        area = new LiveConversionArea(e.level(), ruleset, x, y, z, radiusX, radiusY, radiusZ, chance, reeval);
    }

    @Override
    public boolean canUse() {return owner.tickCount % delay == 0;}
    @Override public boolean requiresUpdateEveryTick() {return true;}

    @Override
    public void tick() {
        System.out.println("wahohhh");
        area.tick();
    }

    public void updateLevel(){updateLevel(owner.level());}
    public void updateLevel(Level level){
        area.replaceLevel(level);
    }

    public void refreshArea(){
        refreshArea(area.level != owner.level());
    }
    public void refreshArea(boolean alsoRefreshLevel){
        Vec3 pos = owner.position();
        refreshArea((int)pos.x, (int)pos.y, (int)pos.z, alsoRefreshLevel, owner.level());
    }
    public void refreshArea(int curX, int curY, int curZ, boolean alsoRefreshLevel, @Nullable Level level){
        if (area.x == curX && area.y == curY && area.z == curZ){
            if (alsoRefreshLevel) area.replaceLevel(level);
        }
        else {
            if (area.sphere) area.adjustBounds(curX, curY, curZ, area.radiusX, true, alsoRefreshLevel, level);
            else area.adjustBounds(curX, curY, curZ, area.radiusX, area.radiusY, area.radiusZ, alsoRefreshLevel, level);
        }
    }
}
