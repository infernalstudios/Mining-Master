/*
 * Copyright 2022 Infernal Studios
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.infernalstudios.miningmaster.init;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.infernalstudios.miningmaster.MiningMaster;

public class MMEnchantments {
    public static final ResourceKey<Enchantment> FREEZING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "freezing"));
    public static final ResourceKey<Enchantment> LEECHING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "leeching"));
    public static final ResourceKey<Enchantment> SMELTING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "smelting"));
    public static final ResourceKey<Enchantment> STONEBREAKER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "stonebreaker"));
    public static final ResourceKey<Enchantment> RUNNER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "runner"));
    public static final ResourceKey<Enchantment> HEARTFELT = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "heartfelt"));
    public static final ResourceKey<Enchantment> FLOATATION = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "floatation"));
    public static final ResourceKey<Enchantment> KNIGHT_JUMP = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "knight_jump"));
    public static final ResourceKey<Enchantment> SNOWPIERCER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "snowpiercer"));
    public static final ResourceKey<Enchantment> GRACE = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "grace"));
    public static final ResourceKey<Enchantment> WEB_WALKER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "web_walker"));

    public static boolean hasEnchantment(LivingEntity livingEntity, EquipmentSlot equipmentSlot, ResourceKey<Enchantment> enchantment) {
        ItemStack stack = livingEntity.getItemBySlot(equipmentSlot);
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null) return false;

        for(Object2IntMap.Entry<Holder<Enchantment>> enchant : enchantments.entrySet()) {
            if (enchant.getKey().is(enchantment.location())) {
                return true;
            }
        }
        return false;
    }

    public static int getEnchantmentLevel(LivingEntity livingEntity, EquipmentSlot equipmentSlot, ResourceKey<Enchantment> enchantment) {
        ItemStack stack = livingEntity.getItemBySlot(equipmentSlot);
        return getEnchantmentLevel(stack, enchantment);
    }

    public static int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null) return 0;

        for(Object2IntMap.Entry<Holder<Enchantment>> enchant : enchantments.entrySet()) {
            if (enchant.getKey().is(enchantment.location())) {
                return enchant.getIntValue();
            }
        }
        return 0;
    }
}
