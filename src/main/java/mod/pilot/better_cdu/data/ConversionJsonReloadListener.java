package mod.pilot.better_cdu.data;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ConversionJsonReloadListener extends SimpleJsonResourceReloadListener {
    public ConversionJsonReloadListener(String modID) {
        super(new Gson(), modID + "_conversion_rulesets");
    }

    public static List<? extends String> configValue;
    @Override
    protected void apply(@NotNull Map<ResourceLocation, JsonElement> jsons,
                         @NotNull ResourceManager resourceManager,
                         @NotNull ProfilerFiller profiler) {
        ConversionRuleset.Manager.clearAndStepIteration();
        ConversionRuleset.Manager.add(ConversionRuleset.parseAllFromStringList(configValue, "server_config"));

        for (JsonElement element : jsons.values()){
            JsonObject jFile = element.getAsJsonObject();

            String targetRuleset = jFile.get("ruleset").getAsString();
            JsonArray values = jFile.getAsJsonArray("values");

            int expectedCount = 0;
            for (JsonElement j : values) expectedCount += j.getAsJsonObject().getAsJsonArray("blocks").size();

            ConversionRuleset.BlockLike<?>[] bases = new ConversionRuleset.BlockLike[expectedCount];
            BlockState[] convertedStates = new BlockState[expectedCount];
            int cursor = -1;
            for (JsonElement element1 : values){
                JsonObject jObj = element1.getAsJsonObject();
                String converted = jObj.get("converted").getAsString();
                ResourceLocation convertedResource = ResourceLocation.tryParse(converted);
                if (convertedResource == null){
                    System.err.println("[CONVERSION HANDLER-- JSON] FAILED to parse resource location [" + converted + "] for 'converted'");
                    continue;
                }

                JsonArray baseValues = jObj.getAsJsonArray("blocks");
                for (JsonElement jElementEntry : baseValues){
                    String stringEntry = jElementEntry.getAsString();
                    ConversionRuleset.BlockLike<?> bLike = ConversionRuleset.parseBlockLikeFromString(stringEntry);
                    Optional<Holder.Reference<Block>> optConv = ForgeRegistries.BLOCKS.getDelegate(convertedResource);
                    if (bLike != null && optConv.isPresent()) {
                        cursor++;
                        bases[cursor] = bLike;
                        convertedStates[cursor] = optConv.get().get().defaultBlockState();
                    }
                }
            }
            ConversionRuleset.BlockLike<?>[] bases_delta = new ConversionRuleset.BlockLike[++cursor];
            BlockState[] convertedStates_delta = new BlockState[cursor];
            System.arraycopy(bases, 0, bases_delta, 0, cursor);
            System.arraycopy(convertedStates, 0, convertedStates_delta, 0, cursor);

            ConversionRuleset.Manager.add(new ConversionRuleset(bases_delta, convertedStates_delta, targetRuleset));
        }
    }
}
