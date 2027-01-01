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

package org.infernalstudios.miningmaster.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.infernalstudios.miningmaster.MiningMaster;

import java.util.function.Supplier;

public class MMSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, MiningMaster.MOD_ID);

    // GEM FORGE
    public static final Supplier<SoundEvent> GEM_FORGE_COOK = registerSound("gemforge.cook");
    public static final Supplier<SoundEvent> GEM_FORGE_COMPLETE = registerSound("gemforge.complete");
    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
        MiningMaster.LOGGER.info("Mining Master: Sounds Registered!");
    }

    public static Supplier<SoundEvent> registerSound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, name)));
    }
}
