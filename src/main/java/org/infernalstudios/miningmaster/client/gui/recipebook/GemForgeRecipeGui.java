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

package org.infernalstudios.miningmaster.client.gui.recipebook;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.infernalstudios.miningmaster.MiningMaster;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GemForgeRecipeGui extends RecipeBookComponent {
    protected static final ResourceLocation RECIPE_BOOK_GEM_FORGE = ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "textures/gui/recipe_book_gem_forge.png");
    private static final Component translationKeyForgeable = Component.translatable(MiningMaster.MOD_ID + ".gui.recipebook.toggleRecipes.forgeable");

    @Override
    protected @NotNull Component getRecipeFilterName() {
        return translationKeyForgeable;
    }

    @Override
    protected void initFilterButtonTextures() {
        StateSwitchingButton button = this.filterButton;
        this.filterButton = new StateSwitchingButton(button.getX(), button.getY(), button.getWidth(), button.getHeight(), button.isStateTriggered()) {
            @Override
            public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
                graphics.blit(RECIPE_BOOK_GEM_FORGE, getX() - 101, getY(), 10, 13, 13, 14);

                int u = isStateTriggered() ? 180 : 152;
                int v = isHoveredOrFocused() ? 59 : 41;
                graphics.blit(RECIPE_BOOK_GEM_FORGE, getX(), getY(), u, v, getWidth(), getHeight());
            }
        };
        this.filterButton.setTooltip(button.getTooltip());
    }

    @Override
    public void setupGhostRecipe(@NotNull RecipeHolder<?> recipe, @NotNull List<Slot> slots) {
        this.ghostRecipe.clear();
        this.ghostRecipe.setRecipe(recipe);

        List<Ingredient> ingredients = recipe.value().getIngredients();
        int catalyst = ingredients.size() - 1;
        for (int i = 0; i < ingredients.size(); i++) {
            Ingredient ingredient = ingredients.get(i);
            if (!ingredient.isEmpty()) {
                Slot slot = slots.get(i == catalyst ? this.menu.getResultSlotIndex() : i);
                this.ghostRecipe.addIngredient(ingredient, slot.x, slot.y);
            }
        }
    }

    @Override
    public void renderGhostRecipe(@NotNull GuiGraphics graphics, int xOffset, int yOffset, boolean displayOutputSquare, float time) {
        super.renderGhostRecipe(graphics, xOffset, yOffset, false, time);
    }
}
