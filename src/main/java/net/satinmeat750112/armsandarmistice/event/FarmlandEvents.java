package net.satinmeat750112.armsandarmistice.event;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;

@Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID)
public final class FarmlandEvents {
    private FarmlandEvents() {}
    @SubscribeEvent public static void preventTrampling(BlockEvent.FarmlandTrampleEvent event) {
        event.setCanceled(true);
    }
    @SubscribeEvent public static void hydrateTilledSoil(BlockEvent.BlockToolModificationEvent event) {
        BlockState result = event.getFinalState();
        if (event.getToolAction() == ToolActions.HOE_TILL && result != null && result.is(Blocks.FARMLAND)) {
            event.setFinalState(result.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE));
        }
    }
}
