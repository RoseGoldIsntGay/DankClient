package rosegold.dankclient.modules.dev;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.PacketSentEvent;
import rosegold.dankclient.utils.ModUtils;

public class PacketLogger {
    @SubscribeEvent
    public void onPacketSent(PacketSentEvent event) {
        if (!DankClientConfig.packetLogger) return;
        if (!DankClientConfig.packetLoggerSentPackets) return;

        ModUtils.sendMessage(event.packet);
    }
}
