package org.infernalstudios.miningmaster.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.infernalstudios.miningmaster.MiningMaster;
import org.infernalstudios.miningmaster.effects.FreezingEffect;
import org.infernalstudios.miningmaster.effects.HealUserEffect;

import java.util.function.Supplier;

public class MMEnchantmentEffects {
    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_ENTITY_EFFECTS = DeferredRegister.create(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, MiningMaster.MOD_ID);

    public static final Supplier<MapCodec<? extends EnchantmentEntityEffect>> FREEZING = ENCHANTMENT_ENTITY_EFFECTS.register("freezing", () -> FreezingEffect.CODEC);
    public static final Supplier<MapCodec<? extends EnchantmentEntityEffect>> HEAL_USER = ENCHANTMENT_ENTITY_EFFECTS.register("heal_user", () -> HealUserEffect.CODEC);

    public static void register(IEventBus bus) {
        ENCHANTMENT_ENTITY_EFFECTS.register(bus);
    }
}
