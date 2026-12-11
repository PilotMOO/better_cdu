package mod.pilot.better_cdu.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

public class ConversionRuleset {
    public ConversionRuleset(BlockLike<?>[] blocks, BlockState[] blockStates, String name) {
        this.blocks = blocks; this.converted = blockStates;
        this.name = name;
        count = blocks.length;
        if (count != blockStates.length){
            System.err.println("[RULESET] WARNING! Created a ruleset with an INCONSISTENT amount of conversions! This may cause an error to be thrown. Values: " + this);
        }
    }

    public String name;
    public int count;
    public BlockLike<?>[] blocks;
    public BlockState[] converted;

    public @Nullable BlockState getConverted(Block block){
        for (int i = 0; i < count; i++){
            if (blocks[i].compare(block)) return converted[i];
        }
        return null;
    }
    public boolean hasConvertedForm(Block block){
        for (int i = 0; i < count; i++){
            if (blocks[i].compare(block)) return true;
        }
        return false;
    }

    public static abstract class BlockLike<B>{
        protected BlockLike(B element){this.element = element;}
        protected B element;
        abstract boolean compare(Block b);
    }
    public static class SingletonBlock extends BlockLike<Block>{
        public SingletonBlock(Block element) {super(element);}
        @Override boolean compare(Block b) {return element.equals(b);}

        @Override public String toString() {
            ResourceLocation resource = ForgeRegistries.BLOCKS.getKey(element);
            return "SingletonBlock[" + (resource != null ? resource : "{INVALID}") + "]";
        }
    }
    public static class BlockTag extends BlockLike<TagKey<Block>>{
        public BlockTag(TagKey<Block> element) {super(element);}
        @Override boolean compare(Block b) {return b.defaultBlockState().is(element);}

        @Override public String toString() {return "BlockTag[#" + element.location() + "]";}
    }
    public static class BlockSet extends BlockLike<Block>{
        public BlockSet(Block ... elements) {
            super(null);
            this.elements = elements;
        }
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
