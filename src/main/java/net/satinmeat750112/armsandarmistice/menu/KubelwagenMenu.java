package net.satinmeat750112.armsandarmistice.menu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
public class KubelwagenMenu extends VehicleMenu<KubelwagenEntity> {
    public KubelwagenMenu(int id,Inventory inventory,FriendlyByteBuf buf){
        this(id,inventory,inventory.player.level().getEntity(buf.readInt()) instanceof KubelwagenEntity v?v:null);
    }
    public KubelwagenMenu(int id,Inventory inventory,KubelwagenEntity v){
        super(ModMenus.KUBELWAGEN_MENU.get(),id,inventory,v,false);
    }
    public int getHullPercent(){return getComponentPercent(3);}
    public boolean isEngineRunning(){return getVehicle()!=null&&getVehicle().isEngineRunning();}
}
