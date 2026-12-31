package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.client.KeyMapping;import com.mojang.blaze3d.platform.InputConstants;import net.minecraftforge.client.settings.IKeyConflictContext;import net.minecraftforge.client.event.RegisterKeyMappingsEvent;import net.minecraftforge.eventbus.api.SubscribeEvent;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.api.distmarker.Dist;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class NavalKeys {
 private static final IKeyConflictContext CONTEXT=new IKeyConflictContext(){public boolean isActive(){return NavalCameraClient.active()&&net.minecraft.client.Minecraft.getInstance().screen==null;}public boolean conflicts(IKeyConflictContext other){return other==this;}};
 public static final KeyMapping MODE=key("naval_mode",86),GUN=key("naval_gun",71),AIM=key("naval_aim",82);
 private static KeyMapping key(String name,int key){return new KeyMapping("key.arms_and_armistice."+name,CONTEXT,InputConstants.Type.KEYSYM,key,"key.categories.arms_and_armistice.naval");}
 @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){e.register(MODE);e.register(GUN);e.register(AIM);}
}
