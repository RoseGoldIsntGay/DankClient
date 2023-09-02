package rosegold.dankclient.modules.webhook;

import cc.polyfrost.oneconfig.utils.Multithreading;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.HttpsUtils;
import rosegold.dankclient.utils.StringUtils;
import rosegold.dankclient.utils.WebhookUtils;

import java.util.List;

public class MovementMacroWebhook {
    public static WebhookUtils webhook = new WebhookUtils();

    static {
        webhook.username = "DankClient";
        webhook.avatar_url = "https://cdn.discordapp.com/attachments/1135969635821436988/1142512610495975555/image.png";
    }

    public static void sendWebhook(List<String> data) {
        if (!DankClientConfig.movementMacroRecap) return;
        if (DankClientConfig.webhookURL.isEmpty()) return;

        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";

        webhook.embeds.clear();
        WebhookUtils.Embed embed = new WebhookUtils.Embed(16711680, "Recap", "", "");
        data.forEach(line -> embed.description += StringUtils.removeFormatting(line) + '\n');
        webhook.embeds.add(embed);

        Multithreading.runAsync(() -> {
            HttpsUtils https = new HttpsUtils(DankClientConfig.webhookURL);
            webhook.sendWebhook(https);
        });
    }
}
