package net.mehvahdjukaar.smooth_animations.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.mehvahdjukaar.smooth_animations.ModConfigs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(MoveControl.class)
public abstract class MoveControlMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/control/MoveControl;rotlerp(FFF)F"))
    private float smoothAnim$limitWalkTurnSpeed(MoveControl instance, float sourceAngle, float targetAngle, float maximumChange,
                                                Operation<Float> original,
                                                @Share("turnLeft") LocalFloatRef turnLeft) {
        if (!ModConfigs.smoothWalkTurning){
            return original.call(instance, sourceAngle, targetAngle, maximumChange);
        }
        float yaw = original.call(instance, sourceAngle, targetAngle, Math.min(maximumChange, 40));
        turnLeft.set(Mth.degreesDifferenceAbs(yaw, targetAngle));
        return yaw;
    }

    @WrapOperation(method = "tick", slice = @Slice(from = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/control/MoveControl;rotlerp(FFF)F")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;setSpeed(F)V", ordinal = 0))
    private void smoothAnim$slowDownWhileTurning(Mob mob, float speed, Operation<Void> original,
                                                 @Share("turnLeft") LocalFloatRef turnLeft) {
        if (!ModConfigs.smoothWalkTurning) {
            original.call(mob, speed);
            return;
        }
        //never fully 0 otherwise it would stop counting as moving and the body stops following
        original.call(mob, speed * Math.max(0.15f, Mth.cos(turnLeft.get() * Mth.DEG_TO_RAD)));
    }

}
