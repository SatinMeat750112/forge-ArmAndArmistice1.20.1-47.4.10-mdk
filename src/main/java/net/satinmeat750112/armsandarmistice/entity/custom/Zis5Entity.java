package net.satinmeat750112.armsandarmistice.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.satinmeat750112.armsandarmistice.item.Moditems;

/** Unarmed ten-seat transport. Seat anchors come from the saved Blockbench locators. */
public final class Zis5Entity extends KubelwagenEntity {
    private static final double[][] SEATS = {{9.75,14.20572,-14.275},
            {-8.75,14.20572,-14.275},
            {-22.0,22.95572,6.725},
            {-22.0,22.95572,20.475},
            {-22.0,22.95572,41.475},
            {-22.0,22.95572,57.975},
            {20.0,22.95572,57.975},
            {20.0,22.95572,41.475},
            {20.0,22.95572,20.475},
            {20.0,22.95572,6.725}};
    public Zis5Entity(EntityType<? extends Zis5Entity> type,Level level){super(type,level);}
    @Override protected double[][] seatPositions(){return SEATS;}
    @Override protected Item vehicleItem(){return Moditems.ZIS5.get();}
    @Override protected Item defaultSpare(){return null;}
    @Override protected boolean hasAlternatePaint(){return false;}
    @Override public float maxForwardSpeed(){return .42F;}
    @Override public float maxReverseSpeed(){return .16F;}
    @Override protected float acceleration(){return .0045F;}
    @Override protected float steeringRate(){return 1.5F;}
    @Override protected float maxHullHealth(){return 80F;}
    @Override protected double blocksPerFuelPercent(){return 20D;}
    // Authored cargo-floor top: (20.25 + 0.08072) / 16 model units.
    private static final double BED_FLOOR_Y = 20.33072D / 16D;
    @Override public AABB componentBox(KubelwagenHitboxes.Part part){
        return switch(part){
            case HULL -> new AABB(-1.66,.45,-4.14,1.68,BED_FLOOR_Y,4.215);
            case FRONT_BODY -> new AABB(-1.25,1.27,.465,1.25,2.60,1.86);
            case ENGINE -> new AABB(-.85,.82,1.86,.85,1.78,3.64);
            case LEFT_SIDE -> new AABB(-1.65,1.27,-4.14,-1.575,1.972,.339);
            case RIGHT_SIDE -> new AABB(1.575,1.27,-4.14,1.65,1.972,.339);
            case WINDSHIELD -> new AABB(-1.575,1.27,.239,1.575,1.972,.339);
            case FRONT_LEFT_WHEEL -> new AABB(-1.425,0,2.886,-1.15,1.042,3.911);
            case FRONT_RIGHT_WHEEL -> new AABB(1.15,0,2.886,1.425,1.042,3.911);
            case REAR_LEFT_WHEEL -> new AABB(-1.525,0,-3.161,-.90,1.042,-2.136);
            case REAR_RIGHT_WHEEL -> new AABB(.90,0,-3.161,1.525,1.042,-2.136);
        };
    }
}
