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
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public class GemBowItem extends BowItem implements GemEquipmentItem {
    private final Pair<ResourceKey<Enchantment>, Integer>[] enchantments;

    @SafeVarargs
    public GemBowItem(Properties builder,  Pair<ResourceKey<Enchantment>, Integer>... enchantments) {
        super(builder);
        this.enchantments = enchantments;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level worldIn, LivingEntity entityLiving, int timeLeft) {
        if (entityLiving instanceof Player playerentity) {
            ItemStack itemstack = playerentity.getProjectile(stack);

            Optional<Holder.Reference<Enchantment>> infinity = worldIn.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.INFINITY);
            boolean hasInfinity = playerentity.hasInfiniteMaterials() || (infinity.isPresent() && stack.getEnchantmentLevel(infinity.get()) > 0);

            int ticksUsed = this.getUseDuration(stack, entityLiving) - timeLeft;
            ticksUsed = EventHooks.onArrowLoose(stack, worldIn, playerentity, ticksUsed, !itemstack.isEmpty() || hasInfinity);

            if (ticksUsed < 0) {
                return;
            }

            if (!itemstack.isEmpty() || hasInfinity) {
                if (itemstack.isEmpty()) {
                    itemstack = new ItemStack(Items.ARROW);
                }

                float velocity = getPowerForTime(ticksUsed);

                if (velocity >= 0.1F) {
                    if (worldIn instanceof ServerLevel serverLevel) {
                        List<ItemStack> projectiles = draw(stack, itemstack, playerentity);

                        if (projectiles.isEmpty()) {
                            return;
                        }

                        this.shoot(serverLevel, playerentity, playerentity.getUsedItemHand(), stack, projectiles, velocity * 4.5F, 1.0F, velocity == 1.0F, null);
                    }

                    worldIn.playSound(null, playerentity.getX(), playerentity.getY(), playerentity.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F / (playerentity.getRandom().nextFloat() * 0.4F + 1.2F) + velocity * 0.5F);
                    playerentity.awardStat(Stats.ITEM_USED.get(this));
                }
            }
        }
    }

    @Override
    public @NotNull AbstractArrow customArrow(@NotNull AbstractArrow arrow, @NotNull ItemStack projectileStack, @NotNull ItemStack weaponStack) {
        arrow = super.customArrow(arrow, projectileStack, weaponStack);
        arrow.setBaseDamage((arrow.getBaseDamage() / 1.5D) + 0.1D);
        return arrow;
    }

    @Override
    public Pair<ResourceKey<Enchantment>, Integer>[] getEnchantments() {
        return enchantments;
    }
}
