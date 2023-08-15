package rosegold.dankclient.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MouseHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rosegold.dankclient.modules.qol.InventoryTweaks;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Redirect(method = "setIngameNotInFocus", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MouseHelper;ungrabMouseCursor()V"))
    private void ungrabMouseCursor(MouseHelper instance) {
        if (InventoryTweaks.shouldResetMouse()) {
            Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
        }
        Mouse.setGrabbed(false);
    }
}
