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

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.infernalstudios.miningmaster.MiningMaster;
import org.infernalstudios.miningmaster.items.*;

import java.util.function.Supplier;

public class MMItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, MiningMaster.MOD_ID);

    // GEMS
    public static final Supplier<Item> FIRE_RUBY = registerItem("fire_ruby", GemItem::new);
    public static final Supplier<Item> ICE_SAPPHIRE = registerItem("ice_sapphire", GemItem::new);
    public static final Supplier<Item> SPIRIT_GARNET = registerItem("spirit_garnet", GemItem::new);
    public static final Supplier<Item> HASTE_PERIDOT = registerItem("haste_peridot", GemItem::new);
    public static final Supplier<Item> LUCKY_CITRINE = registerItem("lucky_citrine", GemItem::new);
    public static final Supplier<Item> DIVE_AQUAMARINE = registerItem("dive_aquamarine", GemItem::new);
    public static final Supplier<Item> DIVINE_BERYL = registerItem("divine_beryl", GemItem::new);
    public static final Supplier<Item> SPIDER_KUNZITE = registerItem("spider_kunzite", GemItem::new);
    public static final Supplier<Item> UNBREAKING_IOLITE = registerItem("unbreaking_iolite", GemItem::new);
    public static final Supplier<Item> HEART_RHODONITE = registerItem("heart_rhodonite", GemItem::new);
    public static final Supplier<Item> POWER_PYRITE = registerItem("power_pyrite", GemItem::new);
    public static final Supplier<Item> KINETIC_OPAL = registerItem("kinetic_opal", GemItem::new);
    public static final Supplier<Item> AIR_MALACHITE = registerItem("air_malachite", GemItem::new);

    // TOOLS
    public static final Supplier<GemSwordItem> FIRE_RUBY_SWORD = registerItem("fire_ruby_sword", () -> new GemSwordItem(MMItemTiers.SUPRA, Ingredient.of(FIRE_RUBY.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.SUPRA, 3, -2.4F)), new Pair<>(Enchantments.FIRE_ASPECT, 3)));
    public static final Supplier<GemSwordItem> ICE_SAPPHIRE_SWORD = registerItem("ice_sapphire_sword", () -> new GemSwordItem(MMItemTiers.SUPRA, Ingredient.of(ICE_SAPPHIRE.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.SUPRA, 3, -2.4F)), new Pair<>(MMEnchantments.FREEZING, 3)));
    public static final Supplier<GemSwordItem> SPIRIT_GARNET_SWORD = registerItem("spirit_garnet_sword", () -> new GemSwordItem(MMItemTiers.SUPRA, Ingredient.of(SPIRIT_GARNET.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.SUPRA, 3, -2.4F)), new Pair<>(MMEnchantments.LEECHING, 2)));
    public static final Supplier<GemSwordItem> LUCKY_CITRINE_SWORD = registerItem("lucky_citrine_sword", () -> new GemSwordItem(MMItemTiers.SUPRA, Ingredient.of(LUCKY_CITRINE.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.SUPRA, 3, -2.4F)), new Pair<>(Enchantments.LOOTING, 3)));
    public static final Supplier<GemSwordItem> POWER_PYRITE_SWORD = registerItem("power_pyrite_sword", () -> new GemSwordItem(MMItemTiers.SUPRA, Ingredient.of(POWER_PYRITE.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.SUPRA, 3, -2.4F)), new Pair<>(Enchantments.SHARPNESS, 6)));
    public static final Supplier<GemSwordItem> DIVINE_BERYL_SWORD = registerItem("divine_beryl_sword", () -> new GemSwordItem(MMItemTiers.SUPRA, Ingredient.of(DIVINE_BERYL.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.SUPRA, 3, -2.4F)), new Pair<>(Enchantments.SMITE, 6)));
    public static final Supplier<GemSwordItem> SPIDER_KUNZITE_SWORD = registerItem("spider_kunzite_sword", () -> new GemSwordItem(MMItemTiers.SUPRA, Ingredient.of(SPIDER_KUNZITE.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.SUPRA, 3, -2.4F)), new Pair<>( Enchantments.BANE_OF_ARTHROPODS, 6)));
    public static final Supplier<GemSwordItem> ULTIMA_SWORD = registerItem("ultima_sword", () -> new GemSwordItem(MMItemTiers.ULTIMA, Ingredient.of(FIRE_RUBY.get(), ICE_SAPPHIRE.get(), SPIRIT_GARNET.get(), LUCKY_CITRINE.get()), new Item.Properties().attributes(SwordItem.createAttributes(MMItemTiers.ULTIMA, 3, -2.4F)), new Pair<>(Enchantments.FIRE_ASPECT, 3), new Pair<>(MMEnchantments.FREEZING, 3), new Pair<>(Enchantments.LOOTING, 3), new Pair<>(MMEnchantments.LEECHING, 1)));

    public static final Supplier<GemAxeItem> HASTE_PERIDOT_AXE = registerItem("haste_peridot_axe", () -> new GemAxeItem(MMItemTiers.SUPRA, Ingredient.of(HASTE_PERIDOT.get()), new Item.Properties().attributes(AxeItem.createAttributes(MMItemTiers.SUPRA, 5, -3F)), new Pair<>(Enchantments.EFFICIENCY, 6)));
    public static final Supplier<GemAxeItem> POWER_PYRITE_AXE = registerItem("power_pyrite_axe", () -> new GemAxeItem(MMItemTiers.SUPRA, Ingredient.of(POWER_PYRITE.get()), new Item.Properties().attributes(AxeItem.createAttributes(MMItemTiers.SUPRA, 5, -3F)), new Pair<>(Enchantments.SHARPNESS, 6)));
    public static final Supplier<GemAxeItem> KINETIC_OPAL_AXE = registerItem("kinetic_opal_axe", () -> new GemAxeItem((Tier) MMItemTiers.SUPRA, Ingredient.of(KINETIC_OPAL.get()), new Item.Properties().attributes(AxeItem.createAttributes(MMItemTiers.SUPRA, 5, -3F)), new Pair<>(Enchantments.KNOCKBACK, 3)));
    public static final Supplier<GemAxeItem> ULTIMA_AXE = registerItem("ultima_axe", () -> new GemAxeItem(MMItemTiers.ULTIMA, Ingredient.of(POWER_PYRITE.get(), KINETIC_OPAL.get(), HASTE_PERIDOT.get()), new Item.Properties().attributes(AxeItem.createAttributes(MMItemTiers.ULTIMA, 5, -3F)), new Pair<>(Enchantments.SHARPNESS, 5), new Pair<>(Enchantments.EFFICIENCY, 5), new Pair<>(Enchantments.KNOCKBACK, 3)));

    public static final Supplier<GemPickaxeItem> HASTE_PERIDOT_PICKAXE = registerItem("haste_peridot_pickaxe", () -> new GemPickaxeItem(MMItemTiers.SUPRA, Ingredient.of(HASTE_PERIDOT.get()), new Item.Properties().attributes(PickaxeItem.createAttributes(MMItemTiers.SUPRA, 1, -2.8F)), new Pair<>(Enchantments.EFFICIENCY, 6)));
    public static final Supplier<GemPickaxeItem> LUCKY_CITRINE_PICKAXE = registerItem("lucky_citrine_pickaxe", () -> new GemPickaxeItem(MMItemTiers.SUPRA, Ingredient.of(LUCKY_CITRINE.get()), new Item.Properties().attributes(PickaxeItem.createAttributes(MMItemTiers.SUPRA, 1, -2.8F)), new Pair<>(Enchantments.FORTUNE, 3)));
    public static final Supplier<GemPickaxeItem> UNBREAKING_IOLITE_PICKAXE = registerItem("unbreaking_iolite_pickaxe", () -> new GemPickaxeItem(MMItemTiers.SUPRA, Ingredient.of(UNBREAKING_IOLITE.get()), new Item.Properties().attributes(PickaxeItem.createAttributes(MMItemTiers.SUPRA, 1, -2.8F)), new Pair<>(Enchantments.UNBREAKING, 4)));
    public static final Supplier<GemPickaxeItem> SPIDER_KUNZITE_PICKAXE = registerItem("spider_kunzite_pickaxe", () -> new GemPickaxeItem(MMItemTiers.SUPRA, Ingredient.of(SPIDER_KUNZITE.get()), new Item.Properties().attributes(PickaxeItem.createAttributes(MMItemTiers.SUPRA, 1, -2.8F)), new Pair<>(Enchantments.SILK_TOUCH, 1)));
    public static final Supplier<GemPickaxeItem> ULTIMA_PICKAXE = registerItem("ultima_pickaxe", () -> new GemPickaxeItem(MMItemTiers.ULTIMA, Ingredient.of(KINETIC_OPAL.get(), LUCKY_CITRINE.get(), HASTE_PERIDOT.get(), UNBREAKING_IOLITE.get()), new Item.Properties().attributes(PickaxeItem.createAttributes(MMItemTiers.ULTIMA, 1, -2.8F)), new Pair<>(Enchantments.EFFICIENCY, 6), new Pair<>(Enchantments.FORTUNE, 3), new Pair<>(Enchantments.UNBREAKING, 3), new Pair<>(MMEnchantments.SMELTING, 1)));

    public static final Supplier<GemShovelItem> UNBREAKING_IOLITE_SHOVEL = registerItem("unbreaking_iolite_shovel", () -> new GemShovelItem(MMItemTiers.SUPRA, Ingredient.of(UNBREAKING_IOLITE.get()), new Item.Properties().attributes(ShovelItem.createAttributes(MMItemTiers.SUPRA, 0, -3F)), new Pair<>(Enchantments.UNBREAKING, 4)));

    public static final Supplier<GemBowItem> AIR_MALACHITE_BOW = registerItem("air_malachite_bow", () -> new GemBowItem(new Item.Properties().durability(753), new Pair<>(MMEnchantments.FLOATATION, 5)));

    // ARMOR
    public static final Supplier<GemArmorItem> PARAGON_HELMET = registerItem("paragon_helmet", () -> new GemArmorItem(MMArmorMaterials.PARAGON, Ingredient.of(FIRE_RUBY.get(), KINETIC_OPAL.get(), SPIRIT_GARNET.get()), ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(MMArmorMaterials.PARAGON_DURABILITY_MULTIPLIER)), new Pair<>(Enchantments.THORNS, 3), new Pair<>(Enchantments.FIRE_PROTECTION, 3), new Pair<>(Enchantments.BLAST_PROTECTION, 3)));
    public static final Supplier<GemArmorItem> PARAGON_CHESTPLATE = registerItem("paragon_chestplate", () -> new GemArmorItem(MMArmorMaterials.PARAGON, Ingredient.of(DIVE_AQUAMARINE.get(), HEART_RHODONITE.get()), ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(MMArmorMaterials.PARAGON_DURABILITY_MULTIPLIER)), new Pair<>(MMEnchantments.GRACE, 5), new Pair<>(MMEnchantments.HEARTFELT, 4)));
    public static final Supplier<GemArmorItem> PARAGON_LEGGINGS = registerItem("paragon_leggings", () -> new GemArmorItem(MMArmorMaterials.PARAGON, Ingredient.of(AIR_MALACHITE.get(), ICE_SAPPHIRE.get()), ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(MMArmorMaterials.PARAGON_DURABILITY_MULTIPLIER)), new Pair<>(MMEnchantments.KNIGHT_JUMP, 4), new Pair<>(MMEnchantments.SNOWPIERCER, 1)));
    public static final Supplier<GemArmorItem> PARAGON_BOOTS = registerItem("paragon_boots", () -> new GemArmorItem(MMArmorMaterials.PARAGON, Ingredient.of(KINETIC_OPAL.get(), ICE_SAPPHIRE.get(), AIR_MALACHITE.get()), ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(MMArmorMaterials.PARAGON_DURABILITY_MULTIPLIER)), new Pair<>(MMEnchantments.RUNNER, 3), new Pair<>(Enchantments.FEATHER_FALLING, 3), new Pair<>(Enchantments.FROST_WALKER, 2)));

    // ICON
    public static final Supplier<Item> TAB_ITEM = registerItem("mm_tab_icon", () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        MiningMaster.LOGGER.info("Mining Master: Items Registered!");
    }

    public static <T extends Item> Supplier<T> registerItem(String name, Supplier<? extends T> itemSupplier) {
        return ITEMS.register(name, itemSupplier);
    }

    // TAB
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MiningMaster.MOD_ID);
    public static final Supplier<CreativeModeTab> TAB = TABS.register("mining_master",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(TAB_ITEM.get()))
                    .title(Component.literal("Mining Master"))
                    .displayItems((features, output) -> {
                        for (DeferredHolder<Item, ? extends Item> item : ITEMS.getEntries()) {
                            if (item != TAB_ITEM) {
                                if (item.get() instanceof GemEquipmentItem gemEquipmentItem) output.accept(gemEquipmentItem.modifyDefaultInstance(item.get().getDefaultInstance(), features.holders()));
                                else output.accept(item.get());
                            }
                        }
                    })
            .build());
}
