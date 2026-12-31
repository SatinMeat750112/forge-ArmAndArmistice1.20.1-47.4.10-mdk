package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;

@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class VehicleFuelHud {
    @SubscribeEvent public static void draw(RenderGuiEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.options.hideGui||mc.screen!=null)return;
        var vehicle=mc.player.getRootVehicle();
        int fuel;
        if(vehicle instanceof M4ShermanEntity tank)fuel=tank.getFuelPercent();
        else if(vehicle instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car)fuel=car.getFuelPercent();
        else return;
        String text=vehicle instanceof net.satinmeat750112.armsandarmistice.entity.custom.Flak88Entity ? "Flak 88 | Emplaced" : "Fuel: "+fuel+"%";
        if(vehicle instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car && car.isCruiseActive())text+=" | Cruise";
        var graphics=event.getGuiGraphics();int width=mc.font.width(text);
        int x=mc.getWindow().getGuiScaledWidth()-width-10;
        int y=mc.getWindow().getGuiScaledHeight()-mc.font.lineHeight-10;
        graphics.fill(x-4,y-3,x+width+4,y+mc.font.lineHeight+3,0x99000000);
        graphics.drawString(mc.font,text,x,y,fuel<=15?0xFF6666:0xFFFFFF,true);
        if (vehicle instanceof M4ShermanEntity tank && (tank.isGunner(mc.player) || tank.isCommander(mc.player))) {
            boolean empty = !tank.hasMainGunAmmo(mc.player);
            boolean reloading = !empty && tank.getMainGunReloadRemaining() > 0;
            int percent = tank.getMainGunReloadPercent();
            String status = empty ? "Empty" : reloading ? "Reloading: " + percent + "%"
                    : tank.getSelectedMainGunAmmunition().getDescription().getString() + " loaded";
            int boxWidth = Math.max(110, mc.font.width(status) + 8);
            int left = mc.getWindow().getGuiScaledWidth() - boxWidth - 6;
            int top = y - (reloading ? 31 : 20);
            graphics.fill(left, top, left + boxWidth, top + (reloading ? 25 : 16), 0xAA000000);
            graphics.drawString(mc.font, status, left + 4, top + 4,
                    empty ? 0xFF6666 : reloading ? 0xFFD166 : 0x88EE88, true);
            if (reloading) {
                graphics.fill(left + 4, top + 17, left + boxWidth - 4, top + 21, 0xFF444444);
                graphics.fill(left + 4, top + 17, left + 4 + (boxWidth - 8) * percent / 100,
                        top + 21, 0xFFFFD166);
            }
        }
    }
}
