package net.satinmeat750112.armsandarmistice.item.client;

import org.joml.Vector3f;
import net.minecraft.util.Mth;
import net.satinmeat750112.armsandarmistice.item.M16Item;

/** Contact points measured in model pixels after the author's X-axis rifle is turned forward. */
public final class M16Handling {
    private M16Handling() { }
    public static Vector3f grip() { return new Vector3f(-.06125F, 4.1F, -.35F); }
    public static Vector3f stock() { return new Vector3f(-.06125F, 4.9F, 5.75F); }
    public static Vector3f support(int action, float age) {
        Vector3f guard = new Vector3f(-.06125F, 5F, -8.5F);
        if(action != M16Item.RELOAD_EMPTY && action != M16Item.RELOAD_TACTICAL) return guard;
        float end = action == M16Item.RELOAD_EMPTY ? 48F : 36F;
        Vector3f magazine = new Vector3f(-.06125F, 2.8F, -4F);
        if(age < 5F) return guard.lerp(magazine, Mth.clamp(age / 5F, 0F, 1F));
        float drop = age < 13F ? (age - 5F) / 8F : age < end - 12F ? 1F
                : 1F - Mth.clamp((age - (end - 12F)) / 6F, 0F, 1F);
        magazine.y -= 7F * drop;
        if(age > end - 6F) magazine.lerp(guard, Mth.clamp((age - (end - 6F)) / 6F, 0F, 1F));
        return magazine;
    }
}
