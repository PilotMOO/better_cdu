package mod.pilot.better_cdu.example;

import mod.pilot.better_cdu.data.FoliageRuleset;
import mod.pilot.better_cdu.data.LiveFoliageArea;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * A simple goal to place foliage around the entity.
 * Make sure to update the area via {@link SimpleFoliageGoal#refreshArea(int, int, int, boolean, boolean, Level)}
 * if you wish to move the area; it does not automatically follow the entity unless you consistently update the area.
 * <p>(<b>NOTE!</b> refreshing the bounds CLEARS THE CACHE, so repeatably refreshing the area needlessly WILL impact performance and the effectiveness of this system!)</p>
 */
public class SimpleFoliageGoal extends Goal {
    /**The area object. All relevant variables are contained within this object, externally accessing and mutating this object is safe.*/
    public LiveFoliageArea area;
    /**A reference to the parent of the goal. {@code final} to prevent needless tampering.*/
    public final Entity owner;

    /**The one variable that is not managed by the {@link SimpleFoliageGoal#area}, manages how frequently the area ticks.*/
    public int delay;

    /**
     * Creates an instance of this goal with a sphere
     * @param e
     * @param delay
     * @param x
     * @param y
     * @param z
     * @param radius
     * @param chance
     * @param reeval
     * @return
     */
    public static SimpleFoliageGoal sphere(Entity e, FoliageRuleset ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval){
        return new SimpleFoliageGoal(e, ruleset, delay, x, y, z, radius, chance, reeval, true);
    }
    public static SimpleFoliageGoal sphere(Entity e, FoliageRuleset ruleset, int delay, int radius, double chance, int reeval){
        Vec3 pos = e.position();
        return new SimpleFoliageGoal(e, ruleset, delay, (int)pos.x, (int)pos.y, (int)pos.z, radius, chance, reeval, true);
    }
    public static SimpleFoliageGoal square(Entity e, FoliageRuleset ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval){
        return new SimpleFoliageGoal(e, ruleset, delay, x, y, z, radius, chance, reeval, false);
    }
    public static SimpleFoliageGoal square(Entity e, FoliageRuleset ruleset, int delay, int radius, double chance, int reeval){
        Vec3 pos = e.position();
        return new SimpleFoliageGoal(e, ruleset, delay, (int)pos.x, (int)pos.y, (int)pos.z, radius, chance, reeval, false);
    }
    public static SimpleFoliageGoal rectangle(Entity e, FoliageRuleset ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval){
        return new SimpleFoliageGoal(e, ruleset, delay, x, y, z, radius, chance, reeval, false);
    }
    public static SimpleFoliageGoal rectangle(Entity e, FoliageRuleset ruleset, int delay, int radiusX, int radiusY, int radiusZ, double chance, int reeval){
        Vec3 pos = e.position();
        return new SimpleFoliageGoal(e, ruleset, delay, (int)pos.x, (int)pos.y, (int)pos.z, radiusX, radiusY, radiusZ, chance, reeval);
    }

    private SimpleFoliageGoal(Entity e, FoliageRuleset ruleset, int delay, int x, int y, int z, int radius, double chance, int reeval, boolean sphere){
        owner = e;
        this.delay = delay;
        area = new LiveFoliageArea(e.level(), ruleset, x, y, z, radius, chance, reeval, sphere);
    }
    private SimpleFoliageGoal(Entity e, FoliageRuleset ruleset, int delay, int x, int y, int z, int radiusX, int radiusY, int radiusZ, double chance, int reeval){
        owner = e;
        this.delay = delay;
        area = new LiveFoliageArea(e.level(), ruleset, x, y, z, radiusX, radiusY, radiusZ, chance, reeval);
    }

    @Override
    public boolean canUse() {return owner.tickCount % delay == 0;}
    @Override public boolean requiresUpdateEveryTick() {return true;}

    @Override public void tick() {area.tick();}

    public void updateLevel(boolean replaceSeed){updateLevel(owner.level(), replaceSeed);}
    public void updateLevel(Level level, boolean replaceSeed){
        area.replaceLevel(level, replaceSeed);
    }

    public void refreshArea(boolean replaceSeed){
        refreshArea(area.level != owner.level(), replaceSeed);
    }
    public void refreshArea(boolean alsoRefreshLevel, boolean replaceSeed){
        Vec3 pos = owner.position();
        refreshArea((int)pos.x, (int)pos.y, (int)pos.z, alsoRefreshLevel, replaceSeed, owner.level());
    }
    public void refreshArea(int curX, int curY, int curZ, boolean alsoRefreshLevel, boolean replaceSeed, @Nullable Level level){
        if (area.x == curX && area.y == curY && area.z == curZ){
            if (alsoRefreshLevel) area.replaceLevel(level, replaceSeed);
        }
        else {
            if (area.sphere) area.adjustBounds(curX, curY, curZ, area.radiusX, true, alsoRefreshLevel, replaceSeed, level);
            else area.adjustBounds(curX, curY, curZ, area.radiusX, area.radiusY, area.radiusZ, alsoRefreshLevel, replaceSeed, level);
        }
    }
}
