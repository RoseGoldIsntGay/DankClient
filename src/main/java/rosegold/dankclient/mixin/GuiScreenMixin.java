package rosegold.dankclient.mixin;

import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rosegold.dankclient.events.ButtonsDrawnEvent;

@Mixin(GuiScreen.class)
public class GuiScreenMixin {
    @Inject(method = "drawScreen", at = @At("RETURN"))
    public void postDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new ButtonsDrawnEvent((GuiScreen) (Object) this));
    }
}
