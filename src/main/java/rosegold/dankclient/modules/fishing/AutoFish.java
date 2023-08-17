package rosegold.dankclient.modules.fishing;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Tuple;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.FontUtils;
import rosegold.dankclient.utils.KeyBindUtils;
import rosegold.dankclient.utils.ModUtils;
import rosegold.dankclient.utils.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AutoFish {
    private enum AutoFishState {
        THROWING,
        IN_WATER,
        FISH_BITE
    }

    private AutoFishState autoFishState = AutoFishState.THROWING;
    private boolean fishDetected;
    private long timestamp;
    private long startedTimestamp;
    private boolean enabled;
    private final Pattern KBP_ADDED_REGEX = Pattern.compile("\\(/KBP\\) Added: x(\\d+) ([\\w+]+) \\(Crate Key\\)");
    private final HashMap<String, Integer> keysFished = new HashMap<>();

    @SubscribeEvent(receiveCanceled = true)
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.autoFish) return;
        if (event.getType() != ChatType.CHAT) return;
        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());
        Matcher matcher = KBP_ADDED_REGEX.matcher(message);

        if (matcher.find() && matcher.group(1) != null && matcher.group(2) != null) {
            int keyCount = Integer.parseInt(matcher.group(1));
            String keyType = matcher.group(2);

            if (keysFished.containsKey(keyType)) {
                keysFished.put(keyType, keysFished.get(keyType) + keyCount);
            } else {
                keysFished.put(keyType, keyCount);
            }
        }
    }

    @SubscribeEvent
    public void onSoundPlayed(PlaySoundEvent event) {
        if (!DankClientConfig.autoFish) return;
        if (!enabled) return;
        if (SoundEvents.ENTITY_BOBBER_SPLASH.getSoundName() == event.getSound().getSoundLocation()) {
            bobberSplash(event.getSound().getXPosF(), event.getSound().getYPosF(), event.getSound().getZPosF());
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!DankClientConfig.autoFish) return;
        int eventKey = Keyboard.getEventKey();
        if (!Keyboard.getEventKeyState()) {
            if (KeyBindUtils.isKeybindActive(DankClientConfig.autoFishKeybind, eventKey)) {
                enabled = !enabled;
                ModUtils.sendMessage((enabled ? "Enabled" : "Disabled") + " Auto Fish");
                if (DankClientConfig.autoFishUngrabMouse) {
                    KeyBindUtils.mouseUnGrabbed(enabled);
                }
                startedTimestamp = System.currentTimeMillis();
                keysFished.clear();
                fishDetected = false;
                timestamp = 0;
                autoFishState = AutoFishState.THROWING;
            }
        }
    }

    @SubscribeEvent
    public void onOverlayRender(RenderGameOverlayEvent.Post event) {
        if (!DankClientConfig.autoFish) return;
        if (!enabled) return;
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            FontUtils.drawScaledString("Auto Fish State: " + autoFishState, 1, 80, 40, true);
            int yHeight = 50;
            if (DankClientConfig.autoFishKeyProfitTracker) {
                for (Map.Entry<String, Integer> entry : keysFished.entrySet()) {
                    FontUtils.drawScaledString(entry.getKey() + ": " + entry.getValue(), 1, 80, yHeight, true);
                    yHeight += 10;
                }
            }
            FontUtils.drawScaledString("Uptime: " + StringUtils.millisecondFormatTime(System.currentTimeMillis() - startedTimestamp), 1, 80, yHeight, true);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!DankClientConfig.autoFish) return;
        if (!enabled) return;
        if (DankClient.mc.currentScreen != null) return;
        if (event.phase == TickEvent.Phase.START) return;

        DankClient.mc.player.inventory.currentItem = DankClientConfig.autoFishRodSlot - 1;

        switch (autoFishState) {
            case THROWING:
                if (DankClient.mc.player.fishEntity == null) {
                    if (System.currentTimeMillis() - timestamp > 200) {
                        DankClient.mc.playerController.processRightClick(
                                DankClient.mc.player,
                                DankClient.mc.world,
                                EnumHand.MAIN_HAND
                        );
                        timestamp = System.currentTimeMillis();
                        autoFishState = AutoFishState.IN_WATER;
                    }
                } else if (System.currentTimeMillis() - timestamp > 1000) {
                    DankClient.mc.playerController.processRightClick(
                            DankClient.mc.player,
                            DankClient.mc.world,
                            EnumHand.MAIN_HAND
                    );
                    timestamp = System.currentTimeMillis();
                }
                break;
            case IN_WATER:
                if (DankClient.mc.player.fishEntity != null) {
                    if (System.currentTimeMillis() - DankClientConfig.autoFishCastTimeout * 1000L > timestamp) {
                        ModUtils.sendMessage("It's been 10 seconds an no fish was caught, recasting");
                        timestamp = System.currentTimeMillis();
                        autoFishState = AutoFishState.FISH_BITE;
                    }

                    if (isHookInWater() && fishDetected) {
                        timestamp = System.currentTimeMillis();
                        autoFishState = AutoFishState.FISH_BITE;
                    }
                } else {
                    if (System.currentTimeMillis() - 2000 > timestamp) {
                        ModUtils.sendMessage("It's been 2 seconds an no bobber was found, recasting");
                        timestamp = System.currentTimeMillis();
                        autoFishState = AutoFishState.FISH_BITE;
                    }
                }
                break;
            case FISH_BITE:
                DankClient.mc.playerController.processRightClick(
                        DankClient.mc.player,
                        DankClient.mc.world,
                        EnumHand.MAIN_HAND
                );
                timestamp = System.currentTimeMillis();
                autoFishState = AutoFishState.THROWING;
                fishDetected = false;
                break;
        }
    }

    private void bobberSplash(float x, float y, float z) {
        if (isHookInWater()) {
            EntityFishHook fishHook = DankClient.mc.player.fishEntity;
            assert fishHook != null;
            double dist = fishHook.getDistance(x, fishHook.posY, z);
            if (dist < 2) {
                fishDetected = true;
            }
        }
    }

    private boolean isHookInWater() {
        if (DankClient.mc.player == null || DankClient.mc.player.fishEntity == null) return false;
        IBlockState blockState = DankClient.mc.world.getBlockState(new BlockPos(DankClient.mc.player.fishEntity));
        Vec3d hookPosition = DankClient.mc.player.fishEntity.getPositionVector();
        IBlockState blockStateDown = DankClient.mc.world.getBlockState(new BlockPos(hookPosition.subtract(0, 0.25, 0)));
        return blockState.getMaterial() == Material.WATER || blockStateDown.getMaterial() == Material.WATER;
    }
}
