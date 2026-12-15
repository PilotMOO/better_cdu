package mod.pilot.better_cdu;

import mod.pilot.better_cdu.data.ConversionJsonReloadListener;
import mod.pilot.better_cdu.data.ConversionRuleset;
import mod.pilot.better_cdu.data.FoliageRuleset;
import mod.pilot.better_cdu.example.EmptyRenderer;
import mod.pilot.better_cdu.testing.AreaConversionWandItem;
import mod.pilot.better_cdu.testing.AreaFoliageWand;
import mod.pilot.better_cdu.example.SimpleInfectionEntity;
import mod.pilot.better_cdu.testing.SingleConversionWandItem;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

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
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(Better_cdu::registerAttributes);
        modEventBus.addListener(Better_cdu::onClientSetup);

        context.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC, "converting_blocks.toml");
        Config.loadConfig(Config.SERVER_SPEC, FMLPaths.CONFIGDIR.get().resolve("converting_blocks.toml").toString());
        ConversionJsonReloadListener.configValue = Config.SERVER.block_cleaning.get();

        //Setting density from config... may also be moved.
        FoliageRuleset.FOLIAGE_DENSITY = Config.SERVER.foliage_seed_density.get();
        FoliageRuleset.registerAllNativeFoliage();
    }

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Better_cdu.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Better_cdu.MOD_ID);

    public static final RegistryObject<EntityType<SimpleInfectionEntity>> INFECTION_ENTITY =
            ENTITY_TYPES.register("infection", () -> EntityType.Builder.of(SimpleInfectionEntity::new, MobCategory.AMBIENT)
                    .sized(1f, 1f).build("infection"));

    public static final RegistryObject<Item> CONVERSION_AREA_WAND = ITEMS.register("wand",
            () -> new AreaConversionWandItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CONVERSION_SINGLE_WAND = ITEMS.register("other_wand",
            () -> new SingleConversionWandItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> FOLIAGE_AREA_WAND = ITEMS.register("foliage_wand",
            () -> new AreaFoliageWand(new Item.Properties().stacksTo(1)));

    public static void registerAttributes(EntityAttributeCreationEvent event){
        event.put(INFECTION_ENTITY.get(), SimpleInfectionEntity.createAttributes().build());
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        EntityRenderers.register(INFECTION_ENTITY.get(), EmptyRenderer::new);
    }
}
