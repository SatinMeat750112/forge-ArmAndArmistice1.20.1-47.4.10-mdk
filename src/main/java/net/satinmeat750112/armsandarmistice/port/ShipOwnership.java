package net.satinmeat750112.armsandarmistice.port;

import java.util.UUID;
import net.minecraft.world.entity.player.Player;

public final class ShipOwnership {
    private ShipOwnership() {}
    public static String faction(Player player) { return player.getTeam()==null?"":player.getTeam().getName(); }
    public static boolean allows(Player player, UUID owner, String faction) {
        return player.hasPermissions(2) || owner!=null && (owner.equals(player.getUUID()) || !faction.isEmpty() && faction.equals(faction(player)));
    }
}
