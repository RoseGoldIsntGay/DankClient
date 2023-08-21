package rosegold.dankclient.mixin;

import net.minecraft.world.storage.WorldInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import rosegold.dankclient.config.DankClientConfig;

@Mixin(WorldInfo.class)
public class WorldInfoMixin {
    @Shadow
    private long worldTime;

    /**
     * @author RoseGold
     * @reason to return custom time
     */
    @Overwrite
    public long getWorldTime() {
        if (DankClientConfig.darkMode) {
            return 18000;
        }

        return worldTime;
    }
}
