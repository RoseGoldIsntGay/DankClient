package rosegold.dankclient.modules.mining;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.MillisecondEvent;
import rosegold.dankclient.modules.qol.MovementMacroRecapLogger;
import rosegold.dankclient.modules.render.CustomScoreboard;
import rosegold.dankclient.modules.webhook.MovementMacroWebhook;
import rosegold.dankclient.object.Corner;
import rosegold.dankclient.object.CornerList;
import rosegold.dankclient.object.Macro;
import rosegold.dankclient.object.MovementRecap;
import rosegold.dankclient.utils.*;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class MovementMacro extends Macro {
    public static MovementMacro INSTANCE;
    public static HashSet<CornerList> allPaths = new HashSet<>();
    private static int index = -1;
    private enum MovementMacroState {
        ROTATE,
        FLY,
        PAUSED;

        public boolean forced = false;
    }
    private static MovementMacroState state = MovementMacroState.ROTATE;
    private long timestamp;
    private long lastRotatedTimestamp;
    private static long resetMineTimestamp;
    private static long timeUntilReset;
    private static long lastReportTimestamp;
    private static int breakPacketsSent = 0;
    private long lastBreakSent;
    private static MovementRecap session = new MovementRecap();
    private final Pattern RESET_MINE_TIME_REGEX = Pattern.compile("You must wait (?:(\\d)m )?(?:(\\d{1,2})s )?to reset mine again.");
    private final Pattern CBP_ADDED_COLORED_REGEX = Pattern.compile("§7\\(§b§l/CBP§7\\) §aAdded: §7x(\\d+) ([§\\w-]+)§d-§fCrate");
    private static final HashMap<String, Integer> cratesMined = new HashMap<>();
    private static final String[] crateTypes = {
            "§bCommon",
            "§dUn§bCommon",
            "§cRare",
            "§dUltra§cRare",
            "§6Legendary",
            "§dUltra§6Legendary",
            "§f§lP§b§lu§f§lr§b§le",
            "§d§lU§f§ll§d§lt§f§lr§d§la§f§lP§b§lu§f§lr§b§le",
            "§f§lD§a§la§f§ln§a§lk",
            "§d§lU§f§ll§d§lt§f§lr§d§la§f§lD§a§la§f§ln§a§lk",
            "§e§lOG",
            "§d§lU§f§ll§d§lt§f§lr§d§la§e§lOG",
            "§5§lM§f§la§5§ls§f§lt§5§le§f§lr§e§lOG",
            "§6§lImmortal",
            "§d§lT§f§lh§d§le§f-§a§lD§f§la§a§ln§f§lk§a§le§f§ls§a§lt",
            "§d§lT§f§lh§d§le§f-§e§l2nd§a§lD§f§la§a§ln§f§lk§a§le§f§ls§a§lt",
            "§d§lT§f§lh§d§le§f-§b§lMost§a§lD§f§la§a§ln§f§lk§a§le§f§ls§a§lt"
    };

    public MovementMacro() {
        INSTANCE = this;
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!DankClientConfig.movementMacro) return;
        int eventKey = Keyboard.getEventKey();
        if (!Keyboard.getEventKeyState()) {
            if (KeyBindUtils.isKeybindActive(DankClientConfig.movementMacroKeybind, eventKey)) {
                if (enabled) {
                    MovementMacroWebhook.sendWebhook(getMovementMacroData());
                    session.crates = calculateCratesTowardsGoal(12);
                    session.fortune = CustomScoreboard.getPickaxeFortune() - session.fortune;
                    MovementMacroRecapLogger.INSTANCE.addSession(session);
                }
                switchEnabled();
                ModUtils.sendMessage((enabled ? "Enabled" : "Disabled") + " Movement Macro");
            }
            if (KeyBindUtils.isKeybindActive(DankClientConfig.movementMacroAddCornerKeybind, eventKey)) {
                if (DankClient.mc.objectMouseOver != null && DankClient.mc.objectMouseOver.typeOfHit == RayTraceResult.Type.BLOCK) {
                    addBlockToPath(DankClient.mc.objectMouseOver.getBlockPos());
                    saveConfig();
                } else {
                    ModUtils.sendMessage("Invalid block!");
                }
            }
            if (KeyBindUtils.isKeybindActive(DankClientConfig.movementMacroPause, eventKey)) {
                if (state == MovementMacroState.PAUSED) unpause();
                else pause();
            }
        }
    }

    @Override
    protected void resetState() {
        state = MovementMacroState.ROTATE;
        index = -1;
        timeUntilReset = 0;
        resetMineTimestamp = 0;
        session = new MovementRecap();
        session.start = System.currentTimeMillis();
        session.fortune = CustomScoreboard.getPickaxeFortune();
        cratesMined.clear();
        breakPacketsSent = 0;
        KeyBinding.setKeyBindState(DankClient.mc.gameSettings.keyBindForward.getKeyCode(), false);
        if (DankClientConfig.movementMacroUngrabMouse) {
            KeyBindUtils.mouseUnGrabbed(enabled);
        }
    }

    @SubscribeEvent(receiveCanceled = true)
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.movementMacro) return;
        if (event.getType() != ChatType.CHAT) return;
        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());
        if (message.startsWith("(DankMines) Attempting to reset ")) {
            resetMineTimestamp = System.currentTimeMillis();
            timeUntilReset = 180000;
        } else {
            Matcher cbpAddedColoredMatcher = CBP_ADDED_COLORED_REGEX.matcher(event.getMessage().getFormattedText().replaceAll("§r", ""));
            Matcher resetMineTimeMatcher = RESET_MINE_TIME_REGEX.matcher(message);

            if (resetMineTimeMatcher.find()) {
                int totalSeconds = 0;
                if (resetMineTimeMatcher.group(1) != null) {
                    totalSeconds += Integer.parseInt(resetMineTimeMatcher.group(1)) * 60;
                }
                if (resetMineTimeMatcher.group(2) != null) {
                    totalSeconds += Integer.parseInt(resetMineTimeMatcher.group(2));
                }

                timeUntilReset = totalSeconds * 1000L;
            }

            if (cbpAddedColoredMatcher.find()) {
                int crateCount = Integer.parseInt(cbpAddedColoredMatcher.group(1));
                String crateType = cbpAddedColoredMatcher.group(2);

                if (cratesMined.containsKey(crateType)) {
                    cratesMined.put(crateType, cratesMined.get(crateType) + crateCount);
                } else {
                    cratesMined.put(crateType, crateCount);
                }
            }
        }
    }

    public void pause() {
        state = MovementMacroState.PAUSED;
        state.forced = true;
        KeyBinding.setKeyBindState(DankClient.mc.gameSettings.keyBindForward.getKeyCode(), false);
    }

    public void unpause() {
        state = MovementMacroState.FLY;
        state.forced = false;
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!DankClientConfig.movementMacro) return;
        CornerList activeList = getActiveList();
        if (activeList == null) return;
        if (activeList.corners.isEmpty()) return;

        GlStateManager.blendFunc(770, 771);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.disableAlpha();
        GlStateManager.depthMask(false);
        GlStateManager.disableLighting();

        GL11.glTranslated(-DankClient.mc.getRenderManager().viewerPosX, -DankClient.mc.getRenderManager().viewerPosY, -DankClient.mc.getRenderManager().viewerPosZ);
        GlStateManager.color(1, 0, 0, 0.5f);

        for (List<BlockPos> blocks : Lists.partition(activeList.corners.values().stream().map(Corner::getBlockPos).collect(Collectors.toList()), 512)) {
            RenderUtils.renderEspBlocks(blocks);
        }

        GL11.glTranslated(DankClient.mc.getRenderManager().viewerPosX, DankClient.mc.getRenderManager().viewerPosY, DankClient.mc.getRenderManager().viewerPosZ);

        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();

        for (Map.Entry<Integer, Corner> entry : activeList.corners.entrySet()) {
            RenderUtils.renderWaypointText(entry.getKey().toString(), entry.getValue().getBlockPos(), event.getPartialTicks());
        }
    }

    @SubscribeEvent
    public void onMillisecond(MillisecondEvent event) {
        if (!DankClientConfig.movementMacro) return;
        if (!enabled) return;
        if (state == MovementMacroState.PAUSED) return;
        if (DankClient.mc.currentScreen != null) return;
        if (DankClient.mc.player == null) return;

        if (System.currentTimeMillis() - lastBreakSent > DankClientConfig.movementMacroBreakDelay) {
            if (DankClient.mc.objectMouseOver != null && DankClient.mc.objectMouseOver.typeOfHit == RayTraceResult.Type.BLOCK) {
                breakPacketsSent++;
                lastBreakSent = System.currentTimeMillis();
                DankClient.mc.player.swingArm(EnumHand.MAIN_HAND);
                leftClickBlock(DankClient.mc.objectMouseOver.getBlockPos(), DankClient.mc.objectMouseOver.sideHit);
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!DankClientConfig.movementMacro) return;
        if (!enabled) return;
        if (DankClient.mc.player == null) return;
        if (event.phase == TickEvent.Phase.START) return;
        CornerList activeList = getActiveList();
        if (activeList == null) return;
        if (activeList.corners.isEmpty()) return;

        if (state == MovementMacroState.PAUSED) {
            if (!state.forced) unpause();
            return;
        }

        int nextIndex = activeList.getNextIndex(index);

        if (!DankClientConfig.movementMacroUnpressForwardsOnCornerTurn) {
            KeyBinding.setKeyBindState(DankClient.mc.gameSettings.keyBindForward.getKeyCode(), false);
        }
        DankClient.mc.player.inventory.currentItem = DankClientConfig.movementMacroPickaxeSlot - 1;

        if (DankClientConfig.movementMacroAutoResetMine && timeUntilReset - (System.currentTimeMillis() - resetMineTimestamp) < 0) {
            DankClient.mc.player.sendChatMessage("/rm");
            DankClient.mc.player.sendChatMessage("/rm");
            resetMineTimestamp = System.currentTimeMillis();
            timeUntilReset = 180000;
        }

        switch (state) {
            case ROTATE:
                RotationUtils.smoothLook(RotationUtils.getRotation(activeList.corners.get(nextIndex).getBlockPos()), DankClientConfig.movementMacroRotationDelay, true, false);
                state = MovementMacroState.FLY;
                timestamp = System.currentTimeMillis();
                break;
            case FLY:
                if (System.currentTimeMillis() - timestamp > DankClientConfig.movementMacroRotationDelay + 100) {
                    KeyBinding.setKeyBindState(DankClient.mc.gameSettings.keyBindForward.getKeyCode(), true);
                    double dist = activeList.corners.get(nextIndex).getBlockPos().distanceSq(DankClient.mc.player.getPosition());
                    if (dist < 9) {
                        state = MovementMacroState.ROTATE;
                        timestamp = System.currentTimeMillis();
                        index = nextIndex;
                    } else if (dist > 25) {
                        if (System.currentTimeMillis() - lastRotatedTimestamp > DankClientConfig.movementMacroRotationDelay + DankClientConfig.movementMacroRotationFixDelay) {
                            lastRotatedTimestamp = System.currentTimeMillis();
                            RotationUtils.smoothLook(RotationUtils.getRotation(activeList.corners.get(nextIndex).getBlockPos()), DankClientConfig.movementMacroRotationDelay, true, false);
                        }
                    }
                }
                break;
        }
    }

    public static void minuteRecap(BigDecimal money, String tokens, String crates, String keys, String blocks, String swings) {
        if (!DankClientConfig.movementMacro) return;
        if (!INSTANCE.enabled) return;
        if (DankClient.mc.player == null) return;

        session.moneyGained = session.moneyGained.add(money);
        session.swings += Integer.parseInt(swings);
        session.reports++;
        session.tokens += Double.parseDouble(tokens.replaceAll(",", ""));
        session.blocks += Integer.parseInt(blocks.replaceAll(",", ""));
        lastReportTimestamp = System.currentTimeMillis();
    }

    public static void rankupMoneySpent(BigDecimal money) {
        if (!DankClientConfig.movementMacro) return;
        if (!INSTANCE.enabled) return;
        if (DankClient.mc.player == null) return;

        session.moneySpent = session.moneySpent.add(money);
    }

    public static void randomMoneyGained(BigDecimal money) {
        if (!DankClientConfig.movementMacro) return;
        if (!INSTANCE.enabled) return;
        if (DankClient.mc.player == null) return;

        session.randomMoneyGained = session.randomMoneyGained.add(money);
    }

    public static List<String> getMovementMacroData() {
        List<String> lines = new ArrayList<>();

        if (!DankClientConfig.movementMacro) return lines;
        if (!INSTANCE.enabled) return lines;

        session.duration = System.currentTimeMillis() - session.start;

        lines.add("Movement Macro State: " + state);
        lines.add("Index: " + index);
        lines.add("Time Until Reset Mine: " + StringUtils.millisecondFormatTime(timeUntilReset - (System.currentTimeMillis() - resetMineTimestamp)));

        if (DankClientConfig.movementMacroCrateProfitTracker) {
            long totalCrates = INSTANCE.calculateCratesTotal();

            int index = 0;
            for (String crateType : crateTypes) {
                if (cratesMined.containsKey(crateType)) {
                    lines.add(crateType + "§r§f: " + cratesMined.get(crateType) + " (" + Math.round(Math.pow(4, index) * cratesMined.get(crateType) * 10000f / totalCrates) / 100f + "%)");
                }
                index++;
            }

            double crates = INSTANCE.calculateCratesTowardsGoal(totalCrates, DankClientConfig.movementMacroCalculateProgressToCrate);
            lines.add(crates + " " + crateTypes[DankClientConfig.movementMacroCalculateProgressToCrate]);
        }
        lines.add("Uptime: " + StringUtils.millisecondFormatTime(session.duration));
        lines.add("Uptime Today: " + StringUtils.millisecondFormatTime(session.duration + MovementMacroRecapLogger.INSTANCE.total.duration));

        return lines;
    }

    public static List<String> getMiningData() {
        List<String> lines = new ArrayList<>();

        if (!DankClientConfig.movementMacro) return lines;
        if (!INSTANCE.enabled) return lines;

        lines.add("Blocks Mined: " + StringUtils.truncateNumber(String.valueOf(session.blocks)));
        lines.add("Break Packets Per Minute: " + Math.round((float) breakPacketsSent / (System.currentTimeMillis() - session.start) * 1000 * 60));
        lines.add("Swings Per Minute: " + Math.round((float) session.swings / (lastReportTimestamp - session.start) * 1000 * 60));
        lines.add("Tokens Per Minute: " + StringUtils.truncateNumber(String.valueOf(Math.round(session.tokens / (lastReportTimestamp - session.start) * 1000 * 60))));
        lines.add("Fortune Gained: " + (CustomScoreboard.getPickaxeFortune() - session.fortune));
        if (!session.moneyGained.equals(BigDecimal.ZERO)) {
            lines.add("$ Gained: " + StringUtils.truncateNumber(session.moneyGained.toString()));
        }
        if (!session.randomMoneyGained.equals(BigDecimal.ZERO)) {
            lines.add("RM Gained: " + StringUtils.truncateNumber(session.randomMoneyGained.toString()));
        }
        if (!session.moneySpent.equals(BigDecimal.ZERO)) {
            lines.add("AR $ Spent: " + StringUtils.truncateNumber(session.moneySpent.toString()));
        }

        return lines;
    }

    private void leftClickBlock(BlockPos blockPos, EnumFacing enumFacing) {
        DankClient.mc.player.connection.sendPacket(new CPacketPlayerDigging(
                CPacketPlayerDigging.Action.START_DESTROY_BLOCK,
                blockPos,
                enumFacing
        ));
        DankClient.mc.world.setBlockToAir(blockPos);
    }

    private long calculateCratesTotal() {
        long result = 0;
        for (Map.Entry<String, Integer> entry : cratesMined.entrySet()) {
            result += (long) Math.pow(4, Arrays.asList(crateTypes).indexOf(entry.getKey())) * entry.getValue();
        }
        return result;
    }

    private double calculateCratesTowardsGoal(int crateType) {
        long total = calculateCratesTotal();
        return calculateCratesTowardsGoal(total, crateType);
    }

    private double calculateCratesTowardsGoal(long total, int crateType) {
        long goal = (long) Math.pow(4, crateType);
        return Math.round((double) total / goal * 1000d) / 1000d;
    }

    public static BlockPos addBlockToPath(BlockPos blockPos) {
        CornerList cornerList = getActiveList();

        if (cornerList != null) {
            Corner corner = new Corner("", blockPos);
            if (cornerList.corners.containsValue(corner)) {
                int i = 0;
                for (int index : cornerList.corners.keySet()) {
                    if (cornerList.corners.get(index).equals(corner)) {
                        i = index;
                    }
                }

                cornerList.corners.remove(i);
                return null;
            } else {
                int emptyIndex = cornerList.getEmptyIndex();
                cornerList.corners.put(emptyIndex, new Corner(emptyIndex + "", blockPos));
                return blockPos;
            }
        }

        return null;
    }

    private static CornerList getActiveList() {
        for (CornerList cornerList : allPaths) {
            if (cornerList.enabled) return cornerList;
        }

        return null;
    }

    public static void saveConfig() {
        try {
            Files.write(Paths.get("./config/" + DankClient.MODID + "/movementMacroCorners.json"), new Gson().toJson(allPaths).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ioException) {
            ioException.printStackTrace();
            ModUtils.sendMessage("Failed saving Gemstone Macro path!");
        }
    }

    public static void loadConfig() {
        try {
            Path path = Paths.get("./config/" + DankClient.MODID + "/movementMacroCorners.json");
            if (new File(path.toUri()).exists()) {
                allPaths = new Gson().fromJson(new String(Files.readAllBytes(path)), new TypeToken<HashSet<CornerList>>() {
                }.getType());
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }
}
