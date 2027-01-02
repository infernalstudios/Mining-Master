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
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.infernalstudios.miningmaster.MiningMaster;
import org.infernalstudios.miningmaster.init.MMEnchantments;

public record DamageKnightJumpPacket(int damage) implements CustomPacketPayload {
    public static final Type<DamageKnightJumpPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "damage_knight_jump"));

    public static final StreamCodec<ByteBuf, DamageKnightJumpPacket> STREAM_CODEC = ByteBufCodecs.INT.map(DamageKnightJumpPacket::new, DamageKnightJumpPacket::damage);

    @Override
    public Type<DamageKnightJumpPacket> type() {
        return TYPE;
    }

    public static void handle(DamageKnightJumpPacket message, IPayloadContext context) {
        Player player = context.player();
        if (message.damage() != 1 || !player.isAlive() || player.isSpectator()) return;

        ItemStack stack = player.getItemBySlot(EquipmentSlot.LEGS);
        var enchantments = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        if (stack.getEnchantmentLevel(enchantments.getOrThrow(MMEnchantments.KNIGHT_JUMP)) > 0) {
            stack.hurtAndBreak(1, player, EquipmentSlot.LEGS);
        }
    }
}
