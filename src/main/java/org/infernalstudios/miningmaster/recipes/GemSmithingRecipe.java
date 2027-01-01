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

package org.infernalstudios.miningmaster.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import org.infernalstudios.miningmaster.init.MMRecipes;
import org.infernalstudios.miningmaster.init.MMTags;
import org.jetbrains.annotations.NotNull;

public record GemSmithingRecipe(Ingredient blacklist, ItemStack gem, HolderSet<Enchantment> enchantments) implements SmithingRecipe {

    @Override
    public boolean matches(@NotNull SmithingRecipeInput input, @NotNull Level level) {
        return findUpgrade(input) != null;
    }

    private Holder<Enchantment> findUpgrade(SmithingRecipeInput input) {
        ItemStack base = input.base();
        if (!input.template().isEmpty() || !isBaseIngredient(base) || !ItemStack.isSameItem(gem, input.addition())) {
            return null;
        }

        ItemEnchantments existing = EnchantmentHelper.getEnchantmentsForCrafting(base);
        candidates:
        for (Holder<Enchantment> candidate : enchantments) {
            if (!base.supportsEnchantment(candidate)) continue;
            for (Holder<Enchantment> other : existing.keySet()) {
                if (!candidate.equals(other) && !Enchantment.areCompatible(candidate, other)) continue candidates;
            }
            return existing.getLevel(candidate) < candidate.value().getMaxLevel() ? candidate : null;
        }
        return null;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SmithingRecipeInput input, HolderLookup.@NotNull Provider registries) {
        Holder<Enchantment> upgrade = findUpgrade(input);
        if (upgrade == null) {
            return ItemStack.EMPTY;
        }

        ItemStack result = input.base().copyWithCount(1);
        EnchantmentHelper.updateEnchantments(result, current -> current.set(upgrade, current.getLevel(upgrade) + 1));
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return !stack.isEmpty() && EnchantmentHelper.canStoreEnchantments(stack) && !stack.is(MMTags.Items.GEM_ENCHANTING_BLACKLIST) && !blacklist.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return stack.is(MMTags.Items.GEMS) && ItemStack.isSameItem(gem, stack);
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return MMRecipes.GEM_SMITHING_RECIPE.get();
    }

    @Override
    public boolean isIncomplete() {
        return gem.isEmpty() || enchantments.size() == 0;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public static class GemSmithingRecipeSerializer implements RecipeSerializer<GemSmithingRecipe> {
        private static final Codec<ItemStack> GEM = Codec.withAlternative(ItemStack.CODEC, ItemStack.SIMPLE_ITEM_CODEC.fieldOf("item").codec());

        private static final Codec<HolderSet<Enchantment>> ENCHANTMENTS = RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).validate(set -> set.unwrapKey().isEmpty() && set.size() == 0 ? DataResult.error(() -> "No enchantments for smithing recipe") : DataResult.success(set));

        public static final MapCodec<GemSmithingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Ingredient.CODEC.fieldOf("blacklist").forGetter(recipe -> recipe.blacklist), GEM.fieldOf("gem").forGetter(recipe -> recipe.gem), ENCHANTMENTS.fieldOf("enchantments").forGetter(recipe -> recipe.enchantments)).apply(instance, GemSmithingRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, GemSmithingRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.blacklist, ItemStack.STREAM_CODEC, recipe -> recipe.gem, ByteBufCodecs.holderSet(Registries.ENCHANTMENT), recipe -> recipe.enchantments, GemSmithingRecipe::new);

        @Override
        public @NotNull MapCodec<GemSmithingRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, GemSmithingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
