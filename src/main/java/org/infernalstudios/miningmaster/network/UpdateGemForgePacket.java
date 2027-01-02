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

package org.infernalstudios.miningmaster.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.infernalstudios.miningmaster.MiningMaster;
import org.infernalstudios.miningmaster.containers.GemForgeContainer;

public record UpdateGemForgePacket(boolean isActive) implements CustomPacketPayload {
    public static final Type<UpdateGemForgePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "update_gem_forge"));

    public static final StreamCodec<ByteBuf, UpdateGemForgePacket> STREAM_CODEC = ByteBufCodecs.BOOL.map(UpdateGemForgePacket::new, UpdateGemForgePacket::isActive);

    @Override
    public Type<UpdateGemForgePacket> type() {
        return TYPE;
    }

    public static void handle(UpdateGemForgePacket message, IPayloadContext context) {
        if (context.player().containerMenu instanceof GemForgeContainer menu && menu.stillValid(context.player()) && menu.isForgeActive() != message.isActive() && (!message.isActive() || menu.isRecipeValid())) {
            menu.setForgeActive(message.isActive());
        }
    }
}
