package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.*;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary;
import java.util.LinkedHashSet;
import java.util.Set;

/** Private, mount-triggered help; resolve key labels on the client so rebinding stays accurate. */
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class VehicleHelpClient {
    private static Entity lastVehicle;
    private static java.util.UUID historyPlayer;
    private static final Set<java.util.UUID> seenVehicles = new java.util.HashSet<>();
    private static java.nio.file.Path historyFile;
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    private static boolean firstEntry(Entity vehicle) {
        java.util.UUID playerId=Minecraft.getInstance().player.getUUID();
        if(!playerId.equals(historyPlayer)) {
            historyPlayer=playerId; seenVehicles.clear();
            historyFile=Minecraft.getInstance().gameDirectory.toPath().resolve("config/arms_and_armistice/vehicle_help/"+playerId+".json");
            if(java.nio.file.Files.exists(historyFile)) {
                try {
                    var values=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(historyFile)).getAsJsonArray();
                    for(var value:values) {
                        try {seenVehicles.add(java.util.UUID.fromString(value.getAsString()));}
                        catch(IllegalArgumentException badEntry) {LOGGER.warn("Ignoring invalid vehicle help history entry");}
                    }
                } catch(Exception error) {LOGGER.warn("Could not read vehicle help history",error);}
            }
        }
        if(!seenVehicles.add(vehicle.getUUID()))return false;
        try {
            java.nio.file.Files.createDirectories(historyFile.getParent());
            var values=new com.google.gson.JsonArray();
            seenVehicles.stream().map(java.util.UUID::toString).sorted().forEach(values::add);
            var temporary=historyFile.resolveSibling(historyFile.getFileName()+".tmp");
            java.nio.file.Files.writeString(temporary,values.toString());
            try {java.nio.file.Files.move(temporary,historyFile,java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);}
            catch(java.nio.file.AtomicMoveNotSupportedException unsupported) {
                java.nio.file.Files.move(temporary,historyFile,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch(java.io.IOException error) {LOGGER.warn("Could not save vehicle help history",error);}
        return true;
    }
    private VehicleHelpClient() {}

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;
        var player=Minecraft.getInstance().player;
        Entity vehicle=player==null?null:player.getVehicle();
        if(vehicle!=lastVehicle) {
            lastVehicle=vehicle;
            if(supported(vehicle) && firstEntry(vehicle))show(vehicle);
        }
    }
    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("vehiclehelp").executes(context -> {
            var player=Minecraft.getInstance().player;
            if(player!=null && supported(player.getVehicle()))show(player.getVehicle());
            else line("Mount a tank or artillery piece to see its controls and ammunition.");
            return 1;
        }));
    }
    private static boolean supported(Entity vehicle) {
        return vehicle instanceof M4ShermanEntity || vehicle instanceof PolishWz37Entity;
    }
    private static String key(String name) {
        for(var mapping:Minecraft.getInstance().options.keyMappings)
            if(mapping.getName().equals(name))return mapping.getTranslatedKeyMessage().getString();
        return "Unbound";
    }
    private static String modKey(String name) { return key("key.arms_and_armistice."+name); }
    private static void line(String text) { message(Component.literal(text).withStyle(ChatFormatting.GRAY)); }
    private static void message(Component text) {
        var player=Minecraft.getInstance().player;
        if(player!=null)player.displayClientMessage(text,false);
    }
    private static void ammo(Set<Item> items) {
        MutableComponent text=Component.literal("Ammunition: ").withStyle(ChatFormatting.YELLOW);
        boolean first=true;
        for(Item item:items) {
            if(!first)text.append(Component.literal(", "));
            text.append(Component.translatable(item.getDescriptionId()));first=false;
        }
        message(text);
    }
    private static void show(Entity vehicle) {
        message(Component.literal("[Vehicle guide] ").append(vehicle.getDisplayName()).withStyle(ChatFormatting.GOLD));
        String use=key("key.use"),sneak=key("key.sneak");
        if(vehicle instanceof PolishWz37Entity) {
            line(modKey("deploy_wz37")+": deploy/pack; look to aim; "+use+": fire while deployed.");
            line(key("key.up")+"/"+key("key.down")+": move; "+key("key.left")+"/"+key("key.right")+": steer while packed.");
            ammo(Set.of(Moditems.WZ37_AP_ROUND.get()));
            line("Carry ammunition in your inventory. "+sneak+": dismount; sneak + "+use+" on the empty, packed gun: pick up.");
        } else if(vehicle instanceof M4ShermanEntity tank) {
            boolean emplacement=tank instanceof Flak88Entity;
            line("Look to aim; "+(tank.hasAutomaticMainGun()?"hold ":"")+use+": fire main weapon.");
            if(!emplacement) {
                line(key("key.up")+"/"+key("key.down")+": drive; "+key("key.left")+"/"+key("key.right")+": steer; "+modKey("toggle_sherman_engine")+": engine (commander).");
                line("Scroll forward: gunner sight ON; scroll backward: sight OFF / commander. "+modKey("switch_sherman_position")+": switch position; Space: hatch; "+modKey("toggle_commander_gun")+": commander cannon on/off.");
            } else line("Stationary gun: no driving, engine or fuel required.");
            Set<Item> items=new LinkedHashSet<>();
            if(tank instanceof CharB1Entity) {
                items.add(Moditems.SHELL_47MM.get());items.add(Moditems.HE_47MM.get());
                items.add(Moditems.SHELL_75MM.get());items.add(Moditems.HE_75MM.get());
                line(modKey("switch_b1_gun")+": select 47 mm turret / 75 mm hull cannon. Hull cannon follows the hull horizontally.");
            } else {
                items.add(tank.getMainGunAmmunition());
                var he=ProjectileLibrary.highExplosiveFor(tank.getMainGunProjectile());
                if(he!=null)items.add(he.ammunition().get());
            }
            if(ProjectileLibrary.highExplosiveFor(tank.getMainGunProjectile())!=null)
                line(modKey("toggle_he")+": standard/HE ammunition (after reload completes).");
            if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity) {
                items.add(Moditems.ROUND_303.get());
                line("Mark V: right-click fires the aimed side cannon; within 5 degrees of forward both fire (two rounds). Aim past the traverse stop to turn the hull with fuel and engine running.");
                line("Hold "+modKey("vehicle_mgs_left")+": driver uses front/side MGs within their arcs; second crew member operates rear MG only. MG ammunition: .303 British.");
            }
            if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity){
                items.add(Moditems.ROUND_792_MG.get());
                line("A7V: right-click fires the front 57 mm cannon (6-pounder shell item; HE supported). Main gun has limited traverse.");
                line("Hold "+modKey("vehicle_mgs_left")+": fire the pair of hull MGs facing your aim. Uses 7.92 mm MG rounds.");
            }
            if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.TigerIIEntity) {
                items.add(Moditems.ROUND_792_MG.get());
                line("Hold "+modKey("vehicle_mgs_left")+" to fire 7.92 mm MGs. Coax follows cannon, roof requires exposed commander, hull requires facing forward within 12 degrees.");
            }
            if(tank instanceof PantherGEntity) {
                items.add(Moditems.ROUND_792_MG.get());
                line("Hold "+modKey("vehicle_mgs_left")+": fire both MGs as exposed commander; hull MG only inside/in gunner sight. Hull MG requires facing forward within 12 degrees. Both use 7.92 mm MG rounds.");
            }
            if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.StugIIIGEntity) {
                items.add(Moditems.ROUND_792_MG.get());
                line("Hold "+modKey("vehicle_mgs_left")+": roof MG as exposed commander; uses 7.92 mm MG rounds. Aim within the forward 90-degree arc.");
            }
            ammo(items);
            line("Load ammunition: sneak + "+use+" on the unoccupied vehicle, or carry rounds in your inventory. "+sneak+": dismount.");
        }
        line("Use /vehiclehelp to show this guide again. Rebind controls in Options > Controls.");
    }
}
