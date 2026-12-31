package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.world.phys.Vec3;import net.minecraft.world.item.Item;
/** Historical mount arcs and model-derived firing geometry. See tools/NAVAL_GUNNERY.md. */
public enum NavalGunType {
 TEXAS("naval_gun_14",356,NavalBallistics.SPEED,NavalBallistics.RELOAD,2.4,-5,15,150,new String[]{"gun_left","gun_right"},v(-0.3499,15.43126,-4.80371),new Vec3[]{v(15.79725,20.0945,-34.23863),v(-15.79725,20.0945,-34.23863)},6.4161068750000005),
 YAMATO("yamato_gun_46cm",460,780D/20,800,10.920996875,-5,45,150,new String[]{"gun_left","gun_center","gun_right"},v(0.1166,22.90904,27.41382),new Vec3[]{v(36.8115,26.4705,-23.14545),v(0,26.4705,-23.14545),v(-36.8115,26.4705,-23.14545)},11.20158),
 BISMARCK("bismarck_gun_38cm",380,820D/20,520,2.6525625,-5.5,30,145,new String[]{"gun_left","gun_right"},v(0,0,0),new Vec3[]{v(12.384,20.4465,-40.34782),v(-12.384,20.4465,-40.34782)},8.773823750000002),
 PRINCE_OF_WALES("prince_of_wales_gun_14",356,757D/20,600,2.37783,-3,40,143,new String[]{"gun_0","gun_1","gun_2","gun_3"},v(0,0,0),new Vec3[]{v(34.7529,25.79031,-49.3857),v(14.81571,25.79031,-49.3857),v(-14.81571,25.79031,-49.3857),v(-34.7529,25.79031,-49.3857)},6.6876468749999995),
 SECONDARY_155("naval_gun_155mm",155,920D/20,240,3.232108125,-7,55,150,new String[]{"gun_left","gun_middle","gun_right"},v(0.04421,4.68873,-0.86845),new Vec3[]{v(19.80296,23.66373,-15.83431),v(0.00296,23.66373,-15.83431),v(-19.71454,23.66373,-15.83431)},4.89119625);
 public static final int MAX_BARRELS=4;
 public final String asset;public final int caliber,barrels,reload;public final double speed,height;
 private final double minimum,maximum,traverse,length;private final String[] bones;private final Vec3 center;private final Vec3[] pivots;
 NavalGunType(String asset,int caliber,double speed,int reload,double height,double minimum,double maximum,double traverse,String[] bones,Vec3 center,Vec3[] pivots,double length){this.asset=asset;this.caliber=caliber;this.speed=speed;this.reload=reload;this.height=height;this.minimum=minimum;this.maximum=maximum;this.traverse=traverse;this.bones=bones;this.barrels=bones.length;this.center=center;this.pivots=pivots;this.length=length;}
 private static Vec3 v(double x,double y,double z){return new Vec3(x,y,z).scale(1D/16);}
 public double minElevation(){return minimum;}public double maxElevation(){return maximum;}public double maxTraverse(){return traverse;}
 public boolean permits(double yaw,double elevation){return Double.isFinite(yaw)&&Double.isFinite(elevation)&&Math.abs(yaw)<=traverse+.01&&elevation>=minimum-.01&&elevation<=maximum+.01;}
 public Item ammunition(){return switch(caliber){case 460->NavalContent.SHELL_460.get();case 380->NavalContent.SHELL_380.get();case 155->NavalContent.SHELL_155.get();default->NavalContent.SHELL.get();};}
 public String bone(int barrel){return bones[Math.floorMod(barrel,barrels)];}
 public Vec3 turret(){return center;}public Vec3 pivot(int barrel){return pivots[Math.floorMod(barrel,barrels)];}public double barrelLength(){return length;}
 public static NavalGunType from(net.minecraft.world.level.block.state.BlockState s){if(s.is(NavalContent.YAMATO.get()))return YAMATO;if(s.is(NavalContent.BISMARCK.get()))return BISMARCK;if(s.is(NavalContent.PRINCE_OF_WALES.get()))return PRINCE_OF_WALES;if(s.is(NavalContent.GUN_155.get()))return SECONDARY_155;return TEXAS;}
}
