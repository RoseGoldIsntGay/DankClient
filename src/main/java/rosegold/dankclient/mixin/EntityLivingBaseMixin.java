package rosegold.dankclient.mixin;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rosegold.dankclient.config.DankClientConfig;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {
    @Shadow
    public abstract boolean isPotionActive(Potion potionIn);

    @Shadow
    public abstract PotionEffect getActivePotionEffect(Potion potionIn);

    @Inject(method = "getArmSwingAnimationEnd()I", at = @At("HEAD"), cancellable = true)
    public void adjustSwingLength(CallbackInfoReturnable<Integer> cir) {
        if (!DankClientConfig.customAnimations) return;

        int length = DankClientConfig.ignoreHaste ? 6 : isPotionActive(MobEffects.HASTE) ?
                6 - (1 + getActivePotionEffect(MobEffects.HASTE).getAmplifier()) :
                (isPotionActive(MobEffects.MINING_FATIGUE) ?
                        6 + (1 + getActivePotionEffect(MobEffects.MINING_FATIGUE).getAmplifier()) * 2 :
                        6);

        cir.setReturnValue(Math.max((int) (length * Math.exp(-DankClientConfig.customSwingSpeed)), 1));
    }
}
