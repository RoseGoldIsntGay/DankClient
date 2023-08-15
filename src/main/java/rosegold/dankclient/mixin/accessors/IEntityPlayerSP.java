package rosegold.dankclient.mixin.accessors;

import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityPlayerSP.class)
public interface IEntityPlayerSP {
    @Accessor
    float getLastReportedYaw();

    @Accessor
    float getLastReportedPitch();

    @Accessor
    double getLastReportedPosX();

    @Accessor
    double getLastReportedPosZ();
}