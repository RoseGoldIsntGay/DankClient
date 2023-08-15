package rosegold.dankclient.modules.mining;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.config.DankClientConfig;

public class CancelBlockBreak {
    @SubscribeEvent
    public void onClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!DankClientConfig.cancelBlockBreak) return;

        event.setCanceled(true);
    }
}
