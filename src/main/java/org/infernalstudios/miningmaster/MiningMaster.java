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

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.infernalstudios.miningmaster.client.gui.screen.inventory.GemForgeScreen;
import org.infernalstudios.miningmaster.init.*;
import org.infernalstudios.miningmaster.network.MMNetworkHandler;

@Mod(MiningMaster.MOD_ID)
public class MiningMaster {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID = "miningmaster";

    public MiningMaster(IEventBus bus, ModContainer container) {
        MMArmorMaterials.register(bus);
        MMBlocks.register(bus);
        MMItems.register(bus);
        MMItems.TABS.register(bus);
        MMEnchantmentEffects.register(bus);
        MMRecipes.register(bus);
        MMContainerTypes.register(bus);
        MMTileEntityTypes.register(bus);
        MMSounds.register(bus);
        MMLootModifiers.register(bus);
        MMFeatures.register(bus);
        MMNetworkHandler.register(bus);
    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(MMContainerTypes.GEM_FORGE_CONTAINER.get(), GemForgeScreen::new);
        }

        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                var bow = MMItems.AIR_MALACHITE_BOW.get();

                ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"), (itemStack, clientWorld, livingEntity, entityId) -> {
                        if (livingEntity == null || livingEntity.getUseItem() != itemStack) {
                            return 0.0F;
                        }
                        return (itemStack.getUseDuration(livingEntity) - livingEntity.getUseItemRemainingTicks()) / 20.0F;
                });

                ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"), (itemStack, clientWorld, livingEntity, entityId) -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack ? 1.0F : 0.0F);
            });
        }
    }
}
