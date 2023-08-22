package rosegold.dankclient.modules.webhook;

import cc.polyfrost.oneconfig.utils.Multithreading;
import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.HttpsUtils;
import rosegold.dankclient.utils.WebhookUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OutpostPing {
    private static final Pattern CAPTURE_REGEX = Pattern.compile("\\(Outposts\\) (.+) from (.+) is attempting to capture (.+) Outpost from (.+)!");
    WebhookUtils webhook = new WebhookUtils();

    public OutpostPing() {
        webhook.username = "DankClient";
        webhook.avatar_url = "https://cdn.discordapp.com/attachments/1135969635821436988/1142512610495975555/image.png";
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";
    }

    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.outpostPing) return;
        if (DankClientConfig.outpostPingGang.isEmpty()) return;
        if (DankClientConfig.webhookURL.isEmpty()) return;
        if (event.getType() != ChatType.CHAT) return;

        String message = event.getMessage().getUnformattedText();
        Matcher matcher = CAPTURE_REGEX.matcher(message);
        if (!matcher.find()) return;
        String enemy = matcher.group(1);
        String enemy_gang = matcher.group(2);
        String outpost = matcher.group(3);
        String gang = matcher.group(4);

        if (!gang.equals(DankClientConfig.outpostPingGang)) return;

        sendWebhook(enemy, enemy_gang, outpost, gang);
    }

    private void sendWebhook(String enemy, String enemy_gang, String outpost, String gang) {
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";
        webhook.embeds.clear();
        WebhookUtils.Embed embed = new WebhookUtils.Embed(16711680, outpost + " Outpost", "", "");
        embed.fields.add(new WebhookUtils.Field("Enemy", enemy, true));
        embed.fields.add(new WebhookUtils.Field("Enemy Gang", enemy_gang, true));
        embed.fields.add(new WebhookUtils.Field("Outpost", outpost, false));
        embed.fields.add(new WebhookUtils.Field("Your Gang", gang, true));
        webhook.embeds.add(embed);

        Multithreading.runAsync(() -> {
            HttpsUtils https = new HttpsUtils(DankClientConfig.webhookURL);
            webhook.sendWebhook(https);
        });
    }
}
