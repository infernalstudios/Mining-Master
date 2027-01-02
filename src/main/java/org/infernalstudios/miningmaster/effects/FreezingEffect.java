package org.infernalstudios.miningmaster.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record FreezingEffect(LevelBasedValue freezeTicks) implements EnchantmentEntityEffect {
    public static final MapCodec<FreezingEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("freeze_ticks").forGetter(FreezingEffect::freezeTicks)).apply(instance, FreezingEffect::new));

    @Override
    public void apply(ServerLevel serverLevel, int level, EnchantedItemInUse p_344966_, Entity targetEntity, Vec3 p_345890_) {
        if (targetEntity instanceof LivingEntity livingTarget && !livingTarget.level().isClientSide() && !livingTarget.isDeadOrDying()) {
            livingTarget.setTicksFrozen(Math.max(livingTarget.getTicksFrozen(), livingTarget.getTicksRequiredToFreeze() + Mth.floor(freezeTicks().calculate(level))));
        }
    }

    @Override
    public @NotNull MapCodec<FreezingEffect> codec() {
        return CODEC;
    }
}
