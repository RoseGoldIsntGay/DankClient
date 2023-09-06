package rosegold.dankclient.mixin;

import net.minecraft.network.PacketBuffer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rosegold.dankclient.events.ChunkLoadEvent;

@Mixin(Chunk.class)
public abstract class ChunkMixin {
    @Inject(method = "read", at = @At("RETURN"))
    public void onFillChunk(PacketBuffer buf, int availableSections, boolean groundUpContinuous, CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new ChunkLoadEvent((Chunk) (Object) this));
    }
}
