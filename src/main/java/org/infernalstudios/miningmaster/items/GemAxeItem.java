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
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;

public class GemAxeItem extends AxeItem implements GemEquipmentItem {
    private final Ingredient repairItems;
    private final Pair<ResourceKey<Enchantment>, Integer>[] enchantments;

    @SafeVarargs
    public GemAxeItem(Tier tier, Ingredient repairItems, Properties builder, Pair<ResourceKey<Enchantment>, Integer>... enchantments) {
        super(tier, builder);
        this.repairItems = repairItems;
        this.enchantments = enchantments;
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, @NotNull ItemStack repair) {
        return this.repairItems.test(repair);
    }

    @Override
    public Pair<ResourceKey<Enchantment>, Integer>[] getEnchantments() {
        return enchantments;
    }
}
