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

package org.infernalstudios.miningmaster.tileentities;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.infernalstudios.miningmaster.MiningMaster;
import org.infernalstudios.miningmaster.blocks.GemForgeBlock;
import org.infernalstudios.miningmaster.containers.GemForgeContainer;
import org.infernalstudios.miningmaster.init.MMRecipes;
import org.infernalstudios.miningmaster.init.MMSounds;
import org.infernalstudios.miningmaster.init.MMTags;
import org.infernalstudios.miningmaster.init.MMTileEntityTypes;
import org.infernalstudios.miningmaster.recipes.ForgingRecipe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = MiningMaster.MOD_ID)
public class GemForgeTileEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder, StackedContentsCompatible {
    @Nullable
    protected Component customName;
    private final ForgeInventory inventory = new ForgeInventory();
    private final RecipeWrapper recipeInput = new RecipeWrapper(this.inventory);

    private class ForgeInventory extends ItemStackHandler {
        private ForgeInventory() {
            super(10);
        }

        private NonNullList<ItemStack> getItems() {
            return this.stacks;
        }

        private void setItems(NonNullList<ItemStack> items) {
            this.stacks = items;
        }

        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            setChanged();
        }
    }

    private final Object2IntOpenHashMap<ResourceLocation> recipes = new Object2IntOpenHashMap<>();
    private int forgeTime = 0;
    private int forgeTimeTotal = 300;

    private boolean forgeActive;
    private boolean recipeValid;

    // I know this is sloppy, but Containers can only track Int Arrays
    protected final ContainerData forgeData = new ContainerData() {
        public int get(int index) {
            switch(index) {
                case 0:
                    return GemForgeTileEntity.this.forgeActive ? 1 : 0;
                case 1:
                    return GemForgeTileEntity.this.recipeValid ? 1 : 0;
                case 2:
                    return GemForgeTileEntity.this.forgeTime;
                case 3:
                    return GemForgeTileEntity.this.forgeTimeTotal;
                default:
                    return 0;
            }
        }

        public void set(int index, int k) {
            switch(index) {
                case 0:
                    GemForgeTileEntity.this.forgeActive = k == 1;
                    if (!GemForgeTileEntity.this.level.isClientSide()) {
                        GemForgeTileEntity.this.level.playSound(null, GemForgeTileEntity.this.worldPosition, MMSounds.GEM_FORGE_COOK.get(), SoundSource.BLOCKS, 1.0F, GemForgeTileEntity.this.level.getRandom().nextFloat() * 0.4F + 1.0F);
                    }
                    break;
                case 1:
                    GemForgeTileEntity.this.recipeValid = k == 1;
                case 2:
                    GemForgeTileEntity.this.forgeTime = k;
            }
        }

        public int getCount() {
            return 4;
        }
    };;

    private static final int[] SLOTS_UP = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    private static final int[] SLOTS_DOWN = new int[]{9};
    private static final int[] SLOTS_HORIZONTAL = new int[]{9};

    public GemForgeTileEntity(BlockPos pos, BlockState state) {
        super(MMTileEntityTypes.GEM_FORGE_TILE_ENTITY.get(), pos, state);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.inventory.getItems();
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.inventory.setItems(items);
    }

    public static void tickForge(Level level, BlockPos pos, BlockState state, GemForgeTileEntity gemForge) {
        boolean flag = gemForge.isForging();
        boolean flag1 = false;
        if (gemForge.isForging()) {
            ++gemForge.forgeTime;
        }

        if (!level.isClientSide) {
            RecipeHolder<ForgingRecipe> holder = level.getRecipeManager().getRecipeFor(MMRecipes.FORGING_RECIPE_TYPE, gemForge.recipeInput, level).orElse(null);
            ForgingRecipe recipe = holder != null ? holder.value() : null;
            gemForge.recipeValid = gemForge.canForge(recipe);
            if (gemForge.recipeValid) gemForge.forgeTimeTotal = recipe.duration();
            else gemForge.forgeTimeTotal = 300;

            if (level.hasNeighborSignal(pos) && gemForge.recipeValid && !gemForge.forgeActive) {
                gemForge.forgeActive = true;
                gemForge.forgeTime = 0;
            }

            if (gemForge.recipeValid && gemForge.forgeActive) {
                ++gemForge.forgeTime;

                if (gemForge.forgeTime >= gemForge.forgeTimeTotal) {
                    gemForge.forgeTime = 0;
                    gemForge.forge(holder);
                    flag1 = true;
                }
            } else {
                gemForge.forgeActive = false;
                gemForge.forgeTime = 0;
            }

            if (flag != gemForge.isForging()) {
                flag1 = true;
                level.setBlock(pos, state.setValue(GemForgeBlock.LIT, gemForge.isForging()), 3);
            }
        }

        if (flag1) {
            gemForge.setChanged();
        }
    }

    private boolean isForging() {
        return this.forgeTime > 0;
    }

    public void setCustomName(@org.jetbrains.annotations.Nullable Component name) {
        this.customName = name;
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbt, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(nbt, registries);
        inventory.deserializeNBT(registries, nbt.getCompound("inv"));
        CompoundTag compoundnbt = nbt.getCompound("RecipesUsed");

        this.forgeActive = nbt.getBoolean("ForgeActive");
        this.recipeValid = nbt.getBoolean("RecipeValid");

        for(String s : compoundnbt.getAllKeys()) {
            this.recipes.put(ResourceLocation.parse(s), compoundnbt.getInt(s));
        }

    }

    @Override
    public void saveAdditional(@NotNull CompoundTag compound, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(compound, registries);
        compound.put("inv", inventory.serializeNBT(registries));
        CompoundTag compoundnbt = new CompoundTag();
        this.recipes.forEach((recipeId, craftedAmount) -> {
            compoundnbt.putInt(recipeId.toString(), craftedAmount);
        });
        compound.put("RecipesUsed", compoundnbt);
        compound.putBoolean("ForgeActive", this.forgeActive);
        compound.putBoolean("RecipeValid", this.recipeValid);
    }

    protected @NotNull AbstractContainerMenu createMenu(int id, Inventory inv) {
        return new GemForgeContainer(id, inv, this.inventory, this.forgeData);
    }

    public @NotNull Component getDisplayName() {
        return this.customName != null ? this.customName : super.getDisplayName();
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return Component.translatable(MiningMaster.MOD_ID + ':' + "container.gem_forge");
    }

    protected boolean canForge(@Nullable ForgingRecipe recipeIn) {
        if (recipeIn != null) {
            ItemStack result = recipeIn.assemble(this.recipeInput, this.level.registryAccess());

            return !result.isEmpty();
        } else {
            return false;
        }
    }

    private void forge(@Nullable RecipeHolder<ForgingRecipe> holder) {
        ForgingRecipe recipe = holder != null ? holder.value() : null;
        if (recipe != null && this.canForge(recipe)) {
            ItemStack result = recipe.assemble(this.recipeInput, this.level.registryAccess());

            this.inventory.setStackInSlot(9, result.copy());

            if (!this.level.isClientSide) {
                this.setRecipeUsed(holder);
            }

            for(int i = 0; i < 9; ++i) {
                this.removeItem(i, 1);
            }

            this.forgeActive = false;

            if (!GemForgeTileEntity.this.level.isClientSide()) {
                GemForgeTileEntity.this.level.playSound(null, GemForgeTileEntity.this.worldPosition, MMSounds.GEM_FORGE_COMPLETE.get(), SoundSource.BLOCKS, 1.0F, GemForgeTileEntity.this.level.getRandom().nextFloat() * 0.8F + 0.25F);
            }
        }
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        if (side == Direction.DOWN) {
            return SLOTS_DOWN;
        } else {
            return side == Direction.UP ? SLOTS_UP : SLOTS_HORIZONTAL;
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    public boolean canPlaceItemThroughFace(int index, @NotNull ItemStack itemStackIn, @Nullable Direction direction) {
        return this.canPlaceItem(index, itemStackIn);
    }

    public boolean canTakeItemThroughFace(int index, ItemStack stack, @NotNull Direction direction) {
        return !stack.is(MMTags.Items.GEMS) && !stack.is(MMTags.Items.CATALYSTS);
    }

    public int getContainerSize() {
        return this.inventory.getSlots();
    }

    public boolean isEmpty() {
        for(int i = 0; i < 10; i++) {
            if (!this.inventory.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    // Returns the stack in the given slot.
    public @NotNull ItemStack getItem(int index) {
        return this.inventory.getStackInSlot(index);
    }

    // Removes up to a specified number of items from an inventory slot and returns them in a new stack.
    public @NotNull ItemStack removeItem(int index, int count) {
        return !this.inventory.getStackInSlot(index).isEmpty() && count > 0 ? this.inventory.getStackInSlot(index).split(count) : ItemStack.EMPTY;
    }

    // Removes a stack from the given slot and returns it.
    public @NotNull ItemStack removeItemNoUpdate(int index) {
        ItemStack itemStack = this.inventory.getStackInSlot(index);
        this.inventory.setStackInSlot(index, ItemStack.EMPTY);
        return itemStack;
    }

    // Sets the given item stack to the specified slot in the inventory (can be crafting or armor sections).
    public void setItem(int index, @NotNull ItemStack stack) {
        this.inventory.setStackInSlot(index, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    public boolean stillValid(@NotNull Player player) {
        if (this.level.getBlockEntity(this.worldPosition) != this) {
            System.out.println(false);
            return false;
        } else {
            System.out.println(true);
            return player.distanceToSqr((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 0.5D, (double)this.worldPosition.getZ() + 0.5D) <= 64.0D;
        }
    }

    public boolean canPlaceItem(int index, @NotNull ItemStack stack) {
        if (recipeValid) {
            return false;
        } else if (index < 9) {
            if (this.getItem(index).getCount() >= 64) return false;
            return stack.is(MMTags.Items.GEMS);
        } else {
            if (this.getItem(index).getCount() != 0) return false;
            return stack.is(MMTags.Items.CATALYSTS);
        }
    }

    public void clearContent() {
        for(int i = 0; i < 10; i++) {
            this.inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    public void setRecipeUsed(@Nullable RecipeHolder<?> recipe) {
        if (recipe != null) {
            ResourceLocation resourcelocation = recipe.id();
            this.recipes.addTo(resourcelocation, 1);
        }
    }

    @Nullable
    public RecipeHolder<?> getRecipeUsed() {
        return null;
    }

    public void fillStackedContents(StackedContents helper) {
        for(int i = 0; i < 10; i++) {
            helper.accountStack(this.inventory.getStackInSlot(i));
        }
    }

    private final IItemHandler[] handlers = {
            new SidedInvWrapper(this, Direction.UP),
            new SidedInvWrapper(this, Direction.DOWN),
            new SidedInvWrapper(this, Direction.NORTH)
    };

    @Nullable
    private IItemHandler getItemHandler(@Nullable Direction facing) {
        if (this.isRemoved() || facing == null) return null;
        if (facing == Direction.UP) return handlers[0];
        if (facing == Direction.DOWN) return handlers[1];
        return handlers[2];
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                MMTileEntityTypes.GEM_FORGE_TILE_ENTITY.get(),
                GemForgeTileEntity::getItemHandler
        );
    }
}