package mod.pilot.better_cdu.testing;

import mod.pilot.better_cdu.data.ConversionRuleset;
import mod.pilot.better_cdu.data.LiveConversionArea;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SingleConversionWandItem extends Item {
    public SingleConversionWandItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            System.out.println("FUCK you");
            BlockPos bPos = context.getClickedPos();
            LiveConversionArea area = new LiveConversionArea(level,
                    ConversionRuleset.Manager.find("server_config"),
                    bPos.getX(), bPos.getY(), bPos.getZ(),
                    1, 1d, -1, false);
            area.tick();
            area.activeChunk = area.getChunk(0,0);
            area.activeSection = area.getSection(bPos.getY());
            area.convertBlock(bPos.getX(), bPos.getY(), bPos.getZ());
        }
        return InteractionResult.CONSUME;
    }
}
