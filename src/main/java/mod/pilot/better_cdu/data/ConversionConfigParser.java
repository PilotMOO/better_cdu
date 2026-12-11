package mod.pilot.better_cdu.data;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ConversionConfigParser {
    public static ConversionRuleset parseAllFromStringList(List<? extends String> values, String rulesetName){
        System.out.println("[CONVERSION HANDLER] Parsing all values from config...");

        int expected = values.size();
        ConversionRuleset.BlockLike<?>[] blocksByID_delta = new ConversionRuleset.BlockLike[expected];
        BlockState[] converted_delta = new BlockState[expected];
        int index = -1;
        for (String string : values) {
            if (string.contains("|")) {
                String[] split = string.split("\\|");
                ResourceLocation converted = ResourceLocation.tryParse(split[1]);
                if (converted != null) {
                    ConversionRuleset.BlockLike<?> bLike = null;
                    String baseString = split[0];
                    if (baseString.startsWith("(") && baseString.endsWith(")")){
                        int length = baseString.length();
                        baseString = baseString.substring(1, length - 1);
                        String[] bSetStrings = baseString.split(", ");

                        Block[] parsedBlocks = new Block[bSetStrings.length];
                        int valid = 0;
                        for (String bSetString : bSetStrings) {
                            ResourceLocation resource = ResourceLocation.tryParse(bSetString);
                            if (resource != null) {
                                Optional<Holder.Reference<Block>> o = ForgeRegistries.BLOCKS.getDelegate(resource);
                                if (o.isPresent()) parsedBlocks[valid++] = o.get().get();
                            } else System.err.println("[CONVERSION HANDLER] FAILED to parse resource location [" + bSetString + "] BlockSet conversion!");
                        }
                        Block[] delta = new Block[valid];
                        System.arraycopy(parsedBlocks, 0, delta, 0, valid);
                        bLike = new ConversionRuleset.BlockSet(delta);
                    }
                    else if (baseString.startsWith("#")){
                        ResourceLocation resource = ResourceLocation.tryParse(baseString.substring(1));
                        TagKey<Block> tag;
                        if (resource != null){
                            tag = TagKey.create(ForgeRegistries.BLOCKS.getRegistryKey(), resource);
                            bLike = new ConversionRuleset.BlockTag(tag);
                        } else System.err.println("[CONVERSION HANDLER] FAILED to parse resource location [" + baseString + "] for BlockTag conversion!");
                    }
                    else{
                        ResourceLocation resource = ResourceLocation.tryParse(baseString);
                        if (resource != null) {
                            Optional<Holder.Reference<Block>> opt = ForgeRegistries.BLOCKS.getDelegate(resource);
                            if (opt.isPresent()){
                                bLike = new ConversionRuleset.SingletonBlock(opt.get().get());
                            }
                        } else System.err.println("[CONVERSION HANDLER] FAILED to parse resource location [" + baseString + "] for SingletonBlock conversion!");
                    }

                    Optional<Holder.Reference<Block>> optConv = ForgeRegistries.BLOCKS.getDelegate(converted);
                    if (bLike == null || optConv.isEmpty()) System.err.println("[CONVERSION HANDLER] FAILED TO PARSE NECESSARY DATA FROM [" + string + "]");
                    else{
                        index++;
                        blocksByID_delta[index] = bLike;
                        converted_delta[index] = optConv.get().get().defaultBlockState();
                    }
                } else System.err.println("[CONVERSION HANDLER] FAILED TO PARSE END RESULT: " + split[1]);
            } else System.err.println("[CONVERSION HANDLER] INVALID VALUE FOR PARSING: " + string);
        }
        int count;
        ConversionRuleset.BlockLike<?>[] blocks = new ConversionRuleset.BlockLike<?>[(count = ++index)];
        BlockState[] converted = new BlockState[index];
        System.arraycopy(blocksByID_delta, 0, blocks, 0, index);
        System.arraycopy(converted_delta, 0, converted, 0, index);

        System.out.println("[CONVERSION HANDLER] Parsed [" + count + "] values out of an expected total of [" + expected + "]");
        System.out.println("[CONVERSION HANDLER] blocks " + Arrays.toString(blocks) + ", converted " + Arrays.toString(converted));
        return new ConversionRuleset(blocks, converted, rulesetName);
    }

    public static ConversionRuleset DEFAULT_RULESET;
}
