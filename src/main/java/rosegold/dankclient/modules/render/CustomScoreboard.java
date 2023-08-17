package rosegold.dankclient.modules.render;

import com.google.common.base.Strings;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class CustomScoreboard {
    private enum SunriseState {
        UNKNOWN,
        ACTIVE,
        INACTIVE
    }

    private static final Pattern CRATELUCK_REGEX = Pattern.compile("\\(Mining\\) CrateLuck Enchant is currently providing (.+) Bonus\\. You currently have an ([0-9,]*\\.?\\d+)% Increased Chance\\.");
    private long crateLuckTimestamp = 0L;
    private boolean crateLuckExpectMessage = false;
    private static String lastCrate = "CrateLuck";
    private static String lastCrateLuckProgress = "Unknown";
    private int crateLuckCommandVariance = 0;

    private static SunriseState sunriseState = SunriseState.UNKNOWN;
    private static long sunriseTimestamp = 0L;

    @SubscribeEvent(receiveCanceled = true)
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.customScoreboardSunriseTracker) return;
        if (event.getType() != ChatType.CHAT) return;

        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());

        switch (message) {
            case "(Enchants) SunRise has been Activated if you have Enchant":
                sunriseState = SunriseState.ACTIVE;
                sunriseTimestamp = System.currentTimeMillis();
                break;
            case "(Enchants) SunRise has been Deactivated if you have Enchant":
                sunriseState = SunriseState.INACTIVE;
                sunriseTimestamp = System.currentTimeMillis();
                break;
        }

        if (crateLuckExpectMessage) {
            Matcher matcher = CRATELUCK_REGEX.matcher(message);
            if (matcher.find()) {
                lastCrate = matcher.group(1);
                lastCrateLuckProgress = matcher.group(2);

                crateLuckExpectMessage = false;
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) return;
        if (DankClient.mc.player == null) return;
        if (DankClient.mc.world == null) return;
        if (DankClient.mc.currentScreen != null) return;
        if (!DankClientConfig.customScoreboardCrateLuckTracker) return;

        if (crateLuckTimestamp + DankClientConfig.customScoreboardCrateLuckTrackerDelay * 1000L + crateLuckCommandVariance > System.currentTimeMillis())
            return;

        crateLuckExpectMessage = true;
        DankClient.mc.player.sendChatMessage("/cl");
        updateVariance();
        crateLuckTimestamp = System.currentTimeMillis();
    }

    public static int getPickaxeFortune() {
        if (DankClient.mc.player == null) return -1;
        if (DankClient.mc.player.inventory == null) return -1;

        for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            ItemStack itemStack = DankClient.mc.player.inventory.mainInventory.get(hotbarSlot);
            if (itemStack.getItem() == Items.DIAMOND_PICKAXE && itemStack.hasTagCompound()) {
                NBTTagList tagList = itemStack.getTagCompound().getCompoundTag("display").getTagList("Lore", 8);
                if (tagList != null && tagList.tagCount() > 0) {
                    for (int i = 0; i < tagList.tagCount(); i++) {
                        if (tagList.getStringTagAt(i).startsWith("§7Fortune ")) {
                            return Integer.parseInt(tagList.getStringTagAt(i).substring(10));
                        }
                    }
                }
            }
        }

        return -1;
    }

    private void updateVariance() {
        float varianceFactor = 0.1f;
        int bounds = (int) (DankClientConfig.customScoreboardCrateLuckTrackerDelay * 1000L * varianceFactor);

        Random random = new Random();
        int variance = random.nextInt(bounds);
        variance = variance - bounds / 2;
        crateLuckCommandVariance = variance;
    }

    public static String getCrateLuckData() {
        return lastCrate + ": " + lastCrateLuckProgress;
    }

    private static long getTimeLeft() {
        return ((600L * 1000L + sunriseTimestamp) - System.currentTimeMillis()) / 1000L;
    }

    private static String getTimeLeftFormatted() {
        long timeLeft = getTimeLeft();
        if (timeLeft <= 0) {
            return "0";
        }
        int minutes = (int) (timeLeft / 60);
        String seconds = Long.toString(timeLeft % 60);
        if (minutes == 0) {
            return seconds;
        }
        return minutes + ":" + Strings.padStart(seconds, 2, '0');
    }

    public static String getSunriseData() {
        if (sunriseState == SunriseState.UNKNOWN) {
            return "SunRise: Unknown";
        }
        return "SunRise: " + (sunriseState == SunriseState.ACTIVE ? "§a" : "§c") + getTimeLeftFormatted();
    }

    @SuppressWarnings({"ExecutionException", "IllegalArgumentException"})
    public static List<String> getScoreboard() {
        List<String> lines = new ArrayList<>();
        if (DankClient.mc.world == null) return lines;
        Scoreboard scoreboard = DankClient.mc.world.getScoreboard();
        if (scoreboard == null) return lines;

        ScoreObjective objective = scoreboard.getObjectiveInDisplaySlot(1);
        if (objective == null) return lines;

        Collection<Score> scores = scoreboard.getSortedScores(objective);
        List<Score> list = scores.stream()
                .filter(input -> input != null && input.getPlayerName() != null && !input.getPlayerName()
                        .startsWith("#"))
                .collect(Collectors.toList());

        if (list.size() > 15) {
            scores = Lists.newArrayList(Iterables.skip(list, scores.size() - 15));
        } else {
            scores = list;
        }

        for (Score score : scores) {
            ScorePlayerTeam team = scoreboard.getPlayersTeam(score.getPlayerName());
            lines.add(ScorePlayerTeam.formatPlayerName(team, score.getPlayerName()));
        }

        Collections.reverse(lines);

        return lines;
    }
}
