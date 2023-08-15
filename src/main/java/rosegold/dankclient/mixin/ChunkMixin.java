package rosegold.dankclient.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rosegold.dankclient.events.BlockChangeEvent;
import rosegold.dankclient.events.ChunkLoadEvent;

@Mixin(Chunk.class)
public abstract class ChunkMixin {
    @Shadow
    public abstract IBlockState getBlockState(BlockPos paramBlockPos);


    @Inject(method = "setBlockState", at = @At("HEAD"))
    public void onBlockSet(BlockPos pos, IBlockState state, CallbackInfoReturnable<IBlockState> cir) {
        IBlockState old = getBlockState(pos);
        if (state != old) MinecraftForge.EVENT_BUS.post(new BlockChangeEvent(pos, old, state));
    }

    @Inject(method = "read", at = @At("RETURN"))
    public void onFillChunk(PacketBuffer buf, int availableSections, boolean groundUpContinuous, CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new ChunkLoadEvent((Chunk) (Object) this));
    }
}
