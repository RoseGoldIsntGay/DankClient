package rosegold.dankclient.modules.mining;

import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.MillisecondEvent;
import rosegold.dankclient.object.Macro;
import rosegold.dankclient.utils.KeyBindUtils;
import rosegold.dankclient.utils.ModUtils;

public class AutoClicker extends Macro {
    private long timestamp = 0;

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!DankClientConfig.autoClicker) return;
        int eventKey = Keyboard.getEventKey();
        if (!Keyboard.getEventKeyState()) {
            if (KeyBindUtils.isKeybindActive(DankClientConfig.autoClickerKeybind, eventKey)) {
                switchEnabled();
                ModUtils.sendMessage((enabled ? "Enabled" : "Disabled") + " Auto Clicker");
            }
        }
    }

    @Override
    protected void resetState() {
        // nothing to reset in here I guess
    }

    @SubscribeEvent
    public void onMillisecond(MillisecondEvent event) {
        if (!DankClientConfig.autoClicker) return;
        if (!enabled) return;
        if (DankClient.mc.player == null) return;
        if (System.currentTimeMillis() - timestamp < DankClientConfig.autoClickerMillisecondDelay) return;
        timestamp = System.currentTimeMillis();

        if (DankClient.mc.objectMouseOver != null) {
            switch (DankClient.mc.objectMouseOver.typeOfHit) {
                case MISS:
                    DankClient.mc.player.swingArm(EnumHand.MAIN_HAND);
                    break;
                case BLOCK:
                    DankClient.mc.player.swingArm(EnumHand.MAIN_HAND);
                    leftClickBlock(DankClient.mc.objectMouseOver.getBlockPos(), DankClient.mc.objectMouseOver.sideHit);
                    break;
            }
        }
    }

    private void leftClickBlock(BlockPos blockPos, EnumFacing enumFacing) {
        DankClient.mc.player.connection.sendPacket(new CPacketPlayerDigging(
                CPacketPlayerDigging.Action.START_DESTROY_BLOCK,
                blockPos,
                enumFacing
        ));
    }
}
