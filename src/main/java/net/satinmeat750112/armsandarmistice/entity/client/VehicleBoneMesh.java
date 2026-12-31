package net.satinmeat750112.armsandarmistice.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.*;
import software.bernie.geckolib.util.RenderUtils;
import java.util.*;

/** Immutable cube geometry baked in bone space; animated bone transforms remain live. */
public final class VehicleBoneMesh {
    private VehicleBoneMesh() {}
    // Values contain only numbers, never bones: old resource generations can be collected.
    private static final Map<GeoBone, List<Quad>> CACHE = new com.google.common.collect.MapMaker().weakKeys().makeMap();
    private record Quad(float[] vertices, float nx, float ny, float nz, int flat, int element) {}

    // Only enabled during the repair screen draw. Use a separate batch so switching
    // materials never invalidates the active GeckoLib vertex consumer.
    private static final class Repair {
        static final Map<String,Map<String,String>> groups=readGroups();
        static final net.minecraft.client.renderer.MultiBufferSource.BufferSource batch=
            net.minecraft.client.renderer.MultiBufferSource.immediate(new com.mojang.blaze3d.vertex.BufferBuilder(65536));
        static final net.minecraft.client.renderer.RenderType material=net.minecraft.client.renderer.RenderType.entitySolid(
            new net.minecraft.resources.ResourceLocation("minecraft","textures/block/white_concrete.png"));
        private static Map<String,Map<String,String>> readGroups(){
            try(var stream=VehicleBoneMesh.class.getResourceAsStream("/assets/arms_and_armistice/hitboxes/repair_groups.json");
                var reader=new java.io.InputStreamReader(Objects.requireNonNull(stream),java.nio.charset.StandardCharsets.UTF_8)){
                return new com.google.gson.Gson().fromJson(reader,
                    new com.google.gson.reflect.TypeToken<Map<String,Map<String,String>>>(){}.getType());
            }catch(java.io.IOException e){throw new IllegalStateException(e);}
        }
    }
    private static Map<String,String> preview;
    private static int damageMask;
    public static void beginRepair(net.minecraft.world.entity.Entity entity,int mask){
        if(mask==0)return;
        String id=entity instanceof net.satinmeat750112.armsandarmistice.entity.custom.TemplateTankEntity t
            ?t.getModelName():net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()).getPath();
        damageMask=mask;
        preview=Repair.groups.get(id);
    }
    public static void endRepair(){
        if(preview==null)return;
        preview=null;
        Repair.batch.endBatch();
    }

    private static List<Quad> bake(GeoBone bone) {
        List<Quad> result = new ArrayList<>();
        PoseStack stack = new PoseStack();
        int element=-1;
        for (GeoCube cube : bone.getCubes()) {
            element++;
            stack.pushPose();
            RenderUtils.translateToPivotPoint(stack, cube);
            RenderUtils.rotateMatrixAroundCube(stack, cube);
            RenderUtils.translateAwayFromPivotPoint(stack, cube);
            int flat = (cube.size().y == 0 || cube.size().z == 0 ? 1 : 0)
                | (cube.size().x == 0 || cube.size().z == 0 ? 2 : 0)
                | (cube.size().x == 0 || cube.size().y == 0 ? 4 : 0);
            for (GeoQuad quad : cube.quads()) {
                if (quad == null) continue;
                Vector3f normal = stack.last().normal().transform(new Vector3f(quad.normal()));
                float[] vertices = new float[quad.vertices().length * 5];
                int i = 0;
                for (GeoVertex vertex : quad.vertices()) {
                    Vector3f p = stack.last().pose().transformPosition(new Vector3f(vertex.position()));
                    vertices[i++] = p.x; vertices[i++] = p.y; vertices[i++] = p.z;
                    vertices[i++] = vertex.texU(); vertices[i++] = vertex.texV();
                }
                result.add(new Quad(vertices, normal.x, normal.y, normal.z, flat, element));
            }
            stack.popPose();
        }
        return result;
    }

    public static void render(PoseStack stack, GeoBone bone, VertexConsumer buffer,
            int light, int overlay, float red, float green, float blue, float alpha) {
        if (bone.isHidden()) return;
        List<Quad> mesh = CACHE.computeIfAbsent(bone, VehicleBoneMesh::bake);
        var pose = stack.last().pose();
        var normal = stack.last().normal();
        String groups=preview==null?null:preview.get(bone.getName());
        int last=-1;
        boolean highlighted=false;
        VertexConsumer out=buffer;
        for (Quad q : mesh) {
            if(groups!=null&&last!=q.element){
                last=q.element;
                int part=last<groups.length()?groups.charAt(last)-'0':-1;
                int bits=part==6?9:part<0?0:1<<part;
                highlighted=(damageMask&bits)!=0;
                out=highlighted?Repair.batch.getBuffer(Repair.material):buffer;
            }
            float nx = normal.m00()*q.nx + normal.m10()*q.ny + normal.m20()*q.nz;
            float ny = normal.m01()*q.nx + normal.m11()*q.ny + normal.m21()*q.nz;
            float nz = normal.m02()*q.nx + normal.m12()*q.ny + normal.m22()*q.nz;
            // GeckoLib applies flat-face correction after the full normal transform.
            if ((q.flat & 1) != 0 && nx < 0) nx = -nx;
            if ((q.flat & 2) != 0 && ny < 0) ny = -ny;
            if ((q.flat & 4) != 0 && nz < 0) nz = -nz;
            float[] v = q.vertices;
            for (int i = 0; i < v.length; i += 5) {
                float x=v[i], y=v[i+1], z=v[i+2];
                out.vertex(pose.m00()*x+pose.m10()*y+pose.m20()*z+pose.m30(),
                    pose.m01()*x+pose.m11()*y+pose.m21()*z+pose.m31(),
                    pose.m02()*x+pose.m12()*y+pose.m22()*z+pose.m32(),
                    highlighted?1f:red, highlighted?.87f:green, highlighted?.015f:blue, alpha, highlighted?.5f:v[i+3], highlighted?.5f:v[i+4], overlay, light, nx, ny, nz);
            }
        }
    }
}
