package es.tonicah.vitalis.mixin;

import es.tonicah.vitalis.GesturePose;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void vitalis$gesture(LivingEntity entity, float swing, float amount, float age, float yaw,
                                 float pitch, CallbackInfo ci) {
        // Vanilla's first-person hand pass supplies zero for age.
        if (age > 0 && entity instanceof Player player)
            GesturePose.apply((PlayerModel<?>)(Object)this, player, age);
    }
}
