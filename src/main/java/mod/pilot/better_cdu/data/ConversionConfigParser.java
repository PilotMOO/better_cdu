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

/**Helper class to parse information from configs and JSON into usable {@link ConversionRuleset}s.*/
public class ConversionConfigParser {
    /**
     * Parses the supplied list of string values into a usable {@link ConversionRuleset}
     * @param values the list of strings (typically retrieved from config)
     * @param rulesetName the name to assign to the ruleset
     * @return the newly created {@link ConversionRuleset} parsed from the values
     */
    public static ConversionRuleset parseAllFromStringList(List<? extends String> values, String rulesetName){
        System.out.println("[CONVERSION HANDLER] Parsing all values from config...");

        int expected = values.size(); //How many values we EXPECT to parse...
        //Initializing our arrays...
        ConversionRuleset.BlockLike<?>[] blocksByID_delta = new ConversionRuleset.BlockLike[expected]; /**/
        BlockState[] converted_delta = new BlockState[expected]; /**/
        int index = -1; //Assigning an index (this will be used to figure out how many values were properly parsed)
        for (String string : values) {
            //Cycle through the values and check for the | regex
            if (string.contains("|")) {
                //then split on that regex
                String[] split = string.split("\\|");
                ResourceLocation converted = ResourceLocation.tryParse(split[1]);
                //^^ try to parse the 2nd half into a usable resource location
                if (converted != null) {
                    ConversionRuleset.BlockLike<?> bLike = null;
                    String baseString = split[0];
                    //If our 'base' string is wrapped in between paratheses, this means it's a BlockSet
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
                        //Shortening the array to only be as large as all valid parsed entries, to avoid dead space
                        Block[] delta = new Block[valid];
                        System.arraycopy(parsedBlocks, 0, delta, 0, valid);
                        bLike = new ConversionRuleset.BlockSet(delta);
                    }
                    //If our string starts with #, then it is a tag-- parse as so.
                    // (Note that this wont raise an error if the tag doesn't exist)
                    else if (baseString.startsWith("#")){
                        ResourceLocation resource = ResourceLocation.tryParse(baseString.substring(1));
                        TagKey<Block> tag;
                        if (resource != null){
                            tag = TagKey.create(ForgeRegistries.BLOCKS.getRegistryKey(), resource);
                            bLike = new ConversionRuleset.BlockTag(tag);
                        } else System.err.println("[CONVERSION HANDLER] FAILED to parse resource location [" + baseString + "] for BlockTag conversion!");
                    }
                    //If it's neither, assume it's just a single block
                    else{
                        ResourceLocation resource = ResourceLocation.tryParse(baseString);
                        if (resource != null) {
                            Optional<Holder.Reference<Block>> opt = ForgeRegistries.BLOCKS.getDelegate(resource);
                            if (opt.isPresent()){
                                bLike = new ConversionRuleset.SingletonBlock(opt.get().get());
                            }
                        } else System.err.println("[CONVERSION HANDLER] FAILED to parse resource location [" + baseString + "] for SingletonBlock conversion!");
                    }

                    //Grab our resultant blockstate and validate that everything else is a-okay
                    Optional<Holder.Reference<Block>> optConv = ForgeRegistries.BLOCKS.getDelegate(converted);
                    if (bLike == null || optConv.isEmpty()) System.err.println("[CONVERSION HANDLER] FAILED TO PARSE NECESSARY DATA FROM [" + string + "]");
                    else{
                        //if everything's chill, put our parsed values into the array and continue
                        index++;
                        blocksByID_delta[index] = bLike;
                        converted_delta[index] = optConv.get().get().defaultBlockState();
                    }
                } else System.err.println("[CONVERSION HANDLER] FAILED TO PARSE END RESULT: " + split[1]);
            } else System.err.println("[CONVERSION HANDLER] INVALID VALUE FOR PARSING: " + string);
        }
        int count; //How many ACTUALLY got parsed (pretty sure this is just for the println lines but like it's not needed...)
        ConversionRuleset.BlockLike<?>[] blocks = new ConversionRuleset.BlockLike<?>[(count = ++index)];
        BlockState[] converted = new BlockState[index];
        //Shave off any dead space from any failed parses (could be improved with an if-statement but meh.)
        System.arraycopy(blocksByID_delta, 0, blocks, 0, index);
        System.arraycopy(converted_delta, 0, converted, 0, index);

        System.out.println("[CONVERSION HANDLER] Parsed [" + count + "] values out of an expected total of [" + expected + "]");
        System.out.println("[CONVERSION HANDLER] blocks " + Arrays.toString(blocks) + ", converted " + Arrays.toString(converted));
        return new ConversionRuleset(blocks, converted, rulesetName);
    }

    public static ConversionRuleset DEFAULT_RULESET;
}
