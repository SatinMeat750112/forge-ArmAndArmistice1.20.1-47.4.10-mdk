package net.satinmeat750112.armsandarmistice.minimap;
import net.minecraftforge.common.ForgeConfigSpec;
public final class MiniMapConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue VISIBLE,COORDINATES;
    public static final ForgeConfigSpec.IntValue CORNER,X,Y,SIZE;
    static {
        ForgeConfigSpec.Builder b=new ForgeConfigSpec.Builder();
        VISIBLE=b.define("showMap",true);COORDINATES=b.define("showCoordinates",true);
        CORNER=b.comment("0 top-right, 1 top-left, 2 bottom-right, 3 bottom-left").defineInRange("corner",0,0,3);
        X=b.defineInRange("horizontalInset",8,0,1000);Y=b.defineInRange("verticalInset",8,0,1000);
        SIZE=b.defineInRange("mapSize",80,64,240);SPEC=b.build();
    }
}
