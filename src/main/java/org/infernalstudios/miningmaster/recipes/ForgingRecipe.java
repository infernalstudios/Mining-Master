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

package org.infernalstudios.miningmaster.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import org.infernalstudios.miningmaster.init.MMRecipes;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public record ForgingRecipe(Ingredient catalyst, NonNullList<Ingredient> recipeGems, List<ForgingEnchantment> enchantments, ItemStack result, int duration) implements IForgingRecipe {

    public boolean matches(RecipeInput inv, Level worldIn) {
        boolean catalystMatches = this.catalyst.test(inv.getItem(9));

        List<ItemStack> inputs = new ArrayList<>();
        int i = 0;

        for (int j = 0; j < 9; ++j) {
            ItemStack itemstack = inv.getItem(j);
            if (!itemstack.isEmpty()) {
                ++i;
                inputs.add(itemstack);
            }
        }

        return catalystMatches && i == this.recipeGems.size() && RecipeMatcher.findMatches(inputs, this.recipeGems) != null;
    }

    public ItemStack getDefaultedOutput() {
        ItemStack itemstack = this.result.copy();

        for (ForgingEnchantment entry : this.enchantments) {
            for (Holder<Enchantment> enchantment : entry.enchantments()) {
                itemstack.enchant(enchantment, entry.level());
            }
        }

        return itemstack;
    }

    @Override
    public @NotNull ItemStack assemble(RecipeInput inv, HolderLookup.@NotNull Provider provider) {
        ItemStack itemstack = inv.getItem(0).transmuteCopy(result().getItem());
        itemstack.applyComponents(result().getComponentsPatch());

        for (ForgingEnchantment entry : this.enchantments) {
            for (Holder<Enchantment> enchantment : entry.enchantments()) {
                itemstack.enchant(enchantment, entry.level());
            }
        }

        return itemstack;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider provider) {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.addAll(this.recipeGems);
        ingredients.add(this.catalyst);
        return ingredients;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MMRecipes.FORGING_RECIPE.get();
    }

    public static class ForgingRecipeType implements RecipeType<ForgingRecipe> {
        @Override
        public String toString() {
            return ForgingRecipe.TYPE_ID.toString();
        }
    }

    public static class ForgingRecipeSerializer
            implements RecipeSerializer<ForgingRecipe> {

        private static final Codec<NonNullList<Ingredient>> GEMS_CODEC = Ingredient.CODEC_NONEMPTY.listOf(1, 9).xmap(ingredients -> {
                            NonNullList<Ingredient> gems = NonNullList.create();
                            gems.addAll(ingredients);
                            return gems;
                        }, gems -> gems);

        public static final MapCodec<ForgingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Ingredient.CODEC_NONEMPTY.optionalFieldOf("catalyst", Ingredient.EMPTY).forGetter(recipe -> recipe.catalyst), GEMS_CODEC.fieldOf("gems").forGetter(recipe -> recipe.recipeGems), ForgingEnchantment.CODEC.listOf().optionalFieldOf("enchantments", List.of()).forGetter(recipe -> recipe.enchantments), ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.result), Codec.INT.optionalFieldOf("duration", 300).forGetter(recipe -> recipe.duration)).apply(instance, ForgingRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, ForgingRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public @NotNull MapCodec<ForgingRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, ForgingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }

    public record ForgingEnchantment(HolderSet<Enchantment> enchantments, int level) {
        public static final Codec<ForgingEnchantment> CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(ForgingEnchantment::enchantments), Codec.INT.fieldOf("lvl").forGetter(ForgingEnchantment::level)).apply(instance, ForgingEnchantment::new));
    }
}
