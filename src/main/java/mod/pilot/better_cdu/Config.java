package mod.pilot.better_cdu;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.google.common.collect.Lists;
import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.util.List;

public class Config {
    public static final Server SERVER;
    public static final ForgeConfigSpec SERVER_SPEC;

    static {
        Pair<Server, ForgeConfigSpec> serverSpecPair = new ForgeConfigSpec.Builder().configure(Server::new);
        SERVER = serverSpecPair.getLeft();
        SERVER_SPEC = serverSpecPair.getRight();
    }
    public static class Server {
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> block_cleaning;
        public final ForgeConfigSpec.ConfigValue<Integer> foliage_seed_density;

        public Server(ForgeConfigSpec.Builder builder){
            this.block_cleaning = builder.defineList("Block conversion",
                    Lists.newArrayList("(minecraft:dirt, minecraft:stone)|minecraft:diamond_block", "#minecraft:logs|minecraft:birch_log", "minecraft:grass_block|minecraft:gold_block") , o -> o instanceof String);
            this.foliage_seed_density = builder.defineInRange("How dense foliage can generate", 80, 0, 100);
        }
    }

    public static void loadConfig(ForgeConfigSpec config, String path) {
        final CommentedFileConfig file = CommentedFileConfig.builder(new File(path)).sync().autosave().writingMode(WritingMode.REPLACE).build();
        file.load();
        config.setConfig(file);
    }
}
