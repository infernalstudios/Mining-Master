package org.infernalstudios.miningmaster.items;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public interface GemEquipmentItem {
    Pair<ResourceKey<Enchantment>, Integer>[] getEnchantments();

    @NotNull
    default ItemStack modifyDefaultInstance(ItemStack instance, HolderLookup.Provider provider) {
        for (Pair<ResourceKey<Enchantment>, Integer> pair : getEnchantments()) {
            Optional<Holder.Reference<Enchantment>> enchantment = provider.lookupOrThrow(Registries.ENCHANTMENT).get(pair.getFirst());
            enchantment.ifPresent(enchantmentReference -> instance.enchant(enchantmentReference, pair.getSecond()));
        }
        return instance;
    }
}
