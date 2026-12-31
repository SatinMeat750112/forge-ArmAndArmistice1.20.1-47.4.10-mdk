package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class ShipClient {
 private static BuiltShipEntity lastShip;private static int lastForward,lastTurn,lastVertical,lastSentTick;
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.player==null||!(mc.player.getVehicle() instanceof BuiltShipEntity ship)){lastShip=null;return;}
  boolean active=!net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient.active() && mc.screen==null&&!mc.isPaused()&&mc.isWindowActive();
  int forward=active?((mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0)):0,turn=active?((mc.options.keyLeft.isDown()?1:0)-(mc.options.keyRight.isDown()?1:0)):0;
  int vertical=active&&ship.isUboat()?((com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow().getWindow(),org.lwjgl.glfw.GLFW.GLFW_KEY_Q)?1:0)-(com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow().getWindow(),org.lwjgl.glfw.GLFW.GLFW_KEY_E)?1:0)):0;
  if(ship!=lastShip||forward!=lastForward||turn!=lastTurn||vertical!=lastVertical||mc.player.tickCount-lastSentTick>=5){ShipNetwork.send(ship.getId(),forward,turn,vertical);lastVertical=vertical;lastShip=ship;lastForward=forward;lastTurn=turn;lastSentTick=mc.player.tickCount;}
 }
 @SubscribeEvent public static void inventory(ScreenEvent.Opening e){var mc=Minecraft.getInstance();if(e.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen && mc.player!=null && mc.player.getVehicle() instanceof BuiltShipEntity ship){e.setCanceled(true);ShipNetwork.helm(ship.getId(),false,"","");}}
 @Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
 public static final class Setup {
  @SubscribeEvent public static void reload(ModelEvent.BakingCompleted e){Renderer.meshGeneration++;}
  @SubscribeEvent public static void models(ModelEvent.RegisterAdditional e){for(String name:new String[]{"ship_propeller_mount","ship_propeller_rotor","ship_rudder_mount","ship_rudder_blade","ship_rudder_extension"})e.register(new ResourceLocation("arms_and_armistice","block/ship/"+name));}
  @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(ModEntities.BUILT_SHIP.get(),Renderer::new);}
  @SubscribeEvent public static void hud(RegisterGuiOverlaysEvent e){e.registerAboveAll("ship_heading",(gui,g,partial,w,h)->{
   var mc=Minecraft.getInstance();if(mc.player==null||!(mc.player.getVehicle() instanceof BuiltShipEntity ship)||mc.options.hideGui)return;
   g.blit(new ResourceLocation("arms_and_armistice","textures/gui/ship_direction.png"),w-44,h-72,32,32,0,0,64,64,64,64);
   if(ship.isUboat()){g.drawString(mc.font,"U-boat | E: descend  Q: rise  R: helm",w-230,h-56,0xFFFFFF);g.drawString(mc.font,(ship.batteryMode()?"Battery power: ":"Diesel power | Battery: ")+ship.batteryPercent()+"%",w-230,h-68,0xFFFFFF);}
   g.drawString(mc.font,"Weight: "+Math.round(ship.shipWeight())+" | Max: "+String.format(java.util.Locale.ROOT,"%.1f",ship.maximumSpeed()*20)+" b/s",w-230,h-44,0xFFFFFF);
   g.drawString(mc.font,"Ship | "+Math.round(net.minecraft.util.Mth.wrapDegrees(ship.headingYaw()))+"°",w-120,h-32,0xFFFFFF);
  });}
 }
 private static final class Renderer extends EntityRenderer<BuiltShipEntity> {
  private static int meshGeneration;
  private record MeshEntry(java.util.List<BuiltShipEntity.Part> source,int generation,ShipRenderMesh mesh){}
  private final java.util.Map<BuiltShipEntity,MeshEntry> meshes=new java.util.WeakHashMap<>();
  private static float facing(net.minecraft.world.level.block.state.BlockState state){return switch(state.getValue(ShipPartBlock.FACING)){case EAST->-90;case SOUTH->180;case WEST->90;default->0;};}
  private static void orient(PoseStack pose,float facing){pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees(facing));pose.translate(-.5,0,-.5);}
  private static void model(String name,BuiltShipEntity.Part part,PoseStack pose,MultiBufferSource buffers,int light){var mc=Minecraft.getInstance();var model=mc.getModelManager().getModel(new ResourceLocation("arms_and_armistice","block/ship/"+name));mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(),buffers.getBuffer(RenderType.entityCutoutNoCull(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)),part.state(),model,1,1,1,light,OverlayTexture.NO_OVERLAY);}
  private record VisibleParts(java.util.List<BuiltShipEntity.Part> source,java.util.List<BuiltShipEntity.Part> visible,java.util.Map<net.minecraft.core.BlockPos,net.minecraftforge.client.model.data.ModelData> data){}
  private final java.util.Map<BuiltShipEntity,VisibleParts> visibility=new java.util.WeakHashMap<>();
  private java.util.List<BuiltShipEntity.Part> visibleParts(BuiltShipEntity ship){
   var source=ship.parts();var cached=visibility.get(ship);if(cached!=null&&cached.source()==source)return cached.visible();
   var data=new java.util.HashMap<net.minecraft.core.BlockPos,net.minecraftforge.client.model.data.ModelData>();
   var opaque=new java.util.HashSet<net.minecraft.core.BlockPos>();
   for(var part:source){var state=part.state();var materials=ShipSkinEntity.read(part.data());data.put(part.offset(),materials.isEmpty()?net.minecraftforge.client.model.data.ModelData.EMPTY:net.minecraftforge.client.model.data.ModelData.builder().with(ShipSkinEntity.MATERIALS,materials).build());
    // Only ordinary, full opaque cubes can hide another block. Keep machinery and block entities.
    if((!state.hasBlockEntity()||state.getBlock() instanceof ArmorFrameBlock)&&!(state.getBlock() instanceof ShipPartBlock)&&state.getRenderShape()==RenderShape.MODEL
       &&(state.getBlock() instanceof ArmorFrameBlock?materials.containsKey("all")&&materials.get("all").isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,part.offset()):state.isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,part.offset())))opaque.add(part.offset());
   }
   var visible=new java.util.ArrayList<BuiltShipEntity.Part>();
   for(var part:source){boolean hidden=opaque.contains(part.offset());
    if(hidden)for(var direction:net.minecraft.core.Direction.values())if(!opaque.contains(part.offset().relative(direction))){hidden=false;break;}
    if(!hidden)visible.add(part);
   }
   var result=java.util.List.copyOf(visible);visibility.put(ship,new VisibleParts(source,result,java.util.Map.copyOf(data)));return result;
  }
  Renderer(EntityRendererProvider.Context c){super(c);shadowRadius=0;}
  @Override public ResourceLocation getTextureLocation(BuiltShipEntity ship){return net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS;}
  @Override public void render(BuiltShipEntity ship,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
   pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-ship.getYRot()));var sinkPivot=ship.tiltPivot();pose.translate(sinkPivot.x,sinkPivot.y,sinkPivot.z);pose.mulPose(Axis.XP.rotationDegrees(ship.sinkPitch()));pose.mulPose(Axis.ZP.rotationDegrees(ship.sinkRoll()));pose.translate(-sinkPivot.x,-sinkPivot.y,-sinkPivot.z);var mc=Minecraft.getInstance();
   var visible=visibleParts(ship);var mesh=meshes.get(ship);
   if(mesh==null||mesh.source()!=ship.parts()||mesh.generation()!=meshGeneration){mesh=new MeshEntry(ship.parts(),meshGeneration,ShipRenderMesh.build(visible,visibility.get(ship).data()));meshes.put(ship,mesh);}
   mesh.mesh().draw(pose,buffers,light);
   for(var part:visible){
    if(ShipRenderMesh.eligible(part))continue;
    pose.pushPose();
    var root=ship.rudderRoot(part);
    if(root!=null){float facing=facing(root.state());var pivot=new net.minecraft.world.phys.Vec3(0,0,2.5/16).yRot((float)Math.toRadians(facing)).add(root.offset().getX(),root.offset().getY(),root.offset().getZ());
     // Keep the hull attachment stationary; only the source blade and extensions turn.
     if(part.state().getValue(ShipPartBlock.MOUNTED)){
      pose.pushPose();pose.translate(part.offset().getX()-.5,part.offset().getY(),part.offset().getZ()-.5);orient(pose,facing);model("ship_rudder_mount",part,pose,buffers,light);pose.popPose();
     }
     pose.translate(pivot.x,pivot.y,pivot.z);pose.mulPose(Axis.YP.rotationDegrees(ship.rudderAngle(partial)));pose.translate(-pivot.x,-pivot.y,-pivot.z);
    }
    pose.translate(part.offset().getX()-.5,part.offset().getY(),part.offset().getZ()-.5);
    if(part.state().is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_PROPELLER.get())){
     orient(pose,facing(part.state()));model("ship_propeller_mount",part,pose,buffers,light);
     pose.translate(.5+.00758/16,6.83839/16,0);pose.mulPose(Axis.ZP.rotationDegrees(ship.propellerAngle(partial)));pose.translate(-.5-.00758/16,-6.83839/16,0);model("ship_propeller_rotor",part,pose,buffers,light);
    }else if((part.state().is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER_SOURCE.get())||part.state().is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER.get()))){orient(pose,facing(part.state()));model(part.state().getValue(ShipPartBlock.MOUNTED)?"ship_rudder_blade":"ship_rudder_extension",part,pose,buffers,light);}
    else if(part.state().getBlock() instanceof WallHatch||part.state().getBlock() instanceof FloorHatch){HatchAnimationRenderer.draw(ship,part.offset(),part.state(),visibility.get(ship).data().get(part.offset()),partial,pose,buffers,light,OverlayTexture.NO_OVERLAY);}
    else if(part.state().getBlock() instanceof net.satinmeat750112.armsandarmistice.naval.NavalBlock){net.satinmeat750112.armsandarmistice.naval.NavalClient.drawShip(ship,part,partial,pose,buffers,light);}
    else if(part.state().getRenderShape()==RenderShape.ENTITYBLOCK_ANIMATED){pose.translate(.5,.5,.5);mc.getItemRenderer().renderStatic(new ItemStack(part.state().getBlock()),ItemDisplayContext.NONE,light,OverlayTexture.NO_OVERLAY,pose,buffers,ship.level(),0);}
    else mc.getBlockRenderer().renderSingleBlock(part.state(),pose,buffers,light,OverlayTexture.NO_OVERLAY,visibility.get(ship).data().get(part.offset()),null);
    pose.popPose();
   }
   pose.popPose();super.render(ship,yaw,partial,pose,buffers,light);
  }
 }
}
