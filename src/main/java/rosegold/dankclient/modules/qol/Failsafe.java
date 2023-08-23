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

import java.util.Arrays;

public class Failsafe {
    enum FailsafeType {
        TELEPORT(
                new WebhookUtils.Embed(
                        16711680,
                        "Teleport",
                        "",
                        ""
                )
        );

        private final WebhookUtils.Embed embed;

        public WebhookUtils.Embed getEmbed() {
            return embed;
        }

        FailsafeType(WebhookUtils.Embed embed) {
            this.embed = embed;
        }
    }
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
            SPacketPlayerPosLook packetPlayerPosLook = (SPacketPlayerPosLook) event.packet;
            // dont trigger failsafe on lagback
            if (DankClient.mc.player.posY == packetPlayerPosLook.getY()) return;
            boolean hadRunningMacros = false;

            for (Macro macro : DankClient.macros) {
                if (macro.isEnabled()) {
                    hadRunningMacros = true;
                    macro.stop();
                }
            }

            if (hadRunningMacros) {
                ModUtils.sendMessage("Failsafe!!!!! You were either teleported or your looking angles were changed!");
                sendWebhook(FailsafeType.TELEPORT,
                        new WebhookUtils.Field("Position Before", DankClient.mc.player.posX + ", " + DankClient.mc.player.posY + ", " + DankClient.mc.player.posZ, true),
                        new WebhookUtils.Field("Position After", packetPlayerPosLook.getX() + ", " + packetPlayerPosLook.getY() + ", " + packetPlayerPosLook.getZ(), true)
                );
            }
        }
    }

    private void sendWebhook(FailsafeType failsafeType, WebhookUtils.Field... fields) {
        if (DankClientConfig.webhookURL.isEmpty()) return;
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";
        webhook.embeds.clear();

        WebhookUtils.Embed embed = failsafeType.getEmbed();
        embed.fields.clear();
        embed.fields.addAll(Arrays.asList(fields));

        webhook.embeds.add(embed);
        Multithreading.runAsync(() -> {
            HttpsUtils https = new HttpsUtils(DankClientConfig.webhookURL);
            webhook.sendWebhook(https);
        });
    }
}
