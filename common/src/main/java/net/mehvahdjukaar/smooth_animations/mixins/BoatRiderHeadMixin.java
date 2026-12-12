package net.mehvahdjukaar.smooth_animations.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.mehvahdjukaar.smooth_animations.ModConfigs;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Boat.class)
public abstract class BoatRiderHeadMixin {

    //Fixes a very annoying issues with boat riders where their head rot is same as the one they had when getting in
    //boats copy the entity yRot into their head every tick. this is fine for players but mobs aim theirs with LookControl
    //in other words they are trying to look around but the boat undoes it every tick
    //their yrot remains how it is in vanilla, this is not used for rnedering so its mostly fine. It remains relative to the boat from the moment it entered
    @WrapMethod(method = "positionRider(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity$MoveFunction;)V")
    private void smoothAnim$fixMobHeadYaw(Entity passenger, Entity.MoveFunction callback, Operation<Void> original) {
        if (!ModConfigs.boatRiderHeadFix || !(passenger instanceof Mob mob) || mob.getType().is(EntityTypeTags.CAN_TURN_IN_BOATS)) {
            original.call(passenger, callback);
            return;
        }
        float head = mob.yHeadRot;
        original.call(passenger, callback);

        //server only. the client keeps what server sent
        if (!mob.level().isClientSide) {
            head += Mth.wrapDegrees(mob.yBodyRot - mob.yBodyRotO);
            head = Mth.rotateIfNecessary(head, mob.yBodyRot, mob.getMaxHeadYRot());
        }
        mob.setYHeadRot(head);
    }


}
