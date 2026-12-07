package com.example.triggerbot;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;

public final class CritLogic {
    private CritLogic() {}

    /** Стани, у яких ванільний крит неможливий. */
    public static boolean critImpossible(ClientPlayerEntity p) {
        return p.isTouchingWater()
                || p.isInLava()
                || p.isClimbing()
                || p.isFallFlying()
                || p.hasVehicle()
                || p.hasStatusEffect(StatusEffects.BLINDNESS)
                || p.hasStatusEffect(StatusEffects.LEVITATION)
                || p.hasStatusEffect(StatusEffects.SLOW_FALLING)
                || p.getAbilities().flying
                || p.isSprinting();
    }

    /** Чи бити саме зараз (кулдаун перевіряється окремо). */
    public static boolean shouldAttackNow(ClientPlayerEntity p) {
        Vec3d vel = p.getVelocity();

        if (p.isOnGround()) {
            return vel.y <= 0.0;
        }
        if (critImpossible(p)) {
            return true;
        }
        if (vel.y > 0.0) {
            return false;
        }
        return vel.y < 0.0 && p.fallDistance > 0.0;
    }
}
