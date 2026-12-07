package mod.pilot.better_cdu;

import mod.pilot.better_cdu.data.ConversionConfigParser;
import mod.pilot.better_cdu.data.FoliageRuleset;
import mod.pilot.better_cdu.testing.AreaConversionWandItem;
import mod.pilot.better_cdu.testing.AreaFoliageWand;
import mod.pilot.better_cdu.testing.SingleConversionWandItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Better_cdu.MOD_ID)
public class Better_cdu {
    public static String parseLongToBinary(long value, boolean space8){
        String parse = Long.toBinaryString(value);
        int length = parse.length();
        StringBuilder builder = new StringBuilder();
        while (length++ < 64) builder.append("0");
        builder.append(parse);
        if (space8){
            length -= 9;
            for (; length > 0; length -= 8) builder.insert(length, " ");
        }
        return builder.toString();
    }

    public static final String MOD_ID = "better_cdu";


    public Better_cdu(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        ITEMS.register(modEventBus);

        context.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC, "converting_blocks.toml");
        Config.loadConfig(Config.SERVER_SPEC, FMLPaths.CONFIGDIR.get().resolve("converting_blocks.toml").toString());

        ConversionConfigParser.DEFAULT_RULESET = ConversionConfigParser.parseAllFromStringList(Config.SERVER.block_cleaning.get());
        System.out.println("PARSED: "+ ConversionConfigParser.DEFAULT_RULESET);
        FoliageRuleset.FOLIAGE_DENSITY = Config.SERVER.foliage_seed_density.get();

        FoliageRuleset.DEFAULT_FOLIAGE.GROUND_STATES.add(Blocks.FERN.defaultBlockState(), 20);
        FoliageRuleset.DEFAULT_FOLIAGE.GROUND_STATES.add(Blocks.POPPY.defaultBlockState(), 1);

        FoliageRuleset.DEFAULT_FOLIAGE.WATER_GROUND_STATES.add(Blocks.RAIL.defaultBlockState(), 2);
        FoliageRuleset.DEFAULT_FOLIAGE.WATER_GROUND_STATES.add(Blocks.POWERED_RAIL.defaultBlockState(), 1);

        FoliageRuleset.DEFAULT_FOLIAGE.WALL_STATES.add(Blocks.LADDER.defaultBlockState(), 4);
        FoliageRuleset.DEFAULT_FOLIAGE.WATER_WALL_STATES.add(Blocks.BIRCH_WALL_SIGN.defaultBlockState(), 4);

        FoliageRuleset.DEFAULT_FOLIAGE.CEILING_STATES.add(Blocks.CAVE_VINES_PLANT.defaultBlockState(), 1);
        FoliageRuleset.DEFAULT_FOLIAGE.WATER_CEILING_STATES.add(Blocks.LANTERN.defaultBlockState(), 1);
    }

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Better_cdu.MOD_ID);

    public static final RegistryObject<Item> CONVERSION_AREA_WAND = ITEMS.register("wand",
            () -> new AreaConversionWandItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CONVERSION_SINGLE_WAND = ITEMS.register("other_wand",
            () -> new SingleConversionWandItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> FOLIAGE_AREA_WAND = ITEMS.register("foliage_wand",
            () -> new AreaFoliageWand(new Item.Properties().stacksTo(1)));

}
