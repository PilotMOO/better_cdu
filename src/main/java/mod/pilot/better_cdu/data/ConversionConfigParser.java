package mod.pilot.better_cdu.data;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ConversionConfigParser {
    public static ConversionRuleset parseAllFromStringList(List<? extends String> values){
        System.out.println("[CONVERSION HANDLER] Parsing all values from config...");

        int expected = values.size();
        Block[] blocksByID_delta = new Block[expected];
        BlockState[] converted_delta = new BlockState[expected];
        int index = -1;
        for (String string : values) {
            if (string.contains("|")) {
                String[] split = string.split("\\|");
                ResourceLocation base = ResourceLocation.tryParse(split[0]);
                ResourceLocation converted = ResourceLocation.tryParse(split[1]);
                if (base != null && converted != null) {
                    index++;

                    Optional<Holder.Reference<Block>> optBase = ForgeRegistries.BLOCKS.getDelegate(base);
                    Optional<Holder.Reference<Block>> optConv = ForgeRegistries.BLOCKS.getDelegate(converted);
                    if (optBase.isEmpty() || optConv.isEmpty()) System.err.println("[CONVERSION HANDLER] FAILED TO RETRIEVE EITHER RESULT FROM REGISTRY: " + base + ", " + converted);
                    else{
                        blocksByID_delta[index] = optBase.get().get();
                        converted_delta[index] = optConv.get().get().defaultBlockState();
                    }
                } else System.err.println("[CONVERSION HANDLER] FAILED TO PARSE END RESULT: " + split[1]);
            } else System.err.println("[CONVERSION HANDLER] INVALID VALUE FOR PARSING: " + string);
        }
        int count;
        Block[] blocks = new Block[(count = ++index)];
        BlockState[] converted = new BlockState[index];
        System.arraycopy(blocksByID_delta, 0, blocks, 0, index);
        System.arraycopy(converted_delta, 0, converted, 0, index);

        System.out.println("[CONVERSION HANDLER] Parsed [" + count + "] values out of an expected total of [" + expected + "]");
        System.out.println("[CONVERSION HANDLER] blocks " + Arrays.toString(blocks) + ", converted " + Arrays.toString(converted));
        return new ConversionRuleset(blocks, converted);
    }

    public static ConversionRuleset DEFAULT_RULESET;
}
