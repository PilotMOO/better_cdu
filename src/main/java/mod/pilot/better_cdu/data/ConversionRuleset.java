package mod.pilot.better_cdu.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**Holds a list of blocks and their converted counterparts in a convenient place.*/
public class ConversionRuleset {
    /**
     * Creates a new ruleset from the supplied values.
     * Will throw a warning message if the {@code blocks} does not have the same length as {@code blockStates}
     * @param blocks a list of all {@link ConversionRuleset.BlockLike}s that this ruleset has valid converted forms
     *               Indexes are synced between it and {@code blockStates}, the same index in one will retrieve the associated index of the other.
     * @param blockStates a list of all {@link BlockState}s of converted blocks this ruleset has
     *                    Indexes are synced between it and {@code blockStates}, the same index in one will retrieve the associated index of the other.
     * @param name the name of this ruleset, allows for it to be searched for and retrieved by name
     */
    public ConversionRuleset(BlockLike<?>[] blocks, BlockState[] blockStates, String name) {
        this.blocks = blocks; this.converted = blockStates;
        this.name = name;
        count = blocks.length;
        if (count != blockStates.length){
            System.err.println("[RULESET] WARNING! Created a ruleset with an INCONSISTENT amount of conversions! This may cause an error to be thrown. Values: " + this);
        }
    }

    /**Name of the ruleset.*/
    public String name;
    /**The amount of valid conversions this ruleset contains.*/
    public int count;
    /**A list of all {@link ConversionRuleset.BlockLike}s this ruleset had converted forms of.
     * Indexes synced with {@link ConversionRuleset#converted}.*/
    public BlockLike<?>[] blocks;
    /**A list of all {@link BlockState}s of the converted forms this ruleset has.
     * Indexes synced with {@link ConversionRuleset#blocks}.*/
    public BlockState[] converted;

    /**
     * Retrieves the converted blockstate for the given block
     * @param block the block type to convert
     * @return the converted blockstate
     */
    public @Nullable BlockState getConverted(Block block){
        for (int i = 0; i < count; i++){
            if (blocks[i].compare(block)) return converted[i];
        }
        return null;
    }
    /**
     * Checks if the given block has a converted form
     * @param block the block to check for conversion
     * @return {@code true} if there is an associated conversion, {@code false} otherwise
     */
    public boolean hasConvertedForm(Block block){
        for (int i = 0; i < count; i++){
            if (blocks[i].compare(block)) return true;
        }
        return false;
    }

    /**
     * Wrapper class that allows for multiple different types of entries to count as an infectable block.
     * Akin to {@link net.minecraft.world.level.ItemLike}.
     * @param <B> the specific class this wrapper handles.
     */
    public static abstract class BlockLike<B>{
        protected BlockLike(B element){this.element = element;}
        /**The specific element this wrapper holds, for comparison.*/
        protected B element;
        /**
         * Compares the {@link ConversionRuleset.BlockLike#element} to the supplied argument to determine if they are the same block
         * @param b the block to compare the element against
         * @return {@code true} if the argument and the element are the same block
         */
        abstract boolean compare(Block b);
    }

    /**Subclass of {@link ConversionRuleset.BlockLike}, holds a single block instance.*/
    public static class SingletonBlock extends BlockLike<Block>{
        public SingletonBlock(Block element) {super(element);}
        @Override boolean compare(Block b) {return element.equals(b);}

        @Override public String toString() {
            ResourceLocation resource = ForgeRegistries.BLOCKS.getKey(element);
            return "SingletonBlock[" + (resource != null ? resource : "{INVALID}") + "]";
        }
    }
    /**Subclass of {@link ConversionRuleset.BlockLike}, holds a block tag.*/
    public static class BlockTag extends BlockLike<TagKey<Block>>{
        public BlockTag(TagKey<Block> element) {super(element);}
        @Override boolean compare(Block b) {return b.defaultBlockState().is(element);}

        @Override public String toString() {return "BlockTag[#" + element.location() + "]";}
    }
    /**Subclass of {@link ConversionRuleset.BlockLike}, holds a set of blocks.
     * <p>Note that the base {@link ConversionRuleset.BlockLike#element} is always {@code null}.*/
    public static class BlockSet extends BlockLike<Block>{
        public BlockSet(Block ... elements) {
            super(null);
            this.elements = elements;
        }

        /**An array of all valid elements to compare against the {@link ConversionRuleset.BlockLike#compare(Block)} argument.
         * <p>Note that the base {@link ConversionRuleset.BlockLike#element} is always {@code null}.</p>*/
        public Block[] elements;
        @Override boolean compare(Block b) {
            for (Block b1 : elements) if (b.equals(b1)) return true;
            return false;
        }

        @Override public String toString() {
            StringBuilder builder = new StringBuilder("BlockSet[");
            for (Block b : elements){
                ResourceLocation resource = ForgeRegistries.BLOCKS.getKey(b);
                builder.append(resource != null ? resource : "{INVALID}")
                        .append(", ");
            }
            builder.setLength(builder.length() - 2);
            builder.append("]");
            return builder.toString();
        }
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
                Object b = blocks[i].element;
                if (b instanceof Block b1) {
                    ResourceLocation rL = ForgeRegistries.BLOCKS.getKey(b1);
                    if (rL != null) block = rL.toString();
                }
                else if (b instanceof TagKey<?> tag){
                    block = tag.toString();
                }
                else if (b instanceof Block[] bs){
                    StringBuilder nested = new StringBuilder();
                    for (Block b1 : bs){
                        ResourceLocation rL = ForgeRegistries.BLOCKS.getKey(b1);
                        nested.append(rL != null ? rL.toString() : "{INVALID VALUE}")
                                .append(", ");
                    }
                    if (bs.length > 1) nested.setLength(nested.length() - 2);
                    block = nested.toString();
                }
            }
            if (i < countC){
                ResourceLocation rL = ForgeRegistries.BLOCKS.getKey(converted[i].getBlock());
                if (rL != null) state = rL.toString();
            }
            builder.append(block).append("|").append(state);
        }
        builder.append("]");
        return builder.toString();
    }
}
