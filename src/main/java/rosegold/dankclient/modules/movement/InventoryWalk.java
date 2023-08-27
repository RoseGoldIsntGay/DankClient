package rosegold.dankclient.modules.movement;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiCommandBlock;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiEditCommandBlockMinecart;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MovementInput;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.InputUpdateEvent;

public class InventoryWalk {
    @SubscribeEvent
    public void onPlayerUpdate(InputUpdateEvent event) {
        if (!DankClientConfig.inventoryWalk) return;
        if (!allowMovementInScreen(DankClient.mc.currentScreen)) return;
        KeyBinding.updateKeyBindState();
        KeyBinding.setKeyBindState(DankClient.mc.gameSettings.keyBindDrop.getKeyCode(), false);
        manualTickMovement(event.getMovementInput(), DankClient.mc.player.isSneaking() || DankClient.mc.player.isInWater(), DankClient.mc.player.isSpectator());
        DankClient.mc.player.setSprinting(rawIsKeyDown(DankClient.mc.gameSettings.keyBindSprint));
        DankClient.mc.player.setSneaking(rawIsKeyDown(DankClient.mc.gameSettings.keyBindSneak));
    }

    private void manualTickMovement(MovementInput input, boolean slow, boolean noDampening) {
        input.forwardKeyDown = rawIsKeyDown(DankClient.mc.gameSettings.keyBindForward);
        input.backKeyDown = rawIsKeyDown(DankClient.mc.gameSettings.keyBindBack);
        input.leftKeyDown = rawIsKeyDown(DankClient.mc.gameSettings.keyBindLeft);
        input.rightKeyDown = rawIsKeyDown(DankClient.mc.gameSettings.keyBindRight);
        if (input.forwardKeyDown != input.backKeyDown) {
            input.field_192832_b = (float) (input.forwardKeyDown ? 1 : -1);
        }
        input.moveStrafe = input.leftKeyDown == input.rightKeyDown ? 0.0f : (float) (input.leftKeyDown ? 1 : -1);
        input.jump = rawIsKeyDown(DankClient.mc.gameSettings.keyBindJump);
        rawIsKeyDown(DankClient.mc.gameSettings.keyBindSneak);
        input.sneak = false;
        if (!noDampening && slow) {
            input.moveStrafe = (float) ((double) input.moveStrafe * 0.3);
            input.field_192832_b = (float) ((double) input.field_192832_b * 0.3);
        }
    }

    public static boolean rawIsKeyDown(KeyBinding key) {
        try {
            return ObfuscationReflectionHelper.getPrivateValue(KeyBinding.class, key, "field_74513_e");
        } catch (Exception var2) {
            System.out.println("Failed to access KeyBinding.pressed on \"" + key + "\": " + var2.getMessage());
            var2.printStackTrace();
            return false;
        }
    }

    public static boolean allowMovementInScreen(GuiScreen screen) {
        return screen != null && !(screen instanceof GuiChat) && !(screen instanceof GuiCommandBlock) && !(screen instanceof GuiEditCommandBlockMinecart) && !(screen instanceof GuiEditSign);
    }
}
