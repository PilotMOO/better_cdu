package mod.pilot.better_cdu.example;


import mod.pilot.better_cdu.Better_cdu;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;


public class EmptyRenderer extends LivingEntityRenderer<SimpleInfectionEntity, EmptyModel> {
    public EmptyRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new EmptyModel(), 50);
    }

    ResourceLocation r = ResourceLocation.fromNamespaceAndPath(Better_cdu.MOD_ID, "s");
    @Override
    public ResourceLocation getTextureLocation(SimpleInfectionEntity pEntity) {
        return r;
    }
}
