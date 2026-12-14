package mod.pilot.better_cdu.example;

import mod.pilot.better_cdu.data.ConversionRuleset;
import mod.pilot.better_cdu.data.FoliageRuleset;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class SimpleInfectionEntity extends Mob {
    public SimpleInfectionEntity(EntityType<? extends Mob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public static AttributeSupplier.Builder createAttributes(){
        return SimpleInfectionEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 30D)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.FOLLOW_RANGE, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0D)
                .add(Attributes.ATTACK_SPEED, 2D);
    }

    SimpleAreaConversionGoal cArea;
    SimpleFoliageGoal fArea;
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, cArea = SimpleAreaConversionGoal.sphere(
                this, ConversionRuleset.Manager.find("server_config"), 100, 5, 0.1d, 10
        ));
        goalSelector.addGoal(1, fArea = SimpleFoliageGoal.square(
                this, FoliageRuleset.DEFAULT_FOLIAGE, 150, 6, 0.1d, 10
        ));
    }

    @Override
    protected void onChangedBlock(BlockPos pPos) {
        super.onChangedBlock(pPos);
        cArea.refreshArea();
        fArea.refreshArea(false);
    }
}
