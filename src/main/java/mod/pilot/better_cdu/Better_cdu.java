package mod.pilot.better_cdu;

import mod.pilot.better_cdu.data.ConversionConfigParser;
import mod.pilot.better_cdu.data.FoliageRuleset;
import mod.pilot.better_cdu.example.EmptyModel;
import mod.pilot.better_cdu.example.EmptyRenderer;
import mod.pilot.better_cdu.testing.AreaConversionWandItem;
import mod.pilot.better_cdu.testing.AreaFoliageWand;
import mod.pilot.better_cdu.example.SimpleInfectionEntity;
import mod.pilot.better_cdu.testing.SingleConversionWandItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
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

        //Setting up the default ruleset-- this will be removed and reworked into its own dedicated event
        ConversionConfigParser.DEFAULT_RULESET = ConversionConfigParser.parseAllFromStringList(Config.SERVER.block_cleaning.get(),
                "DEFAULT");
        System.out.println("PARSED: "+ ConversionConfigParser.DEFAULT_RULESET);

        //Setting density from config... may also be moved.
        FoliageRuleset.FOLIAGE_DENSITY = Config.SERVER.foliage_seed_density.get();

        //Setting default foliage. Will also, also be moved to its own dedicated event.
        FoliageRuleset.DEFAULT_FOLIAGE.GROUND_STATES.add(Blocks.ACACIA_PRESSURE_PLATE.defaultBlockState(), 20);
        FoliageRuleset.DEFAULT_FOLIAGE.GROUND_STATES.add(Blocks.WARPED_PRESSURE_PLATE.defaultBlockState(), 1);

        FoliageRuleset.DEFAULT_FOLIAGE.WATER_GROUND_STATES.add(Blocks.RAIL.defaultBlockState(), 2);
        FoliageRuleset.DEFAULT_FOLIAGE.WATER_GROUND_STATES.add(Blocks.POWERED_RAIL.defaultBlockState(), 1);

        FoliageRuleset.DEFAULT_FOLIAGE.WALL_STATES.add(Blocks.LADDER.defaultBlockState(), 4);
        FoliageRuleset.DEFAULT_FOLIAGE.WATER_WALL_STATES.add(Blocks.BIRCH_WALL_SIGN.defaultBlockState(), 4);

        FoliageRuleset.DEFAULT_FOLIAGE.CEILING_STATES.add(Blocks.CAVE_VINES_PLANT.defaultBlockState(), 1);
        FoliageRuleset.DEFAULT_FOLIAGE.WATER_CEILING_STATES.add(Blocks.LANTERN.defaultBlockState(), 1);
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
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        EntityRenderers.register(INFECTION_ENTITY.get(), EmptyRenderer::new);
    }
}
