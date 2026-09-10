package mod.pilot.better_cdu.data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.Fluids;

public class LiveFoliageArea extends LiveConversionArea{
    public LiveFoliageArea(Level level, int x, int y, int z, int radius, double chance, int reeval, boolean sphere) {
        super(level, x, y, z, radius, chance, reeval, sphere);
    }
    public LiveFoliageArea(Level level, int x, int y, int z, int radiusX, int radiusY, int radiusZ, double chance, int reeval) {
        super(level, x, y, z, radiusX, radiusY, radiusZ, chance, reeval);
    }

    //Ew... I'm going to have to deal with multi-face foliage placing
    @Override
    public boolean isBlockConvertible(int relX, int relY, int relZ) {
        return super.isBlockConvertible(relX, relY, relZ);
    }

    public boolean validate(Level level, BlockPos bPos, Direction supportingFace){
        BlockPos supporting = bPos.relative(supportingFace.getOpposite());
        return level.getBlockState(supporting).isFaceSturdy(level, supporting, supportingFace);
    }
    public void tryPlace(Level level, BlockState bState, BlockPos bPos, Direction supportingFace,
                         LevelChunkSection section, int relX, int relY, int relZ){
        boolean water = bState.getFluidState().is(Fluids.WATER);
        FoliageRuleset.WeightedBlockStateRandomizer randomizer =
                FoliageRuleset.DEFAULT_FOLIAGE.byDirectionAndWater(supportingFace, water);
        if (randomizer.isEmpty() || validate(level, bPos, supportingFace)) return;

        BlockState newState = randomizer.getRandom();
        if (newState != null){
            BlockState oldState = section.getBlockState(relX, relY, relZ);
            bState = section.setBlockState(relX, relY, relZ, bState);
            level.sendBlockUpdated(bPos, oldState, bState, 0);
            level.onBlockStateChange(bPos, oldState, bState);
        }
    }
}
