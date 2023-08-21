package rosegold.dankclient.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.block.model.IBakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.modules.render.DarkMode;

@Mixin(BlockRendererDispatcher.class)
public class BlockRendererDispatcherMixin {
    @Inject(method = "getModelForState", at = @At("RETURN"), cancellable = true)
    private void modifyGetModelForState(IBlockState state, CallbackInfoReturnable<IBakedModel> cir) {
        if (DankClientConfig.darkMode) DarkMode.modifyGetModelForState((BlockRendererDispatcher) (Object) this, state, cir);
    }
}
