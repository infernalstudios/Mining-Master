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

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import org.infernalstudios.miningmaster.MiningMaster;

public interface IForgingRecipe extends Recipe<RecipeInput> {
    ResourceLocation TYPE_ID = ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "forging");

    @Override
    default RecipeType<?> getType() {
        return BuiltInRegistries.RECIPE_TYPE.getOptional(TYPE_ID).orElseThrow(() -> new IllegalStateException("Missing recipe type " + TYPE_ID));
    }

    @Override
    default boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    default boolean isIncomplete() {
        var ingredients = getIngredients();
        if (ingredients.size() < 2 || ingredients.size() > 10) {
            return true;
        }
        for (int i = 0; i < ingredients.size(); i++) {
            var ingredient = ingredients.get(i);
            if (i == ingredients.size() - 1 && ingredient.isEmpty()) {
                continue;
            }
            if (ingredient.hasNoItems()) {
                return true;
            }
        }
        return false;
    }

    @Override
    default boolean isSpecial() {
        return false;
    }
}
