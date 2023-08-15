package rosegold.dankclient.mixin;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;

@Mixin(GuiChat.class)
public class GuiChatMixin {
    @Redirect(method = "handleMouseInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiNewChat;scroll(I)V"))
    private void scroll(GuiNewChat instance, int amount) {
        if (!DankClientConfig.inventoryTweaksHoldShiftToScrollTooltips || !GuiScreen.isShiftKeyDown()) {
            DankClient.mc.ingameGUI.getChatGUI().scroll(amount);
        }
    }
}
