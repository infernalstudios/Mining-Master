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

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.ArrayList;
import java.util.List;

public record GemForgeServerRecipePlacer<R extends IForgingRecipe>(RecipeBookMenu<RecipeInput, R> menu) {
    private static final int CATALYST = 9;
    private static final int SLOT_COUNT = CATALYST + 1;

    public void place(ServerPlayer player, RecipeHolder<R> holder, boolean placeAll) {
        if (holder == null || player.containerMenu != menu || !player.getRecipeBook().contains(holder)) {
            return;
        }

        R recipe = holder.value();
        List<Ingredient> ingredients = recipe.getIngredients();
        int gems = ingredients.size() - 1;
        if (gems < 1 || gems > CATALYST) {
            return;
        }

        Inventory inventory = player.getInventory();
        StackedContents contents = new StackedContents();
        List<ItemStack> available = new ArrayList<>();
        for (ItemStack stack : inventory.items) {
            available.add(stack.copy());
        }

        int smallest = Integer.MAX_VALUE;
        for (int i = 0; i < SLOT_COUNT; i++) {
            Slot slot = menu.getSlot(i);
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
                if (!slot.mayPickup(player)) {
                    return;
                }
                smallest = Math.min(smallest, stack.getCount());
            }
            available.add(stack.copy());
        }

        for (ItemStack stack : available) {
            if (!stack.isEmpty() && stack.getComponentsPatch().isEmpty()) {
                contents.accountSimpleStack(stack);
            }
        }
        int maximum = contents.getBiggestCraftableStack(holder, null);
        List<ItemStack> targets = new ArrayList<>();
        for (int i = 0; i < SLOT_COUNT; i++) {
            targets.add(ItemStack.EMPTY);
        }

        if (maximum > 0) {
            boolean matches = menu.recipeMatches(holder);
            if (matches && smallest >= maximum) {
                return;
            }
            int amount = placeAll ? maximum : (matches ? smallest + 1 : 1);
            IntList choices = new IntArrayList();
            if (!contents.canCraft(recipe, choices, amount) || choices.size() != ingredients.size()) {
                return;
            }

            for (int i = 0; i < choices.size(); i++) {
                if (ingredients.get(i).isEmpty()) {
                    continue;
                }
                int index = i == gems ? CATALYST : i;
                Slot slot = menu.getSlot(index);
                ItemStack stack = StackedContents.fromStackingIndex(choices.getInt(i));
                if (stack.isEmpty() || !slot.mayPlace(stack) || !ingredients.get(i).test(stack)) {
                    return;
                }
                amount = Math.min(amount, Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack)));
                targets.set(index, stack);
            }
            if (amount <= 0 || (matches && amount <= smallest)) {
                return;
            }

            for (ItemStack target : targets) {
                if (target.isEmpty()) {
                    continue;
                }
                int needed = amount;
                for (ItemStack source : available) {
                    if (ItemStack.isSameItemSameComponents(source, target)) {
                        int taken = Math.min(needed, source.getCount());
                        source.shrink(taken);
                        needed -= taken;
                        if (needed == 0) {
                            break;
                        }
                    }
                }
                if (needed != 0) {
                    return;
                }
                target.setCount(amount);
            }
        }

        int size = inventory.items.size();
        List<ItemStack> main = available.subList(0, size);
        for (ItemStack leftover : available.subList(size, available.size())) {
            if (!returnToInventory(main, leftover)) {
                return;
            }
        }
        for (int i = 0; i < size; i++) {
            if (!ItemStack.matches(inventory.items.get(i), main.get(i))) {
                inventory.setItem(i, main.get(i).isEmpty() ? ItemStack.EMPTY : main.get(i));
            }
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            Slot slot = menu.getSlot(i);
            if (!ItemStack.matches(slot.getItem(), targets.get(i))) {
                slot.set(targets.get(i));
            }
        }
        inventory.setChanged();
        menu.broadcastChanges();
        if (maximum == 0) {
            player.connection.send(new ClientboundPlaceGhostRecipePacket(menu.containerId, holder));
        }
    }

    private static boolean returnToInventory(List<ItemStack> main, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        for (ItemStack existing : main) {
            if (ItemStack.isSameItemSameComponents(existing, stack)) {
                int room = existing.getMaxStackSize() - existing.getCount();
                if (room > 0) {
                    int moved = Math.min(room, stack.getCount());
                    existing.grow(moved);
                    stack.shrink(moved);
                    if (stack.isEmpty()) {
                        return true;
                    }
                }
            }
        }
        for (int i = 0; i < main.size(); i++) {
            if (main.get(i).isEmpty()) {
                main.set(i, stack.split(stack.getMaxStackSize()));
                if (stack.isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }
}
