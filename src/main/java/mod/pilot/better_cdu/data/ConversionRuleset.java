package mod.pilot.better_cdu.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

public class ConversionRuleset {
    public ConversionRuleset(Block[] blocks, BlockState[] blockStates) {
        this.blocks = blocks; this.converted = blockStates;
        count = blocks.length;
        if (count != blockStates.length){
            System.err.println("[RULESET] WARNING! Created a ruleset with an INCONSISTENT amount of conversions! This may cause an error to be thrown. Values: " + this);
        }
    }

    public int count;
    public Block[] blocks;
    public BlockState[] converted;

    public @Nullable BlockState getConverted(Block block){
        for (int i = 0; i < count; i++){
            if (block.equals(blocks[i])) return converted[i];
        }
        return null;
    }
    public boolean hasConvertedForm(Block block){
        for (int i = 0; i < count; i++){
            if (block.equals(blocks[i])) return true;
        }
        return false;
    }


    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("ConversionRuleset{");
        builder.append(count).append("}[");
        int countB = blocks.length, countC = converted.length;
        for (int i = 0; i < count; i++){
            if (i != 0) builder.append(", ");
            String block = "{EMPTY}"; String state = "{EMPTY}";
            if (i < countB) {
                ResourceLocation rL = ForgeRegistries.BLOCKS.getKey(blocks[i]);
                if (rL != null) block = rL.toString();
            }
            if (i < countC){
                ResourceLocation rL = ForgeRegistries.BLOCKS.getKey(converted[i].getBlock());
                if (rL != null) state = rL.toString();
            }
            builder.append(block).append("\\|").append(state);
        }
        builder.append("]");
        return builder.toString();
    }
}
