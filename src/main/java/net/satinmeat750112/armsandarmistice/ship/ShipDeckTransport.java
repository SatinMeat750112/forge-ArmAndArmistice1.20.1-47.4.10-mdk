package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
public final class ShipDeckTransport {
 private static final ThreadLocal<BuiltShipEntity> CARRYING=new ThreadLocal<>();
 public static boolean ignores(Entity ship){return CARRYING.get()==ship;}
 public static Entity localPlayer(BuiltShipEntity ship){if(!ship.level().isClientSide)return null;return net.minecraftforge.fml.DistExecutor.unsafeRunForDist(()->()->Client.localPlayer(ship),()->()->null);}
 @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
 private static final class Client {static Entity localPlayer(BuiltShipEntity ship){var p=net.minecraft.client.Minecraft.getInstance().player;return p!=null&&ship.supports(p)?p:null;}}
 public static void move(BuiltShipEntity ship,Entity entity,Vec3 delta){CARRYING.set(ship);try{entity.move(MoverType.SELF,delta);entity.setOnGround(true);entity.fallDistance=0;}finally{CARRYING.remove();}}
}
