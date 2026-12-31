package net.satinmeat750112.armsandarmistice.menu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
public class M4ShermanMenu extends VehicleMenu<M4ShermanEntity> {
    public M4ShermanMenu(int id,Inventory inventory,FriendlyByteBuf buf){
        this(id,inventory,inventory.player.level().getEntity(buf.readInt()) instanceof M4ShermanEntity v?v:null);
    }
    public M4ShermanMenu(int id,Inventory inventory,M4ShermanEntity v){
        super(ModMenus.M4_SHERMAN_MENU.get(),id,inventory,v,true);
    }

}
