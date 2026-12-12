package net.mehvahdjukaar.smooth_animations.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.mehvahdjukaar.smooth_animations.ModConfigs;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    //boat can lag behind its rider a few ticks while turning. this is minor
    @ModifyExpressionValue(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;wrapDegrees(F)F", ordinal = 1))
    private float smoothAnim$limitBoatRiderHead(float netHeadYaw, @Local(argsOnly = true) LivingEntity entity) {
        if (ModConfigs.boatRiderHeadFix && entity instanceof Mob mob && mob.getVehicle() instanceof Boat
                && !mob.getType().is(EntityTypeTags.CAN_TURN_IN_BOATS)) {
            return Mth.clamp(netHeadYaw, -mob.getMaxHeadYRot(), mob.getMaxHeadYRot());
        }
        return netHeadYaw;
    }

}
