package mod.pilot.better_cdu.testing;

import mod.pilot.better_cdu.data.LiveConversionArea;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class AreaConversionWandItem extends Item {
    public AreaConversionWandItem(Properties pProperties) {
        super(pProperties);
    }

    public static LiveConversionArea area;

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            BlockPos bPos = context.getClickedPos().relative(context.getClickedFace());
            area = new LiveConversionArea(level,
                    bPos.getX(), bPos.getY(), bPos.getZ(),
                    5, 1, 5, true);
            area.tick();
        }
        return super.useOn(context);
    }

    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        //ToDo: Test to see if updating the level to a new level would fix the game freezing when you log out and back in

        if (!pLevel.isClientSide && area != null && pEntity.tickCount % 80 == 0) {
            area.level = pLevel;
            if (pEntity instanceof Player player) player.displayClientMessage(Component.literal("TICKING CONVERSION AREA!"), true);
            area.tick();
        }
        super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
    }
}
