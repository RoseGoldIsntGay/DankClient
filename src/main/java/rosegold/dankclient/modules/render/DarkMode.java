package rosegold.dankclient.modules.render;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class DarkMode {
    public static void modifyGetModelForState(BlockRendererDispatcher dispatcher, IBlockState state, CallbackInfoReturnable<IBakedModel> cir) {
        if (state.getBlock() == Blocks.DIAMOND_BLOCK || state.getBlock() == Blocks.DIAMOND_ORE) {
            cir.setReturnValue(dispatcher.getModelForState(Blocks.STAINED_GLASS.getStateFromMeta(7)));
        }
    }
}
