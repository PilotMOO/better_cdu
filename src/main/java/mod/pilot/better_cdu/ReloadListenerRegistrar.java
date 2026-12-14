package mod.pilot.better_cdu;

import mod.pilot.better_cdu.data.ConversionJsonReloadListener;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Better_cdu.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ReloadListenerRegistrar {
    @SubscribeEvent
    public static void onRegisterReloadListeners(AddReloadListenerEvent event) {
        System.out.println("yipee");
        event.addListener(new ConversionJsonReloadListener(Better_cdu.MOD_ID));
    }
}
