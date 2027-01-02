package org.infernalstudios.miningmaster.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.infernalstudios.miningmaster.init.MMEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WebBlock.class)
public class MixinWebBlock extends Block {
    public MixinWebBlock(Properties p_49795_) {
        super(p_49795_);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof LivingEntity living && !living.isSpectator() && !context.isDescending() && context.isAbove(Shapes.block(), pos, false) && MMEnchantments.hasEnchantment(living, EquipmentSlot.FEET, MMEnchantments.WEB_WALKER)) {
            return Shapes.block();
        }

        return super.getCollisionShape(state, level, pos, context);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (entity instanceof LivingEntity livingEntity) {
            if (MMEnchantments.hasEnchantment(livingEntity, EquipmentSlot.FEET, MMEnchantments.WEB_WALKER)) {
                entity.resetFallDistance();
                return;
            }
        }

        super.fallOn(level, state, pos, entity, fallDistance);
    }

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void webWalker$modifyWebMovement(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (entity instanceof LivingEntity livingEntity) {
            if (MMEnchantments.hasEnchantment(livingEntity, EquipmentSlot.FEET, MMEnchantments.WEB_WALKER)) {
                entity.makeStuckInBlock(state, new Vec3(0.25D, 1.0D, 0.25D));
                ci.cancel();
            }
        }
    }
}
