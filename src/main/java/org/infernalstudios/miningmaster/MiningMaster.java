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

package org.infernalstudios.miningmaster;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.infernalstudios.miningmaster.client.gui.screen.inventory.GemForgeScreen;
import org.infernalstudios.miningmaster.enchantments.GraceEnchantment;
import org.infernalstudios.miningmaster.enchantments.HeartfeltEnchantment;
import org.infernalstudios.miningmaster.enchantments.KnightJumpEnchantment;
import org.infernalstudios.miningmaster.enchantments.RunnerEnchantment;
import org.infernalstudios.miningmaster.enchantments.SnowpiercerEnchantment;
import org.infernalstudios.miningmaster.events.MiningMasterClientEvents;
import org.infernalstudios.miningmaster.events.MiningMasterEvents;
import org.infernalstudios.miningmaster.init.MMBlocks;
import org.infernalstudios.miningmaster.init.MMContainerTypes;
import org.infernalstudios.miningmaster.init.MMEnchantments;
import org.infernalstudios.miningmaster.init.MMFeatures;
import org.infernalstudios.miningmaster.init.MMItems;
import org.infernalstudios.miningmaster.init.MMLootModifiers;
import org.infernalstudios.miningmaster.init.MMRecipes;
import org.infernalstudios.miningmaster.init.MMSounds;
import org.infernalstudios.miningmaster.init.MMTileEntityTypes;
import org.infernalstudios.miningmaster.network.MMNetworkHandler;


@Mod(MiningMaster.MOD_ID)
public class MiningMaster {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID = "miningmaster";

    public MiningMaster(IEventBus bus, ModContainer container) {
        bus.addListener(this::commonSetup);
        bus.addListener(this::clientSetup);

        MMBlocks.register(bus);
        MMItems.register(bus);
        MMItems.TABS.register(bus);
        MMEnchantments.register(bus);
        MMRecipes.register(bus);
        MMContainerTypes.register(bus);
        MMTileEntityTypes.register(bus);
        MMSounds.register(bus);
        MMLootModifiers.register(bus);
        MMFeatures.register(bus);

        NeoForge.EVENT_BUS.register(new MiningMasterEvents());
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> NeoForge.EVENT_BUS.register(new MiningMasterClientEvents()));
        NeoForge.EVENT_BUS.addListener(RunnerEnchantment::onItemAttributeModifierCalculate);
        NeoForge.EVENT_BUS.addListener(RunnerEnchantment::onLivingUpdate);
        NeoForge.EVENT_BUS.addListener(HeartfeltEnchantment::onItemAttributeModifierCalculate);
        NeoForge.EVENT_BUS.addListener(HeartfeltEnchantment::onItemUnequip);
        NeoForge.EVENT_BUS.addListener(HeartfeltEnchantment::onLivingDamage);
        NeoForge.EVENT_BUS.addListener(SnowpiercerEnchantment::onLivingUpdate);
        NeoForge.EVENT_BUS.addListener(GraceEnchantment::onLivingUpdate);
        NeoForge.EVENT_BUS.addListener(KnightJumpEnchantment::onClientTick);

    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(MMNetworkHandler::register);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(MMItems.AIR_MALACHITE_BOW.get(), ResourceLocation.fromNamespaceAndPath("pull"), (itemStack, clientWorld, livingEntity, entityId) -> {
                if (livingEntity == null) {
                    return 0.0F;
                } else {
                    return livingEntity.getUseItem() != itemStack ? 0.0F : (float) (itemStack.getUseDuration() - livingEntity.getUseItemRemainingTicks()) / 20.0F;
                }
            });

            ItemProperties.register(MMItems.AIR_MALACHITE_BOW.get(), ResourceLocation.fromNamespaceAndPath("pulling"), (itemStack, clientWorld, livingEntity, entityId) -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack ? 1.0F : 0.0F);

            MenuScreens.register(MMContainerTypes.GEM_FORGE_CONTAINER.get(), GemForgeScreen::new);
        });
    }
}
