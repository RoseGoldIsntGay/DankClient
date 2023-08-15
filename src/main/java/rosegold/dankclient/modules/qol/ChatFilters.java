package rosegold.dankclient.modules.qol;

import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.StringUtils;

public class ChatFilters {
    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.chatFilters) return;
        if (event.getType() != ChatType.CHAT) return;
        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());
        if (DankClientConfig.chatFiltersMuteCrateMinedMessages && message.startsWith("(Crates) You've found ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteCrateCombinedMessages && message.startsWith("(CrateUpgrader) Combined ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteCrateAddedToCBPMessages && message.startsWith("(/CBP) Added: ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteCrateOpenerMessages && message.startsWith("(COpen) Opened")) {
            event.setCanceled(true);
        }
    }
}
