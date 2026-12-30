package com.mikrolabs.geneticengineering.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mikrolabs.geneticengineering.Gliding;

import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Glidin: vanilla only glides with an item, and offers no event for it. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @ModifyReturnValue(method = "canGlide", at = @At("RETURN"))
    private boolean geneticengineering$glide(boolean original) {
        return original || (Object) this instanceof Player p && !p.onGround() && !p.isPassenger() && !p.hasEffect(MobEffects.LEVITATION) && Gliding.level(p) > 0;
    }

    /** Vanilla wears out a random glider and crashes when there is none; players never have anything in the body slot. */
    @WrapOperation(method = "updateFallFlying", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Util;getRandom(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/lang/Object;"))
    private Object geneticengineering$noGlider(List<?> slots, RandomSource random, Operation<Object> original) {
        return slots.isEmpty() ? EquipmentSlot.BODY : original.call(slots, random);
    }
}
