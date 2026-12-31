package net.satinmeat750112.armsandarmistice.port;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class PortBlockEntity extends BlockEntity {
    public static final int RESOURCE_RADIUS=32;
    public static final long COOLDOWN=20*60*10;
    public UUID owner;
    public String faction="";
    public BlockPos min,max;
    public int waterY;
    public long readyAt;
    public PortBlockEntity(BlockPos pos, BlockState state) {
        super(PortContent.ENTITY.get(),pos,state);
        min=pos.offset(-16,-16,2);max=pos.offset(16,16,34);waterY=pos.getY();
    }
    public boolean permitted(Player player) {return ShipOwnership.allows(player,owner,faction);}
    public AABB region() {return new AABB(min,max.offset(1,1,1));}
    public long remaining() {return level==null?0:Math.max(0,readyAt-level.getGameTime());}
    public void used() {readyAt=level.getGameTime()+COOLDOWN;setChanged();}
    public void configure(CompoundTag tag) {
        BlockPos lo=BlockPos.of(tag.getLong("Min")),hi=BlockPos.of(tag.getLong("Max"));int water=tag.getInt("WaterY");
        if(lo.getX()>hi.getX()||lo.getY()>hi.getY()||lo.getZ()>hi.getZ()||lo.getY()<level.getMinBuildHeight()||hi.getY()>=level.getMaxBuildHeight()
            ||water<lo.getY()||water>hi.getY()||!level.getWorldBorder().isWithinBounds(lo)||!level.getWorldBorder().isWithinBounds(hi))
            throw new IllegalArgumentException("Invalid berth bounds or water-surface height.");
        min=lo;max=hi;waterY=water;setChanged();
        level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
    }
    @Override public CompoundTag getUpdateTag() {return saveWithoutMetadata();}
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public AABB getRenderBoundingBox() {return region();}
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);if(owner!=null)tag.putUUID("Owner",owner);tag.putString("Faction",faction);
        tag.putLong("Min",min.asLong());tag.putLong("Max",max.asLong());tag.putInt("WaterY",waterY);tag.putLong("ReadyAt",readyAt);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);owner=tag.hasUUID("Owner")?tag.getUUID("Owner"):null;faction=tag.getString("Faction");
        if(tag.contains("Min")&&tag.contains("Max")){min=BlockPos.of(tag.getLong("Min"));max=BlockPos.of(tag.getLong("Max"));waterY=tag.getInt("WaterY");}
        readyAt=tag.getLong("ReadyAt");
    }
}
