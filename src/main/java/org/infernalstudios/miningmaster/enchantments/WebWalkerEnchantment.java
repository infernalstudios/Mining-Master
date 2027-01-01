package org.infernalstudios.miningmaster.enchantments;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.infernalstudios.miningmaster.init.MMEnchantments;

public class WebWalkerEnchantment extends Enchantment {

    public WebWalkerEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.ARMOR_FEET, new EquipmentSlot[]{EquipmentSlot.FEET});
    }

    @Override
    public int getMinCost(int level) {
        return 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 45;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    public static boolean hasEnchantment(LivingEntity entity) {
        return EnchantmentHelper.getItemEnchantmentLevel(MMEnchantments.WEB_WALKER.get(), entity.getItemBySlot(EquipmentSlot.FEET)) > 0;
    }
}