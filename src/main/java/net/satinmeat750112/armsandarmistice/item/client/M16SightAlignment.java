package net.satinmeat750112.armsandarmistice.item.client;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
/** Rear aperture center and front-post tip from the marked author groups, after the orientation bone. */
public final class M16SightAlignment {
    private static final Vector3f REAR = new Vector3f(-.06232F,7.51557F,-.54036F);
    private static final Vector3f FRONT = new Vector3f(-.055125F,7.36225F,-12.887F);
    private static final Quaternionf ROT = new Quaternionf().rotationTo(new Vector3f(FRONT).sub(REAR).normalize(),new Vector3f(0,0,-1));
    private static final Vector3f OFFSET = new Vector3f(0,0,-.16F).sub(ROT.transform(new Vector3f(REAR).div(16).add(0,.01F-4.4F/16,-2.5F/16).mul(.85F)));
    public static void apply(PoseStack pose,float aim,float equip) {
        pose.translate(Mth.lerp(aim,.22F,OFFSET.x),Mth.lerp(aim,-.25F,OFFSET.y)-equip*.6F,Mth.lerp(aim,-.55F,OFFSET.z));
        pose.mulPose(new Quaternionf().slerp(ROT,aim));
    }
}
