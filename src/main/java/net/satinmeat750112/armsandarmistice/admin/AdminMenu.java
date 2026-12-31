package net.satinmeat750112.armsandarmistice.admin;

import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

/** Server-authorized entry point. Future management actions must also validate permissions server-side. */
@Mod.EventBusSubscriber(modid="arms_and_armistice", bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class AdminMenu {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("arms_and_armistice","admin_menu"), () -> "1", "1"::equals, "1"::equals);
    private AdminMenu() {}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("adminmenu")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    var player=context.getSource().getPlayerOrException();
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),new OpenMenu());
                    return 1;
                }));
    }
    private record OpenMenu() {}
    @Mod.EventBusSubscriber(modid="arms_and_armistice", bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent public static void setup(FMLCommonSetupEvent event) {
            event.enqueueWork(() -> {
                CHANNEL.messageBuilder(OpenMenu.class,0,NetworkDirection.PLAY_TO_CLIENT)
                        .encoder((packet,buffer) -> {})
                        .decoder(buffer -> new OpenMenu())
                        .consumerMainThread((packet,context) -> {
                            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> AdminMenuScreen::open);
                            context.get().setPacketHandled(true);
                        }).add();
            });
        }
    }
}
