package es.tonicah.vitalis;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

public final class GesturePose {
    private GesturePose() {}

    public static void apply(PlayerModel<?> model, Player player, float age) {
        var motion = GesturePayload.motion(player);
        if (motion == null || !player.isAlive() || player.isSpectator() || player.isSleeping()
                || player.isSwimming() || player.isFallFlying() || player.isUsingItem() || player.swinging) return;
        float time = age - motion.start();
        float w = motion.gesture().weight(time);
        if (w == 0) return;

        if (motion.gesture() == Gesture.SHIVER) {
            float tremor = w * (.045f * Mth.sin(time * 1.53f) + .015f * Mth.sin(time * 2.3f));
            model.head.yRot += tremor;
            model.rightArm.xRot += tremor;
            model.leftArm.xRot -= tremor;
            model.rightArm.zRot += tremor * .55f;
            model.leftArm.zRot += tremor * .55f;
        } else {
            HumanoidArm side = player.getMainArm();
            if (!player.getMainHandItem().isEmpty()) {
                if (!player.getOffhandItem().isEmpty()) return;
                side = side.getOpposite();
            }
            boolean right = side == HumanoidArm.RIGHT;
            float sign = right ? -1 : 1;
            var arm = right ? model.rightArm : model.leftArm;
            boolean cough = motion.gesture() == Gesture.COUGH;
            float pulse = cough ? .08f * Mth.sin(time * .82f) : 0;
            arm.xRot = Mth.lerp(w, arm.xRot, cough ? -1.99f + pulse : -.53f);
            arm.yRot = Mth.lerp(w, arm.yRot, sign * (cough ? .52f : .16f));
            arm.zRot = Mth.lerp(w, arm.zRot, sign * (cough ? .08f : .52f));
            if (cough) model.head.xRot += w * (.18f + pulse);
        }
        model.hat.copyFrom(model.head);
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
    }
}
