package mod.pilot.better_cdu;

import mod.pilot.better_cdu.data.ConversionConfigParser;
import mod.pilot.better_cdu.testing.AreaConversionWandItem;
import mod.pilot.better_cdu.testing.SingleConversionWandItem;
import net.minecraft.world.item.Item;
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
    }

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Better_cdu.MOD_ID);

    public static final RegistryObject<Item> CONVERSION_AREA_WAND = ITEMS.register("wand",
            () -> new AreaConversionWandItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CONVERSION_SINGLE_WAND = ITEMS.register("other_wand",
            () -> new SingleConversionWandItem(new Item.Properties().stacksTo(1)));

}
