package rosegold.dankclient.modules.qol;

import cc.polyfrost.oneconfig.utils.Multithreading;
import net.minecraft.network.play.server.SPacketPlayerPosLook;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.PacketReceivedEvent;
import rosegold.dankclient.object.Macro;
import rosegold.dankclient.utils.HttpsUtils;
import rosegold.dankclient.utils.ModUtils;
import rosegold.dankclient.utils.WebhookUtils;

public class Failsafe {
    WebhookUtils webhook = new WebhookUtils();

    public Failsafe() {
        webhook.username = "DankClient";
        webhook.avatar_url = "https://cdn.discordapp.com/attachments/1135969635821436988/1142512610495975555/image.png";
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";
    }

    @SubscribeEvent
    public void onPacketReceived(PacketReceivedEvent event) {
        if (!DankClientConfig.macroFailsafe) return;
        if (event.packet instanceof SPacketPlayerPosLook) {
            boolean hadRunningMacros = false;

            for (Macro macro : DankClient.macros) {
                if (macro.isEnabled()) {
                    hadRunningMacros = true;
                    macro.stop();
                }
            }

            if (hadRunningMacros) {
                ModUtils.sendMessage("Failsafe!!!!! You were either teleported or your looking angles were changed!");
                sendWebhook("Teleport");
            }
        }
    }

    private void sendWebhook(String failsafeName) {
        if (DankClientConfig.webhookURL.isEmpty()) return;
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";
        webhook.embeds.clear();
        WebhookUtils.Embed embed = new WebhookUtils.Embed(16711680, failsafeName, "", "");
        embed.fields.add(new WebhookUtils.Field("Failsafe", failsafeName, true));
        embed.fields.add(new WebhookUtils.Field("Status", "FUCKED", true));
        webhook.embeds.add(embed);
        Multithreading.runAsync(() -> {
            HttpsUtils https = new HttpsUtils(DankClientConfig.webhookURL);
            webhook.sendWebhook(https);
        });
    }
}
