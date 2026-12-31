package net.satinmeat750112.armsandarmistice.projectile;

import java.util.Set;
import java.util.Collections;
import java.util.WeakHashMap;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Operator-only, server-session debug state. Never affects another running server. */
@Mod.EventBusSubscriber(modid="arms_and_armistice", bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ProjectileDebug {
    private static final Set<MinecraftServer> ENABLED = Collections.newSetFromMap(new WeakHashMap<>());
    private ProjectileDebug() {}
    public static boolean enabled(Level level) {
        return !level.isClientSide && ENABLED.contains(level.getServer());
    }
    private static int set(CommandSourceStack source, boolean enabled) {
        if (enabled) ENABLED.add(source.getServer()); else ENABLED.remove(source.getServer());
        source.sendSuccess(() -> Component.literal(enabled
                ? "Projectile debug ON: new shots freeze 5 blocks ahead of the muzzle."
                : "Projectile debug OFF: frozen shots resume flight."), true);
        return 1;
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("projectiledebug").requires(s -> s.hasPermission(2))
                .executes(c -> { c.getSource().sendSuccess(() -> Component.literal("Projectile debug: "
                        + (ENABLED.contains(c.getSource().getServer()) ? "ON" : "OFF")), false); return 1; })
                .then(Commands.literal("on").executes(c -> set(c.getSource(), true)))
                .then(Commands.literal("off").executes(c -> set(c.getSource(), false))));
    }
}
