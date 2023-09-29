package rosegold.dankclient.mixin;

import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import rosegold.dankclient.utils.ModUtils;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {
    @Shadow private int cloudTickCounter;

    @Shadow protected abstract void cleanupDamagedBlocks(Iterator<DestroyBlockProgress> iteratorIn);

    @Shadow @Final private Map<Integer, DestroyBlockProgress> damagedBlocks;

    @Shadow @Final private Set<BlockPos> setLightUpdates;

    @Shadow private ChunkRenderDispatcher renderDispatcher;

    @Shadow private Set<RenderChunk> chunksToUpdate;

    @Shadow protected abstract void markBlocksForUpdate(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean updateImmediately);

    /**
     * @author minecraft
     * @reason crash patch
     */
    @Overwrite
    public void updateClouds() {
        cloudTickCounter++;
        if (cloudTickCounter % 20 == 0) {
            cleanupDamagedBlocks(damagedBlocks.values().iterator());
        }
        try {
            if (!setLightUpdates.isEmpty() && !renderDispatcher.hasNoFreeRenderBuilders() && chunksToUpdate.isEmpty()) {
                Iterator<BlockPos> iterator = setLightUpdates.iterator();
                while (iterator.hasNext()) {
                    BlockPos blockpos = iterator.next();
                    int x = blockpos.getX();
                    int y = blockpos.getY();
                    int z = blockpos.getZ();

                    markBlocksForUpdate(
                            x - 1,
                            y - 1,
                            z - 1,
                            x + 1,
                            y + 1,
                            z + 1,
                            false
                    );

                    iterator.remove();
                }
            }
        } catch (ConcurrentModificationException e) {
            ModUtils.sendMessage("Caught CME in updateClouds() function");
            e.printStackTrace();
        }
    }
}
