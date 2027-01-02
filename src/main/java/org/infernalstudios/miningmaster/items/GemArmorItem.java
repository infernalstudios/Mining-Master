/*
 * Copyright 2021 Infernal Studios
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

package org.infernalstudios.miningmaster.items;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;

public class GemArmorItem extends ArmorItem implements GemEquipmentItem {
    private final Ingredient repairItems;
    private final Pair<ResourceKey<Enchantment>, Integer>[] enchantments;

    @SafeVarargs
    public GemArmorItem(Holder<ArmorMaterial> materialIn, Ingredient repairItems, Type slot, Properties builderIn, Pair<ResourceKey<Enchantment>, Integer>... enchantments) {
        super(materialIn, slot, builderIn);
        this.repairItems = repairItems;
        this.enchantments = enchantments;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return this.repairItems.test(repair);
    }

    @Override
    public Pair<ResourceKey<Enchantment>, Integer>[] getEnchantments() {
        return enchantments;
    }
}
