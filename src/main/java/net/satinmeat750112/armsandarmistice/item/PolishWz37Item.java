package net.satinmeat750112.armsandarmistice.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.entity.custom.PolishWz37Entity;
import org.jetbrains.annotations.NotNull;

public class PolishWz37Item extends ModelPreviewItem {
    public PolishWz37Item(Properties properties) {
        super("polish_wz_37", properties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel)) return InteractionResult.SUCCESS;

        PolishWz37Entity gun = ModEntities.POLISH_WZ_37.get().create(level);
        if (gun == null) return InteractionResult.FAIL;

        gun.moveTo(context.getClickedPos().relative(context.getClickedFace()).getX() + 0.5D,
                context.getClickedPos().relative(context.getClickedFace()).getY(),
                context.getClickedPos().relative(context.getClickedFace()).getZ() + 0.5D,
                context.getPlayer() != null ? context.getPlayer().getYRot() + 180.0F : 180.0F, 0.0F);
        gun.setCarriageYaw(gun.getYRot());
        if (!level.noCollision(gun)) return InteractionResult.FAIL;

        if(!net.satinmeat750112.armsandarmistice.war.Deployments.placing(context.getPlayer(),()->level.addFreshEntity(gun)))return net.minecraft.world.InteractionResult.FAIL;
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild)
            context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
