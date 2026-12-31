package net.satinmeat750112.armsandarmistice.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;

public final class FlagPoleItem extends Item {
    public FlagPoleItem() { super(new Item.Properties().stacksTo(16)); }
    @Override public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() == Direction.DOWN) return InteractionResult.FAIL;
        var player = context.getPlayer();
        if (player == null || !player.mayBuild()) return InteractionResult.FAIL;
        Level level = context.getLevel();
        var pos = new BlockPlaceContext(context).getClickedPos();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand()))
            return InteractionResult.FAIL;
        if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return InteractionResult.FAIL;
        Vec3 center = Vec3.atBottomCenterOf(pos);
        var box = ModEntities.FLAG_POLE.get().getDimensions().makeBoundingBox(center.x, center.y, center.z);
        if (box.maxY > level.getMaxBuildHeight() || !level.noCollision((Entity)null, box)
                || !level.getEntities((Entity)null, box).isEmpty()) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            var pole = ModEntities.FLAG_POLE.get().create(server);
            if (pole == null) return InteractionResult.FAIL;
            // Identical to ArmorStandItem: face the placer, snapped to 45-degree steps.
            float yaw = Mth.floor((Mth.wrapDegrees(context.getRotation() - 180F) + 22.5F) / 45F) * 45F;
            pole.moveTo(center.x, center.y, center.z, yaw, 0);
            if (!server.addFreshEntity(pole)) return InteractionResult.FAIL;
            level.playSound(null, center.x, center.y, center.z, SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, .75F, .8F);
            pole.gameEvent(GameEvent.ENTITY_PLACE, player);
            if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.arms_and_armistice.flag_pole"));
    }
}
