package net.satinmeat750112.armsandarmistice.item.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
/** Alignment of the actual rear notch and front-post tip, including GeckoLib's X-axis conversion. */
public final class Kar98kSightAlignment {
    // Aim across the top edges of the rear notch, not its floor; the front-post tip shares this ray.
    private static final Vector3f REAR = new Vector3f(-.0125F, 5.525F, -9.05F);
    private static final Vector3f FRONT = new Vector3f(-.0125F, 5.775F, -27.8625F);
    private static final Quaternionf AIM_ROTATION = new Quaternionf().rotationTo(
            new Vector3f(FRONT).sub(REAR).normalize(), new Vector3f(0,0,-1));
    // Item JSON scale, renderer grip offset, and GeckoLib's .51 Y origin are included.
    private static final Vector3f AIM_TRANSLATION = new Vector3f(0,0,-Kar98kScope.IRON.eyeRelief()).sub(
            AIM_ROTATION.transform(new Vector3f(REAR).div(16).add(0,.01F-4.4F/16,-2.5F/16).mul(.85F)));
    // Actual reticle intersection after parent rotation, export translation, GeckoLib X reflection, and 180-degree facing.
    public static final float RETICLE_FORWARD = 7F;
    private static final Vector3f SCOPE_CENTER = new Vector3f(-.1125F,7.3975F,-6.2625F - RETICLE_FORWARD);
    private static final Vector3f SCOPE_TRANSLATION = new Vector3f(0,0,-Kar98kScope.SCOPE.eyeRelief())
            .sub(new Vector3f(SCOPE_CENTER).div(16).add(0,.01F-4.4F/16,-2.5F/16).mul(.85F));
    private Kar98kSightAlignment() {}
    public static void applyScope(PoseStack pose,float aim,float equip) {
        pose.translate(Mth.lerp(aim,.20F,SCOPE_TRANSLATION.x),
                Mth.lerp(aim,-.22F,SCOPE_TRANSLATION.y)-equip*.6F,
                Mth.lerp(aim,-.46F,SCOPE_TRANSLATION.z));
    }
    public static void apply(PoseStack pose, float aim, float equip) {
        pose.translate(Mth.lerp(aim,.20F,AIM_TRANSLATION.x),
                Mth.lerp(aim,-.22F,AIM_TRANSLATION.y)-equip*.6F,
                Mth.lerp(aim,-.46F,AIM_TRANSLATION.z));
        pose.mulPose(new Quaternionf().slerp(AIM_ROTATION,aim));
    }
}
