package mod.pilot.better_cdu.data;

import mod.pilot.better_cdu.Better_cdu;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Random;

public class FoliageRuleset {
    public static int FOLIAGE_DENSITY;
    private static final long MASK = 2097151;
    public static boolean checkFoliageSeed(int x, int y, int z, long seed){
        long and = (x & MASK) << 42 | (z & MASK) << 21 | (y & MASK);
        System.out.println("and is " + and + ", binary[" + Better_cdu.parseLongToBinary(and, true));
        System.out.println("seed and, " + (seed & and) + ", binary["
                + Better_cdu.parseLongToBinary((seed & and), true));
        long val = (seed & and) % 101;
        System.out.println("round 101: " + val + ", foliage dense: " + FOLIAGE_DENSITY);
        return (seed & and) % 101 < FOLIAGE_DENSITY;
    }

    public static final int
            NATIVE_GROUND_STATES = 2,
            NATIVE_WALL_STATES = 1,
            NATIVE_CEILING_STATES = 1,
            NATIVE_WATER_GROUND_STATES = 2,
            NATIVE_WATER_WALL_STATES = 1,
            NATIVE_WATER_CEILING_STATES = 1;

    public static final FoliageRuleset DEFAULT_FOLIAGE = new FoliageRuleset(
            NATIVE_GROUND_STATES, NATIVE_WALL_STATES, NATIVE_CEILING_STATES,
            NATIVE_WATER_GROUND_STATES, NATIVE_WATER_WALL_STATES, NATIVE_WATER_CEILING_STATES
    );

    public FoliageRuleset(int initGround, int initWall, int initCeiling,
                          int initWaterGround, int initWaterWall, int initWaterCeiling){
        GROUND_STATES = new WeightedBlockStateRandomizer(initGround);
        WALL_STATES = new WeightedBlockStateRandomizer(initWall);
        CEILING_STATES = new WeightedBlockStateRandomizer(initCeiling);
        WATER_GROUND_STATES = new WeightedBlockStateRandomizer(initWaterGround);
        WATER_WALL_STATES = new WeightedBlockStateRandomizer(initWaterWall);
        WATER_CEILING_STATES = new WeightedBlockStateRandomizer(initWaterCeiling);
    }

    public final WeightedBlockStateRandomizer GROUND_STATES, WALL_STATES, CEILING_STATES;
    public final WeightedBlockStateRandomizer WATER_GROUND_STATES, WATER_WALL_STATES, WATER_CEILING_STATES;
    public WeightedBlockStateRandomizer byDirectionAndWater(Direction supportingFace, boolean wet){
        return switch (supportingFace){
            case UP -> wet ? WATER_GROUND_STATES : GROUND_STATES;
            case DOWN -> wet ? WATER_CEILING_STATES : CEILING_STATES;
            default -> wet ? WATER_WALL_STATES : WALL_STATES;
        };
    }

    public static class WeightedBlockStateRandomizer{
        public static Random random = new Random();

        public WeightedBlockStateRandomizer(int initCapacity){
            values = new BlockState[initCapacity];
            weights = new int[initCapacity];
        }

        public BlockState[] values;
        public int[] weights;
        public int cumulativeWeight = 1;
        public int cursor = 0;

        public BlockState getRandom(){
            if (cursor <= 0) return null;
            int seed = random.nextInt(cumulativeWeight + 1);
            for (int i = 0; i < cursor; i++){
                seed -= weights[i];
                if (seed <= 0) return values[i];
            }
            return null;
        }
        public int find(BlockState value){
            for (int i = 0; i < cursor; i++){
                if (value.equals(values[i])) return i;
            }
            return -1;
        }
        public boolean isEmpty(){ return cursor <= 0; }

        public void add(BlockState value, int weight){
            if (cursor >= values.length) expandArrays();
            values[cursor] = value;
            weights[cursor] = weight;
            cumulativeWeight += weight;
            cursor++;
        }
        public void remove(BlockState obj){remove(find(obj));}
        public void remove(int index){
            if (index < 0 || index >= cursor) return;
            System.arraycopy(values, index, values, index, values.length - index);
            int weight = weights[index];
            System.arraycopy(weights, index, weights, index, weights.length - index);
            cursor--;
            cumulativeWeight -= weight;
        }

        public void updateCumulative(){
            cumulativeWeight = 1;
            for (int i = 0; i < cursor; i++) cumulativeWeight += weights[i];
        }
        public void expandArrays(){
            BlockState[] newValues = new BlockState[values.length + 1];
            int[] newWeights = new int[values.length + 1];
            System.arraycopy(values, 0, newValues, 0, values.length);
            System.arraycopy(weights, 0, newWeights, 0, values.length);
            values = newValues;
            weights = newWeights;
        }
    }
}
