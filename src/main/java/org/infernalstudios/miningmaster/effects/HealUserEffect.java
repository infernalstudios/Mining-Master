package org.infernalstudios.miningmaster.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record HealUserEffect(LevelBasedValue healAmount) implements EnchantmentEntityEffect {
    public static final MapCodec<HealUserEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("amount").forGetter(HealUserEffect::healAmount)).apply(instance, HealUserEffect::new));

    @Override
    public void apply(ServerLevel p_345106_, int level, EnchantedItemInUse enchantedItem, Entity entity, Vec3 p_345890_) {
        enchantedItem.owner().heal(healAmount().calculate(level));
    }

    @Override
    public @NotNull MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
