package net.mehvahdjukaar.smooth_animations.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.mehvahdjukaar.smooth_animations.common.SinglePlayerTickManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.AbstractInterpolationHandler;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({LinearInterpolationHandler.class, SteppedInterpolationHandler.class})
public abstract class InterpolationHandlerMixin extends AbstractInterpolationHandler {

    protected InterpolationHandlerMixin(Entity entity, int interpolationSteps) {
        super(entity, interpolationSteps);
    }

    @ModifyExpressionValue(method = "startInterpolating", at = @At(value = "FIELD",
            target = "interpolationSteps:I"))
    private int smoothAnim$stopTPLerp(int steps) {
        //displays seem to get their steps from teleport_duration, leave those to the map makers
        if (entity instanceof Display) return steps;

        return SinglePlayerTickManager.isTrueSinglePlayer(Minecraft.getInstance().getSingleplayerServer()) ? 1 : steps;
    }
}
