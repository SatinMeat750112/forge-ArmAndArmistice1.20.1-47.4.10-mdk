package net.satinmeat750112.armsandarmistice.port;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class PortBoundsClient {
    private static boolean visible=true;
    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("port").then(Commands.literal("block")
            .then(Commands.literal("visibility").then(Commands.literal("toggle").executes(context -> {
                visible=!visible;
                var player=Minecraft.getInstance().player;
                if(player!=null)player.sendSystemMessage(Component.literal("Port bounding boxes: "+(visible?"visible":"hidden")));
                return 1;
            })))));
    }
    @Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(PortContent.ENTITY.get(),Renderer::new);
        }
    }
    private static final class Renderer implements BlockEntityRenderer<PortBlockEntity> {
        Renderer(BlockEntityRendererProvider.Context context) {}
        @Override public void render(PortBlockEntity port,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
            if(!visible)return;
            var pos=port.getBlockPos();
            var b=port.region().move(-pos.getX(),-pos.getY(),-pos.getZ());
            // Four edges parallel to each axis: X red, Y green, Z blue.
            for(int i=0;i<2;i++)for(int j=0;j<2;j++){
                double x=i==0?b.minX:b.maxX,y=i==0?b.minY:b.maxY,z=j==0?b.minZ:b.maxZ;
                LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),b.minX,y,z,b.maxX,y,z,1F,.3F,.3F,1F);
                LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),x,b.minY,z,x,b.maxY,z,.3F,1F,.45F,1F);
                double zy=j==0?b.minY:b.maxY;
                LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),x,zy,b.minZ,x,zy,b.maxZ,.3F,.55F,1F,1F);
            }
        }
        @Override public boolean shouldRenderOffScreen(PortBlockEntity port) {return visible;}
        @Override public int getViewDistance() {return 128;}
    }
}
