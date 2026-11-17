package net.mehvahdjukaar.smooth_animations.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.mehvahdjukaar.smooth_animations.common.SinglePlayerTickManager;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.UpdateInterval;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {

    @Unique
    private static final UpdateInterval smoothAnim$EVERY_TICK = UpdateInterval.periodic(1);

    @Shadow
    @Final
    private ServerLevel level;
    @Shadow
    @Final
    private Entity entity;

    @ModifyExpressionValue(method = "sendChanges", at = @At(value = "FIELD",
            target = "Lnet/minecraft/server/level/ServerEntity;updateInterval:Lnet/minecraft/world/entity/UpdateInterval;"))
    private UpdateInterval ss$sendEveryTick(UpdateInterval updateInterval) {
        if (updateInterval == UpdateInterval.NEVER) return updateInterval;
        return SinglePlayerTickManager.isTrueSinglePlayer(level.getServer()) ? smoothAnim$EVERY_TICK : updateInterval;
    }

    @Inject(method = "sendChanges", at = @At("HEAD"), cancellable = true)
    private void smoothAnim$sendAfterEntityTick(CallbackInfo ci) {
        if (SinglePlayerTickManager.isSendingDeferredChanges()) {
            if (entity.isRemoved()) {
                ci.cancel();
            }
            return;
        }

        if (SinglePlayerTickManager.shouldDeferSetChanges((ServerEntity) (Object) this, entity)) {
            ci.cancel();
        }
    }
}
