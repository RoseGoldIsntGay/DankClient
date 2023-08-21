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
        } else if (DankClientConfig.chatFiltersMuteKeyAddedToKBPMessages && message.startsWith("(/KBP) Added: ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteMaxRankHasStartedMessages && message.equals("(Rankup) MaxRank Task has Started! Please wait for it to finish")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteRampageExtendedMessages && message.startsWith("Rampage Enchant has been Extended")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteFrenzyExtendedMessages && message.startsWith("Frenzy Enchant has been Extended")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteLuckyMoneyMessages && message.startsWith("(Enchants) LuckyMoney has found")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteFortuneIncreasedMessages && message.startsWith("(Enchants)") && message.contains(" increased Fortune ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteLuckyKeysMessages && message.startsWith("(Enchants) LuckyKeys has found ")) {
            event.setCanceled(true);
        }

        if (message.contains("Dankest")) {
            System.out.println(message + ": " + event.getMessage().getFormattedText());
        }
    }
}
